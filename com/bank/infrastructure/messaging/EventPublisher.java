package com.bank.infrastructure.messaging;

import com.bank.domain.event.TransactionEvent;

public interface EventPublisher {
    void publish(TransactionEvent event);
}
