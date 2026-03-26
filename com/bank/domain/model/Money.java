package com.bank.domain.model;

public class Money {
    private final int amount;

    public Money(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Invalid amount");
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }
}

/*

👉 Why?

Immutable ✅
Safe ✅
Domain expressive ✅

*/