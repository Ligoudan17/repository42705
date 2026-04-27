package com.supermarket.management.service;

import com.supermarket.management.entity.InventoryAlert;
import com.supermarket.management.repository.InventoryAlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InventoryAlertService {

    @Autowired
    private InventoryAlertRepository inventoryAlertRepository;

    @Autowired
    private ProductService productService;

    public List<InventoryAlert> findAll() {
        return inventoryAlertRepository.findAll();
    }

    public Optional<InventoryAlert> findById(Long id) {
        return inventoryAlertRepository.findById(id);
    }

    public List<InventoryAlert> findActiveAlerts() {
        return inventoryAlertRepository.findActiveAlerts();
    }

    public List<InventoryAlert> findByStatus(InventoryAlert.AlertStatus status) {
        return inventoryAlertRepository.findByStatus(status);
    }

    public List<InventoryAlert> findByAlertType(InventoryAlert.AlertType alertType) {
        return inventoryAlertRepository.findByAlertType(alertType);
    }

    public List<InventoryAlert> findByProductId(Long productId) {
        return inventoryAlertRepository.findByProductId(productId);
    }

    public Long countNewAlerts() {
        return inventoryAlertRepository.countNewAlerts();
    }

    public InventoryAlert updateStatus(Long id, InventoryAlert.AlertStatus status, String remarks) {
        InventoryAlert alert = inventoryAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警不存在"));
        
        alert.setStatus(status);
        if (remarks != null) {
            alert.setResolvedRemarks(remarks);
        }
        
        if (status == InventoryAlert.AlertStatus.RESOLVED || status == InventoryAlert.AlertStatus.IGNORED) {
            alert.setResolvedAt(LocalDateTime.now());
        }
        
        return inventoryAlertRepository.save(alert);
    }

    @Scheduled(fixedRateString = "${supermarket.inventory.check-interval:3600000}")
    public void checkInventoryAlert() {
        productService.findLowStockProducts().forEach(product -> {
            List<InventoryAlert> activeAlerts = inventoryAlertRepository.findByProductIdAndStatus(
                    product.getId(), InventoryAlert.AlertStatus.NEW);
            
            if (activeAlerts.isEmpty()) {
                InventoryAlert alert = new InventoryAlert();
                alert.setProduct(product);
                alert.setAlertType(product.getStock() <= 0 ? 
                        InventoryAlert.AlertType.OUT_OF_STOCK : InventoryAlert.AlertType.LOW_STOCK);
                alert.setTitle(product.getStock() <= 0 ? "商品缺货预警" : "商品低库存预警");
                alert.setDescription(String.format("商品【%s】当前库存为%d，预警阈值为%d",
                        product.getName(), product.getStock(), product.getAlertThreshold()));
                alert.setCurrentStock(product.getStock());
                alert.setAlertThreshold(product.getAlertThreshold());
                inventoryAlertRepository.save(alert);
            }
        });
    }
}
