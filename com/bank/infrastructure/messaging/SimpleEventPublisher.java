package com.bank.infrastructure.messaging;

import com.bank.domain.event.TransactionEvent;

public class SimpleEventPublisher implements EventPublisher {

    @Override
    public void publish(TransactionEvent event) {
        System.out.println("📢 EVENT PUBLISHED: "
                + event.getTxnId()
                + " | " + event.getType()
                + " | " + event.getStatus());
    }
}