package com.supermarket.management.event;

import com.supermarket.management.entity.InventoryTransaction;

public class InventoryUpdateEvent {

    private final Long productId;
    private final int quantity;
    private final InventoryTransaction.TransactionType transactionType;
    private final String referenceNo;

    public InventoryUpdateEvent(Long productId, int quantity, 
                                InventoryTransaction.TransactionType transactionType, 
                                String referenceNo) {
        this.productId = productId;
        this.quantity = quantity;
        this.transactionType = transactionType;
        this.referenceNo = referenceNo;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public InventoryTransaction.TransactionType getTransactionType() {
        return transactionType;
    }

    public String getReferenceNo() {
        return referenceNo;
    }
}
