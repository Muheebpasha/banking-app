package com.bank.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String transactionId;
    private TransactionType type;
    private String fromAccount;
    private String toAccount;
    private int amount;
    private LocalDateTime timestamp;
    private TransactionStatus status;

    public Transaction(TransactionType type, String fromAccount, String toAccount, int amount) {
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.status = TransactionStatus.PENDING; // ✅ ADD THIS
    }

    public String getTransactionId() { return transactionId; }
    public TransactionType getType() { return type; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public int getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "TxnID: " + transactionId +
                " | " + type +
                " | From: " + fromAccount +
                " | To: " + toAccount +
                " | ₹" + amount +
                " | Status:"+ status +
                " | Time=" + timestamp;
    }
}