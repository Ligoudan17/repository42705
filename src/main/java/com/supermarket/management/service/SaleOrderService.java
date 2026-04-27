package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.entity.Product;
import com.supermarket.management.entity.SaleOrder;
import com.supermarket.management.entity.SaleOrderItem;
import com.supermarket.management.repository.ProductRepository;
import com.supermarket.management.repository.SaleOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
    private ProductService productService;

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

    public SaleOrder createOrder(SaleOrder order) {
        order.setStatus(SaleOrder.OrderStatus.PENDING);
        
        for (SaleOrderItem item : order.getItems()) {
            item.setSaleOrder(order);
            
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            
            if (item.getUnitPrice() == null) {
                item.setUnitPrice(product.getSalePrice());
            }
            
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("商品【" + product.getName() + "】库存不足");
            }
            
            item.setProduct(product);
        }
        
        order.calculateSubtotal();
        order.calculateTotalAmount();
        
        return saleOrderRepository.save(order);
    }

    public SaleOrder completeOrder(Long id, BigDecimal paidAmount, SaleOrder.PaymentMethod paymentMethod) {
        SaleOrder order = saleOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (order.getStatus() != SaleOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能完成待支付状态的订单");
        }
        
        if (paidAmount.compareTo(order.getTotalAmount()) < 0) {
            throw new RuntimeException("支付金额不能小于应付金额");
        }
        
        order.setPaidAmount(paidAmount);
        order.setPaymentMethod(paymentMethod);
        order.calculateChangeAmount();
        order.setStatus(SaleOrder.OrderStatus.COMPLETED);
        
        for (SaleOrderItem item : order.getItems()) {
            productService.updateStock(
                    item.getProduct().getId(),
                    item.getQuantity(),
                    InventoryTransaction.TransactionType.SALE_OUT,
                    order.getOrderNo()
            );
        }
        
        return saleOrderRepository.save(order);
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

    public SaleOrder refundOrder(Long id) {
        SaleOrder order = saleOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (order.getStatus() != SaleOrder.OrderStatus.COMPLETED) {
            throw new RuntimeException("只能退款已完成状态的订单");
        }
        
        for (SaleOrderItem item : order.getItems()) {
            productService.updateStock(
                    item.getProduct().getId(),
                    item.getQuantity(),
                    InventoryTransaction.TransactionType.RETURN_IN,
                    order.getOrderNo()
            );
        }
        
        order.setStatus(SaleOrder.OrderStatus.REFUNDED);
        return saleOrderRepository.save(order);
    }

    public String generateReceipt(SaleOrder order) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("========================================\n");
        receipt.append("              超市销售小票              \n");
        receipt.append("========================================\n");
        receipt.append("订单号: ").append(order.getOrderNo()).append("\n");
        receipt.append("日期时间: ").append(order.getOrderDate()).append("\n");
        receipt.append("----------------------------------------\n");
        receipt.append("商品列表:\n");
        
        for (SaleOrderItem item : order.getItems()) {
            receipt.append(item.getProduct().getName())
                    .append(" x").append(item.getQuantity())
                    .append(" 单价:").append(item.getUnitPrice())
                    .append(" 小计:").append(item.getSubtotal())
                    .append("\n");
        }
        
        receipt.append("----------------------------------------\n");
        receipt.append("商品金额: ").append(order.getSubtotal()).append("\n");
        if (order.getDiscountAmount() != null && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append("优惠金额: ").append(order.getDiscountAmount()).append("\n");
        }
        if (order.getTaxAmount() != null && order.getTaxAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append("税费金额: ").append(order.getTaxAmount()).append("\n");
        }
        receipt.append("----------------------------------------\n");
        receipt.append("应付金额: ").append(order.getTotalAmount()).append("\n");
        receipt.append("支付方式: ").append(getPaymentMethodName(order.getPaymentMethod())).append("\n");
        receipt.append("支付金额: ").append(order.getPaidAmount()).append("\n");
        receipt.append("找零金额: ").append(order.getChangeAmount()).append("\n");
        receipt.append("========================================\n");
        receipt.append("              感谢您的光临！             \n");
        receipt.append("========================================\n");
        
        return receipt.toString();
    }

    private String getPaymentMethodName(SaleOrder.PaymentMethod paymentMethod) {
        switch (paymentMethod) {
            case CASH:
                return "现金";
            case WECHAT:
                return "微信支付";
            case ALIPAY:
                return "支付宝";
            case CARD:
                return "银行卡";
            case OTHER:
                return "其他";
            default:
                return "未知";
        }
    }
}
