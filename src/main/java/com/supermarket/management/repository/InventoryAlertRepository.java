package com.supermarket.management.repository;

import com.supermarket.management.entity.InventoryAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryAlertRepository extends JpaRepository<InventoryAlert, Long> {
    
    List<InventoryAlert> findByProductId(Long productId);
    
    List<InventoryAlert> findByStatus(InventoryAlert.AlertStatus status);
    
    List<InventoryAlert> findByAlertType(InventoryAlert.AlertType alertType);
    
    List<InventoryAlert> findByProductIdAndStatus(Long productId, InventoryAlert.AlertStatus status);
    
    @Query("SELECT ia FROM InventoryAlert ia WHERE ia.status IN ('NEW', 'IN_PROGRESS')")
    List<InventoryAlert> findActiveAlerts();
    
    @Query("SELECT ia FROM InventoryAlert ia WHERE ia.createdAt BETWEEN :startDate AND :endDate")
    List<InventoryAlert> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(ia) FROM InventoryAlert ia WHERE ia.status = 'NEW'")
    Long countNewAlerts();
}
