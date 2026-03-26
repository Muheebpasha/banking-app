package com.bank.config;

import com.bank.application.BankApplicationService;
import com.bank.domain.repository.AccountRepository;
import com.bank.domain.repository.TransactionRepository;
import com.bank.domain.service.TransferDomainService;
import com.bank.infrastructure.messaging.EventPublisher;
import com.bank.infrastructure.messaging.SimpleEventPublisher;
import com.bank.infrastructure.repository.InMemoryAccountRepository;
import com.bank.infrastructure.repository.InMemoryTransactionRepository;

public class AppConfig {

    public static BankApplicationService createApp() {

        AccountRepository accountRepo = new InMemoryAccountRepository();
        TransactionRepository txnRepo = new InMemoryTransactionRepository();
        TransferDomainService transferService = new TransferDomainService();
        EventPublisher publisher = new SimpleEventPublisher();

        return new BankApplicationService(
                accountRepo,
                transferService,
                txnRepo,
                publisher
        );
    }
}