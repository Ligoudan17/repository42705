package com.supermarket.management.repository;

import com.supermarket.management.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    
    List<InventoryTransaction> findByProductId(Long productId);
    
    List<InventoryTransaction> findByTransactionType(InventoryTransaction.TransactionType transactionType);
    
    List<InventoryTransaction> findByProductIdAndTransactionType(Long productId, InventoryTransaction.TransactionType transactionType);
    
    @Query("SELECT it FROM InventoryTransaction it WHERE it.createdAt BETWEEN :startDate AND :endDate")
    List<InventoryTransaction> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT it FROM InventoryTransaction it WHERE it.product.id = :productId AND it.createdAt BETWEEN :startDate AND :endDate")
    List<InventoryTransaction> findByProductIdAndCreatedAtBetween(Long productId, LocalDateTime startDate, LocalDateTime endDate);
    
    List<InventoryTransaction> findByReferenceNo(String referenceNo);
}
