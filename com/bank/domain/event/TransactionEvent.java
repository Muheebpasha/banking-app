package com.bank.domain.event;

import com.bank.domain.model.TransactionStatus;
import com.bank.domain.model.TransactionType;

public class TransactionEvent {

    private final String txnId;
    private final TransactionType type;
    private final TransactionStatus status;

    public TransactionEvent(String txnId, TransactionType type, TransactionStatus status) {
        this.txnId = txnId;
        this.type = type;
        this.status = status;
    }

    public String getTxnId() { return txnId; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
}