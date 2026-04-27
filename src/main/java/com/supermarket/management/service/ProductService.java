package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryAlert;
import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.repository.InventoryAlertRepository;
import com.supermarket.management.repository.InventoryTransactionRepository;
import com.supermarket.management.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private InventoryAlertRepository inventoryAlertRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> findByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode);
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> findBySupplierId(Long supplierId) {
        return productRepository.findBySupplierId(supplierId);
    }

    public List<Product> search(String keyword) {
        return productRepository.findByNameContainingIgnoreCaseOrBarcodeContainingIgnoreCase(keyword, keyword);
    }

    public List<Product> findLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    public List<Product> findOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            if (product.getBarcode() != null && productRepository.existsByBarcode(product.getBarcode())) {
                throw new RuntimeException("商品条码已存在");
            }
        } else {
            if (product.getBarcode() != null) {
                Optional<Product> existingProduct = productRepository.findByBarcode(product.getBarcode());
                if (existingProduct.isPresent() && !existingProduct.get().getId().equals(product.getId())) {
                    throw new RuntimeException("商品条码已存在");
                }
            }
        }
        
        Product savedProduct = productRepository.save(product);
        
        checkAndCreateInventoryAlert(savedProduct);
        
        return savedProduct;
    }

    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStock(Long productId, int quantity, InventoryTransaction.TransactionType transactionType, String referenceNo) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        int stockBefore = product.getStock();
        int stockAfter;
        int updatedRows;

        switch (transactionType) {
            case PURCHASE_IN:
            case RETURN_IN:
            case ADJUSTMENT_IN:
            case CHECK_IN:
                updatedRows = productRepository.increaseStockAtomically(productId, quantity);
                if (updatedRows == 0) {
                    throw new RuntimeException("库存更新失败");
                }
                stockAfter = stockBefore + quantity;
                break;
            case SALE_OUT:
            case ADJUSTMENT_OUT:
            case CHECK_OUT:
                updatedRows = productRepository.decreaseStockAtomically(productId, quantity);
                if (updatedRows == 0) {
                    throw new RuntimeException("商品【" + product.getName() + "】库存不足");
                }
                stockAfter = stockBefore - quantity;
                break;
            default:
                throw new RuntimeException("不支持的交易类型");
        }

        product.setStock(stockAfter);
        
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);
        transaction.setStockBefore(stockBefore);
        transaction.setStockAfter(stockAfter);
        transaction.setReferenceNo(referenceNo);
        inventoryTransactionRepository.save(transaction);
        
        checkAndCreateInventoryAlert(product);
    }

    public int decreaseStockAtomically(Long productId, int quantity) {
        return productRepository.decreaseStockAtomically(productId, quantity);
    }

    public int increaseStockAtomically(Long productId, int quantity) {
        return productRepository.increaseStockAtomically(productId, quantity);
    }

    private void checkAndCreateInventoryAlert(Product product) {
        List<InventoryAlert> activeAlerts = inventoryAlertRepository.findByProductIdAndStatus(
                product.getId(), InventoryAlert.AlertStatus.NEW);
        
        if (product.isLowStock()) {
            if (activeAlerts.isEmpty()) {
                InventoryAlert alert = new InventoryAlert();
                alert.setProduct(product);
                alert.setAlertType(product.getStock() <= 0 ? 
                        InventoryAlert.AlertType.OUT_OF_STOCK : InventoryAlert.AlertType.LOW_STOCK);
                alert.setTitle(product.getStock() <= 0 ? "商品缺货预警" : "商品低库存预警");
                alert.setDescription(String.format("商品【%s】当前库存为%d，预警阈值为%d",
                        product.getName(), product.getStock(), product.getAlertThreshold()));
                alert.setCurrentStock(product.getStock());
                alert.setAlertThreshold(product.getAlertThreshold());
                inventoryAlertRepository.save(alert);
            }
        } else {
            for (InventoryAlert alert : activeAlerts) {
                alert.setStatus(InventoryAlert.AlertStatus.RESOLVED);
                alert.setResolvedRemarks("库存已恢复正常");
                alert.setResolvedAt(LocalDateTime.now());
                inventoryAlertRepository.save(alert);
            }
        }
    }

    public boolean existsByBarcode(String barcode) {
        return productRepository.existsByBarcode(barcode);
    }
}
