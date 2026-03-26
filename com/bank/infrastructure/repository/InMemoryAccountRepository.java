package com.bank.infrastructure.repository;
import com.bank.domain.model.Account;
import com.bank.domain.repository.AccountRepository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {

    private Map<String, Account> db = new ConcurrentHashMap<>();

    @Override
    public Account findById(String id) {
        return db.get(id);
    }
    @Override
    public void save(Account acc) {
        db.put(acc.getAccountNumber(), acc);
    }

}