package com.supermarket.management.controller;

import com.supermarket.management.entity.SaleOrder;
import com.supermarket.management.service.SaleOrderService;
import com.supermarket.management.util.ReceiptGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sale-orders")
@CrossOrigin(origins = "*")
public class SaleOrderController {

    @Autowired
    private SaleOrderService saleOrderService;

    @GetMapping
    public ResponseEntity<List<SaleOrder>> getAllSaleOrders() {
        List<SaleOrder> orders = saleOrderService.findAll();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleOrder> getSaleOrderById(@PathVariable Long id) {
        return saleOrderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order-no/{orderNo}")
    public ResponseEntity<SaleOrder> getSaleOrderByOrderNo(@PathVariable String orderNo) {
        return saleOrderService.findByOrderNo(orderNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<SaleOrder>> getSaleOrdersByStatus(@PathVariable SaleOrder.OrderStatus status) {
        List<SaleOrder> orders = saleOrderService.findByStatus(status);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/payment-method/{paymentMethod}")
    public ResponseEntity<List<SaleOrder>> getSaleOrdersByPaymentMethod(@PathVariable SaleOrder.PaymentMethod paymentMethod) {
        List<SaleOrder> orders = saleOrderService.findByPaymentMethod(paymentMethod);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<SaleOrder>> getRecentOrders() {
        List<SaleOrder> orders = saleOrderService.findRecentOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<SaleOrder>> getSaleOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<SaleOrder> orders = saleOrderService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getSalesStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalSales", saleOrderService.calculateTotalSales(startDate, endDate));
        statistics.put("completedOrders", saleOrderService.countCompletedOrders(startDate, endDate));
        return ResponseEntity.ok(statistics);
    }

    @PostMapping
    public ResponseEntity<SaleOrder> createSaleOrder(@RequestBody SaleOrder order) {
        try {
            SaleOrder savedOrder = saleOrderService.createOrder(order);
            return ResponseEntity.ok(savedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<SaleOrder> completeSaleOrder(
            @PathVariable Long id,
            @RequestParam BigDecimal paidAmount,
            @RequestParam(required = false, defaultValue = "CASH") SaleOrder.PaymentMethod paymentMethod) {
        try {
            SaleOrder order = saleOrderService.completeOrder(id, paidAmount, paymentMethod);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<SaleOrder> cancelSaleOrder(@PathVariable Long id) {
        try {
            SaleOrder order = saleOrderService.cancelOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/refund")
    public ResponseEntity<SaleOrder> refundSaleOrder(@PathVariable Long id) {
        try {
            SaleOrder order = saleOrderService.refundOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<String> getReceipt(@PathVariable Long id) {
        return saleOrderService.findById(id)
                .map(order -> ResponseEntity.ok(ReceiptGenerator.generateTextReceipt(order)))
                .orElse(ResponseEntity.notFound().build());
    }
}
