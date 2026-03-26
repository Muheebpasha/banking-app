package com.bank.domain.model;

import java.util.concurrent.locks.ReentrantLock;

public class Account {

    private final String accountNumber;
    private final String name;
    private int balance;
    private boolean blocked;
    private final ReentrantLock lock = new ReentrantLock();

    // ✅ Constructor (still needed)
    public Account(String accountNumber, String name) {
        if (accountNumber == null || name == null) {
            throw new IllegalArgumentException("Invalid account details");
        }
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = 0;
        this.blocked = false;
    }

    // ✅ Domain behavior (not just setters)
    public void deposit(Money money) {
        if (blocked) throw new RuntimeException("Account blocked");
        balance += money.getAmount();
    }

    public void withdraw(Money money) {
        if (blocked) throw new RuntimeException("Account blocked");

        if (balance < money.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }

        balance -= money.getAmount();
    }

    public void block() {
        this.blocked = true;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public int getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getName() {
        return name;
    }

    public ReentrantLock getLock() {
        return lock;
    }
}