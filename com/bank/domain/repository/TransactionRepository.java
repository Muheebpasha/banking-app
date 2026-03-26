package com.bank.domain.repository;

import java.util.List;

import com.bank.domain.model.Transaction;

public interface TransactionRepository {
    void save(Transaction txn);
    Transaction getLastTransaction();
    List<Transaction> findAll();
}
