package com.supermarket.management.entity;

import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_alerts")
public class InventoryAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "预警类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false)
    private AlertType alertType;

    @NotBlank(message = "预警标题不能为空")
    @Size(max = 100, message = "预警标题长度不能超过100个字符")
    @Column(nullable = false)
    private String title;

    @Size(max = 500, message = "预警描述长度不能超过500个字符")
    private String description;

    @Min(value = 0, message = "当前库存不能为负数")
    @Column(name = "current_stock")
    private Integer currentStock;

    @Min(value = 0, message = "预警阈值不能为负数")
    @Column(name = "alert_threshold")
    private Integer alertThreshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status = AlertStatus.NEW;

    @Size(max = 500, message = "处理备注长度不能超过500个字符")
    @Column(name = "resolved_remarks")
    private String resolvedRemarks;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id")
    private Product product;

    public enum AlertType {
        LOW_STOCK, // 低库存预警
        OUT_OF_STOCK, // 缺货预警
        OVER_STOCK, // 超库存预警
        EXPIRATION // 过期预警
    }

    public enum AlertStatus {
        NEW, // 新预警
        IN_PROGRESS, // 处理中
        RESOLVED, // 已解决
        IGNORED // 已忽略
    }

    public InventoryAlert() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    public Integer getAlertThreshold() {
        return alertThreshold;
    }

    public void setAlertThreshold(Integer alertThreshold) {
        this.alertThreshold = alertThreshold;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getResolvedRemarks() {
        return resolvedRemarks;
    }

    public void setResolvedRemarks(String resolvedRemarks) {
        this.resolvedRemarks = resolvedRemarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "InventoryAlert{" +
                "id=" + id +
                ", alertType=" + alertType +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", currentStock=" + currentStock +
                ", alertThreshold=" + alertThreshold +
                ", status=" + status +
                ", resolvedRemarks='" + resolvedRemarks + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", resolvedAt=" + resolvedAt +
                ", product=" + product +
                '}';
    }
}
