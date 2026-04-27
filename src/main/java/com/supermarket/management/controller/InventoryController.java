package com.supermarket.management.controller;

import com.supermarket.management.entity.InventoryTransaction;
import com.supermarket.management.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/transactions")
    public ResponseEntity<List<InventoryTransaction>> getAllTransactions() {
        List<InventoryTransaction> transactions = inventoryService.findAll();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/product/{productId}")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByProduct(@PathVariable Long productId) {
        List<InventoryTransaction> transactions = inventoryService.findByProductId(productId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/type/{transactionType}")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByType(@PathVariable InventoryTransaction.TransactionType transactionType) {
        List<InventoryTransaction> transactions = inventoryService.findByTransactionType(transactionType);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/reference/{referenceNo}")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByReference(@PathVariable String referenceNo) {
        List<InventoryTransaction> transactions = inventoryService.findByReferenceNo(referenceNo);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/date-range")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<InventoryTransaction> transactions = inventoryService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/product/{productId}/date-range")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsByProductAndDateRange(
            @PathVariable Long productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<InventoryTransaction> transactions = inventoryService.findByProductIdAndDateRange(productId, startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/adjust")
    public ResponseEntity<Void> adjustStock(
            @RequestParam Long productId,
            @RequestParam int quantity,
            @RequestParam InventoryTransaction.TransactionType transactionType,
            @RequestParam(required = false) String remarks) {
        try {
            inventoryService.adjustStock(productId, quantity, transactionType, remarks);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/check")
    public ResponseEntity<Void> checkStock(
            @RequestParam Long productId,
            @RequestParam int actualStock,
            @RequestParam(required = false) String remarks) {
        try {
            inventoryService.checkStock(productId, actualStock, remarks);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
