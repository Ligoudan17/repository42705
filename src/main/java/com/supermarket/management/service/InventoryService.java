package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.repository.InventoryTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InventoryService {

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private ProductService productService;

    public List<InventoryTransaction> findAll() {
        return inventoryTransactionRepository.findAll();
    }

    public List<InventoryTransaction> findByProductId(Long productId) {
        return inventoryTransactionRepository.findByProductId(productId);
    }

    public List<InventoryTransaction> findByTransactionType(InventoryTransaction.TransactionType transactionType) {
        return inventoryTransactionRepository.findByTransactionType(transactionType);
    }

    public List<InventoryTransaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return inventoryTransactionRepository.findByCreatedAtBetween(startDate, endDate);
    }

    public List<InventoryTransaction> findByProductIdAndDateRange(Long productId, LocalDateTime startDate, LocalDateTime endDate) {
        return inventoryTransactionRepository.findByProductIdAndCreatedAtBetween(productId, startDate, endDate);
    }

    public List<InventoryTransaction> findByReferenceNo(String referenceNo) {
        return inventoryTransactionRepository.findByReferenceNo(referenceNo);
    }

    public void adjustStock(Long productId, int quantity, InventoryTransaction.TransactionType transactionType, String remarks) {
        if (transactionType != InventoryTransaction.TransactionType.ADJUSTMENT_IN &&
                transactionType != InventoryTransaction.TransactionType.ADJUSTMENT_OUT) {
            throw new RuntimeException("只能使用调整类型的交易");
        }
        
        productService.updateStock(productId, quantity, transactionType, "ADJUSTMENT-" + System.currentTimeMillis());
    }

    public void checkStock(Long productId, int actualStock, String remarks) {
        int currentStock = productService.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"))
                .getStock();
        
        int difference = actualStock - currentStock;
        
        if (difference > 0) {
            productService.updateStock(productId, difference, 
                    InventoryTransaction.TransactionType.CHECK_IN, 
                    "CHECK-" + System.currentTimeMillis());
        } else if (difference < 0) {
            productService.updateStock(productId, Math.abs(difference), 
                    InventoryTransaction.TransactionType.CHECK_OUT, 
                    "CHECK-" + System.currentTimeMillis());
        }
    }
}
