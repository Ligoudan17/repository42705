package com.supermarket.management.controller;

import com.supermarket.management.entity.InventoryAlert;
import com.supermarket.management.service.InventoryAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory-alerts")
@CrossOrigin(origins = "*")
public class InventoryAlertController {

    @Autowired
    private InventoryAlertService inventoryAlertService;

    @GetMapping
    public ResponseEntity<List<InventoryAlert>> getAllAlerts() {
        List<InventoryAlert> alerts = inventoryAlertService.findAll();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryAlert> getAlertById(@PathVariable Long id) {
        return inventoryAlertService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public ResponseEntity<List<InventoryAlert>> getActiveAlerts() {
        List<InventoryAlert> alerts = inventoryAlertService.findActiveAlerts();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<InventoryAlert>> getAlertsByStatus(@PathVariable InventoryAlert.AlertStatus status) {
        List<InventoryAlert> alerts = inventoryAlertService.findByStatus(status);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/type/{alertType}")
    public ResponseEntity<List<InventoryAlert>> getAlertsByType(@PathVariable InventoryAlert.AlertType alertType) {
        List<InventoryAlert> alerts = inventoryAlertService.findByAlertType(alertType);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<InventoryAlert>> getAlertsByProduct(@PathVariable Long productId) {
        List<InventoryAlert> alerts = inventoryAlertService.findByProductId(productId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAlertStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("newAlertsCount", inventoryAlertService.countNewAlerts());
        statistics.put("activeAlerts", inventoryAlertService.findActiveAlerts().size());
        return ResponseEntity.ok(statistics);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<InventoryAlert> updateAlertStatus(
            @PathVariable Long id,
            @RequestParam InventoryAlert.AlertStatus status,
            @RequestParam(required = false) String remarks) {
        try {
            InventoryAlert alert = inventoryAlertService.updateStatus(id, status, remarks);
            return ResponseEntity.ok(alert);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
