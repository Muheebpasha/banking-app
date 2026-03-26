package com.bank.infrastructure.repository;

import com.bank.domain.model.Transaction;
import com.bank.domain.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final Deque<Transaction> history = new ConcurrentLinkedDeque<>();

    @Override
    public void save(Transaction txn) {
        history.addLast(txn); // push transaction
    }

    @Override
    public Transaction getLastTransaction() {
        return history.pollLast(); // thread-safe pop
    }

    @Override
    public List<Transaction> findAll() {
     return new ArrayList<>(history); // snapshot copy
    }
}