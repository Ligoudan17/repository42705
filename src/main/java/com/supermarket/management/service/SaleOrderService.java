package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.entity.SaleOrder;
import com.supermarket.management.entity.SaleOrderItem;
import com.supermarket.management.repository.InventoryTransactionRepository;
import com.supermarket.management.repository.ProductRepository;
import com.supermarket.management.repository.SaleOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SaleOrderService {

    @Autowired
    private SaleOrderRepository saleOrderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public List<SaleOrder> findAll() {
        return saleOrderRepository.findAll();
    }

    public Optional<SaleOrder> findById(Long id) {
        return saleOrderRepository.findById(id);
    }

    public Optional<SaleOrder> findByOrderNo(String orderNo) {
        return saleOrderRepository.findByOrderNo(orderNo);
    }

    public List<SaleOrder> findByStatus(SaleOrder.OrderStatus status) {
        return saleOrderRepository.findByStatus(status);
    }

    public List<SaleOrder> findByPaymentMethod(SaleOrder.PaymentMethod paymentMethod) {
        return saleOrderRepository.findByPaymentMethod(paymentMethod);
    }

    public List<SaleOrder> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return saleOrderRepository.findByOrderDateBetween(startDate, endDate);
    }

    public List<SaleOrder> findRecentOrders() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        return saleOrderRepository.findRecentOrders(startDate);
    }

    public BigDecimal calculateTotalSales(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = saleOrderRepository.calculateTotalSalesByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public Long countCompletedOrders(LocalDateTime startDate, LocalDateTime endDate) {
        Long count = saleOrderRepository.countCompletedOrdersByDateRange(startDate, endDate);
        return count != null ? count : 0L;
    }

    @Transactional(rollbackFor = Exception.class)
    public SaleOrder createOrder(SaleOrder order) {
        order.setStatus(SaleOrder.OrderStatus.PENDING);

        for (SaleOrderItem item : order.getItems()) {
            item.setSaleOrder(order);

            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            if (item.getUnitPrice() == null) {
                item.setUnitPrice(product.getSalePrice());
            }

            item.setProduct(product);
        }

        order.calculateSubtotal();
        order.calculateTotalAmount();

        return saleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public SaleOrder completeOrder(Long id, BigDecimal paidAmount, SaleOrder.PaymentMethod paymentMethod) {
        SaleOrder order = saleOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != SaleOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能完成待支付状态的订单");
        }

        if (paidAmount.compareTo(order.getTotalAmount()) < 0) {
            throw new RuntimeException("支付金额不能小于应付金额");
        }

        for (SaleOrderItem item : order.getItems()) {
            int updatedRows = productRepository.decreaseStockAtomically(
                    item.getProduct().getId(), item.getQuantity());
            if (updatedRows == 0) {
                throw new RuntimeException("商品【" + item.getProduct().getName() + "】库存不足");
            }
        }

        order.setPaidAmount(paidAmount);
        order.setPaymentMethod(paymentMethod);
        order.calculateChangeAmount();
        order.setStatus(SaleOrder.OrderStatus.COMPLETED);

        SaleOrder savedOrder = saleOrderRepository.save(order);

        for (SaleOrderItem item : savedOrder.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            int stockAfter = product.getStock();
            int stockBefore = stockAfter + item.getQuantity();

            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(product);
            transaction.setTransactionType(InventoryTransaction.TransactionType.SALE_OUT);
            transaction.setQuantity(item.getQuantity());
            transaction.setStockBefore(stockBefore);
            transaction.setStockAfter(stockAfter);
            transaction.setReferenceNo(savedOrder.getOrderNo());
            inventoryTransactionRepository.save(transaction);
        }

        return savedOrder;
    }

    public SaleOrder cancelOrder(Long id) {
        SaleOrder order = saleOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != SaleOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能取消待支付状态的订单");
        }

        order.setStatus(SaleOrder.OrderStatus.CANCELLED);
        return saleOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public SaleOrder refundOrder(Long id) {
        SaleOrder order = saleOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != SaleOrder.OrderStatus.COMPLETED) {
            throw new RuntimeException("只能退款已完成状态的订单");
        }

        for (SaleOrderItem item : order.getItems()) {
            int updatedRows = productRepository.increaseStockAtomically(
                    item.getProduct().getId(), item.getQuantity());
            if (updatedRows == 0) {
                throw new RuntimeException("库存恢复失败");
            }
        }

        order.setStatus(SaleOrder.OrderStatus.REFUNDED);
        SaleOrder savedOrder = saleOrderRepository.save(order);

        for (SaleOrderItem item : savedOrder.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            int stockAfter = product.getStock();
            int stockBefore = stockAfter - item.getQuantity();

            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(product);
            transaction.setTransactionType(InventoryTransaction.TransactionType.RETURN_IN);
            transaction.setQuantity(item.getQuantity());
            transaction.setStockBefore(stockBefore);
            transaction.setStockAfter(stockAfter);
            transaction.setReferenceNo(savedOrder.getOrderNo());
            inventoryTransactionRepository.save(transaction);
        }

        return savedOrder;
    }
}
