package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.entity.PurchaseOrder;
import com.supermarket.management.entity.PurchaseOrderItem;
import com.supermarket.management.repository.ProductRepository;
import com.supermarket.management.repository.PurchaseOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
    private ProductService productService;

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

    public List<PurchaseOrder> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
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

    public PurchaseOrder completeOrder(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (order.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能入库待入库状态的订单");
        }
        
        for (PurchaseOrderItem item : order.getItems()) {
            productService.updateStock(
                    item.getProduct().getId(),
                    item.getQuantity(),
                    InventoryTransaction.TransactionType.PURCHASE_IN,
                    order.getOrderNo()
            );
        }
        
        order.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
        return purchaseOrderRepository.save(order);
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
