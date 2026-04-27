package com.supermarket.management.event;

import com.supermarket.management.entity.InventoryAlert;
import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.repository.InventoryAlertRepository;
import com.supermarket.management.repository.InventoryTransactionRepository;
import com.supermarket.management.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InventoryUpdateEventListener {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private InventoryAlertRepository inventoryAlertRepository;

    @EventListener
    @Transactional
    public void handleInventoryUpdateEvent(InventoryUpdateEvent event) {
        Product product = productRepository.findById(event.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        int stockBefore = product.getStock();
        int stockAfter;

        switch (event.getTransactionType()) {
            case PURCHASE_IN:
            case RETURN_IN:
            case ADJUSTMENT_IN:
            case CHECK_IN:
                stockAfter = stockBefore + event.getQuantity();
                break;
            case SALE_OUT:
            case ADJUSTMENT_OUT:
            case CHECK_OUT:
                if (stockBefore < event.getQuantity()) {
                    throw new RuntimeException("库存不足");
                }
                stockAfter = stockBefore - event.getQuantity();
                break;
            default:
                throw new RuntimeException("不支持的交易类型");
        }

        product.setStock(stockAfter);
        productRepository.save(product);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(event.getTransactionType());
        transaction.setQuantity(event.getQuantity());
        transaction.setStockBefore(stockBefore);
        transaction.setStockAfter(stockAfter);
        transaction.setReferenceNo(event.getReferenceNo());
        inventoryTransactionRepository.save(transaction);

        checkAndCreateInventoryAlert(product);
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
}
