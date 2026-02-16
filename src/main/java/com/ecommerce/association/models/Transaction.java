package com.ecommerce.association.models;

import java.util.List;

public class Transaction {
    private String transactionId;
    private List<String> items;

    public Transaction(String transactionId, List<String> items) {
        this.transactionId = transactionId;
        this.items = items;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public List<String> getItems() {
        return items;
    }
}
