package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.entity.PurchaseOrder;
import com.supermarket.management.entity.PurchaseOrderItem;
import com.supermarket.management.repository.InventoryTransactionRepository;
import com.supermarket.management.repository.ProductRepository;
import com.supermarket.management.repository.PurchaseOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    public List<PurchaseOrder> findAll() {
        return purchaseOrderRepository.findAll();
    }

    public Optional<PurchaseOrder> findById(Long id) {
        return purchaseOrderRepository.findById(id);
    }

    public Optional<PurchaseOrder> findByOrderNo(String orderNo) {
        return purchaseOrderRepository.findByOrderNo(orderNo);
    }

    public List<PurchaseOrder> findBySupplierId(Long supplierId) {
        return purchaseOrderRepository.findBySupplierId(supplierId);
    }

    public List<PurchaseOrder> findByStatus(PurchaseOrder.OrderStatus status) {
        return purchaseOrderRepository.findByStatus(status);
    }

    public List<PurchaseOrder> findByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
        return purchaseOrderRepository.findByOrderDateBetween(startDate, endDate);
    }

    public PurchaseOrder createOrder(PurchaseOrder order) {
        order.setStatus(PurchaseOrder.OrderStatus.PENDING);
        order.calculateTotalAmount();

        for (PurchaseOrderItem item : order.getItems()) {
            item.setPurchaseOrder(order);

            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            item.setProduct(product);
        }

        return purchaseOrderRepository.save(order);
    }

    public PurchaseOrder updateOrder(PurchaseOrder order) {
        PurchaseOrder existingOrder = purchaseOrderRepository.findById(order.getId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (existingOrder.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能修改待入库状态的订单");
        }

        order.calculateTotalAmount();

        for (PurchaseOrderItem item : order.getItems()) {
            item.setPurchaseOrder(order);

            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            item.setProduct(product);
        }

        return purchaseOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder completeOrder(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能入库待入库状态的订单");
        }

        for (PurchaseOrderItem item : order.getItems()) {
            int updatedRows = productRepository.increaseStockAtomically(
                    item.getProduct().getId(), item.getQuantity());
            if (updatedRows == 0) {
                throw new RuntimeException("库存更新失败");
            }
        }

        order.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);

        for (PurchaseOrderItem item : savedOrder.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            int stockAfter = product.getStock();
            int stockBefore = stockAfter - item.getQuantity();

            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(product);
            transaction.setTransactionType(InventoryTransaction.TransactionType.PURCHASE_IN);
            transaction.setQuantity(item.getQuantity());
            transaction.setStockBefore(stockBefore);
            transaction.setStockAfter(stockAfter);
            transaction.setReferenceNo(savedOrder.getOrderNo());
            inventoryTransactionRepository.save(transaction);
        }

        return savedOrder;
    }

    public PurchaseOrder cancelOrder(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能取消待入库状态的订单");
        }

        order.setStatus(PurchaseOrder.OrderStatus.CANCELLED);
        return purchaseOrderRepository.save(order);
    }

    public void deleteById(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() == PurchaseOrder.OrderStatus.COMPLETED) {
            throw new RuntimeException("已入库的订单无法删除");
        }

        purchaseOrderRepository.deleteById(id);
    }
}
