package com.bank.infrastructure.fraud;

import java.util.*;

public class FraudDetector {
    private Map<String, Queue<Long>> userTransactions = new HashMap<>();

    public boolean isFraud(String accountNumber) {
        userTransactions.putIfAbsent(accountNumber, new LinkedList<>());
        Queue<Long> queue = userTransactions.get(accountNumber);

        long now = System.currentTimeMillis();

        while (!queue.isEmpty() && now - queue.peek() > 60000) {
            queue.poll();
        }

        queue.add(now);

        return queue.size() > 3;
    }
}