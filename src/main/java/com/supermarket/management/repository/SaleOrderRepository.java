package com.supermarket.management.repository;

import com.supermarket.management.entity.SaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleOrderRepository extends JpaRepository<SaleOrder, Long> {
    
    Optional<SaleOrder> findByOrderNo(String orderNo);
    
    List<SaleOrder> findByStatus(SaleOrder.OrderStatus status);
    
    List<SaleOrder> findByPaymentMethod(SaleOrder.PaymentMethod paymentMethod);
    
    @Query("SELECT so FROM SaleOrder so WHERE so.orderDate BETWEEN :startDate AND :endDate")
    List<SaleOrder> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT SUM(so.totalAmount) FROM SaleOrder so WHERE so.orderDate BETWEEN :startDate AND :endDate AND so.status = 'COMPLETED'")
    BigDecimal calculateTotalSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(so) FROM SaleOrder so WHERE so.orderDate BETWEEN :startDate AND :endDate AND so.status = 'COMPLETED'")
    Long countCompletedOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT so FROM SaleOrder so WHERE so.orderDate >= :startDate ORDER BY so.orderDate DESC")
    List<SaleOrder> findRecentOrders(LocalDateTime startDate);
}
