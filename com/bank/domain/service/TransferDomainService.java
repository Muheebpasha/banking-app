package com.bank.domain.service;

import com.bank.domain.model.Account;
import com.bank.domain.model.Money;   

public class TransferDomainService {

    public void transfer(Account sender, Account receiver, Money amount) {

        if (sender.isBlocked() || receiver.isBlocked()) {
            throw new RuntimeException("Account blocked");
        }

        sender.withdraw(amount);
        receiver.deposit(amount);
    }
}

/*

👉 Why?

Logic involves multiple aggregates
So it belongs to Domain Service

*/