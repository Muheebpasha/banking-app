package com.bank.application;
import java.util.List;

import com.bank.domain.event.TransactionEvent;
import com.bank.domain.model.Account;
import com.bank.domain.model.Money;
import com.bank.domain.model.Transaction;
import com.bank.domain.model.TransactionStatus;
import com.bank.domain.model.TransactionType;
import com.bank.domain.service.TransferDomainService;
import com.bank.infrastructure.messaging.EventPublisher;
import com.bank.domain.repository.AccountRepository;
import com.bank.domain.repository.TransactionRepository;

public class BankApplicationService {

    private AccountRepository repo;
    private TransferDomainService transferService;
    private final TransactionRepository txnRepo;
    private final EventPublisher eventPublisher;

    public BankApplicationService(AccountRepository repo,
                              TransferDomainService transferService,
                              TransactionRepository txnRepo,
                              EventPublisher eventPublisher) {
        this.repo = repo;
        this.transferService = transferService;
        this.txnRepo = txnRepo;
        this.eventPublisher = eventPublisher;
    }

    

    public void transfer(String from, String to, int amount) {

        Transaction transferTxn = new Transaction(
                TransactionType.TRANSFER,
                from,
                to,
                amount
        );

        Account sender = repo.findById(from);
        Account receiver = repo.findById(to);

        if (sender == null || receiver == null) {
            transferTxn.setStatus(TransactionStatus.FAILED);
            txnRepo.save(transferTxn);

            System.out.println("❌ Invalid accounts");

            publishEvent(transferTxn); // ✅ publish even if failed
            return;
        }

        // 🔥 DEADLOCK PREVENTION
        Account first = from.compareTo(to) < 0 ? sender : receiver;
        Account second = first == sender ? receiver : sender;

        first.getLock().lock();
        second.getLock().lock();

        try {
            transferService.transfer(sender, receiver, new Money(amount));

            repo.save(sender);
            repo.save(receiver);

            transferTxn.setStatus(TransactionStatus.SUCCESS);
            System.out.println("🔁 Transfer successful");

        } catch (Exception e) {
            transferTxn.setStatus(TransactionStatus.FAILED);
            System.out.println("❌ Transfer failed: " + e.getMessage());

        } finally {
            second.getLock().unlock();
            first.getLock().unlock();
        }

        txnRepo.save(transferTxn);

        publishEvent(transferTxn); // ✅ always publish
    }

    public void createAccount(String accNo, String name) {

        if (repo.findById(accNo) != null) {
            System.out.println("❌ Account already exists");
            return;
        }

        Account account = new Account(accNo, name);

        repo.save(account);

        System.out.println("✅ Account created successfully");
    }

    public void deposit(String accNo, int amount) {

        // ✅ Create transaction first
        Transaction txn = new Transaction(
                TransactionType.DEPOSIT,
                null,
                accNo,
                amount
        );

        try {
            Account account = repo.findById(accNo);

            if (account == null) {
                throw new RuntimeException("Account not found");
            }

            // 🔒 Lock for thread safety
            account.getLock().lock();
            try {
                account.deposit(new Money(amount));
            } finally {
                account.getLock().unlock();
            }

            repo.save(account);

            txn.setStatus(TransactionStatus.SUCCESS);
            System.out.println("💰 Deposited ₹" + amount + " to " + accNo);

        } catch (Exception e) {
            // ❌ FIX: previously invalid finally block
            txn.setStatus(TransactionStatus.FAILED);
            System.out.println("❌ " + e.getMessage());
        }

        // ✅ Always save transaction
        txnRepo.save(txn);

        // ✅ Always publish event
        publishEvent(txn);
    }

    public void withdraw(String accNo, int amount) {

        Transaction txn = new Transaction(
                TransactionType.WITHDRAW,
                accNo,
                null,
                amount
        );

        try {
            Account account = repo.findById(accNo);

            if (account == null) {
                throw new RuntimeException("Account not found");
            }

            account.getLock().lock(); // 🔒 concurrency safety
            try {
                account.withdraw(new Money(amount));
            } finally {
                account.getLock().unlock();
            }

            repo.save(account);

            txn.setStatus(TransactionStatus.SUCCESS);
            System.out.println("💸 Withdrawn ₹" + amount + " from " + accNo);

        } catch (Exception e) {
            txn.setStatus(TransactionStatus.FAILED);
            System.out.println("❌ " + e.getMessage());
        }

        txnRepo.save(txn);      // ✅ persist
        publishEvent(txn);      // ✅ publish
    }

    public void rollback() {
        Transaction last = txnRepo.getLastTransaction();

        if (last == null) {
            System.out.println("⚠️ Nothing to rollback");
            return;
        }

        switch (last.getType()) {

            case DEPOSIT:
                Account depositAcc = repo.findById(last.getToAccount());
                depositAcc.getLock().lock();
                try {
                    depositAcc.withdraw(new Money(last.getAmount()));
                } finally {
                    depositAcc.getLock().unlock();
                }
                repo.save(depositAcc);
                break;

            case WITHDRAW:
                Account withdrawAcc = repo.findById(last.getFromAccount());
                withdrawAcc.getLock().lock();
                try {
                    withdrawAcc.deposit(new Money(last.getAmount()));
                } finally {
                    withdrawAcc.getLock().unlock();
                }
                repo.save(withdrawAcc);
                break;

            case TRANSFER:
                Account sender = repo.findById(last.getFromAccount());
                Account receiver = repo.findById(last.getToAccount());

                // 🔥 Lock ordering to avoid deadlock
                Account first = last.getFromAccount().compareTo(last.getToAccount()) < 0 ? sender : receiver;
                Account second = first == sender ? receiver : sender;

                first.getLock().lock();
                second.getLock().lock();

                try {
                    sender.deposit(new Money(last.getAmount()));
                    receiver.withdraw(new Money(last.getAmount()));
                } finally {
                    second.getLock().unlock();
                    first.getLock().unlock();
                }

                repo.save(sender);
                repo.save(receiver);
                break;
        }

       // ✅ Mark transaction as rolled back
        last.setStatus(TransactionStatus.ROLLED_BACK);

        // ✅ Save updated transaction state
        txnRepo.save(last);

        // ✅ Publish rollback event (important for audit systems)
        publishEvent(last);

        System.out.println("↩️ Rolled back: " + last.getTransactionId());

        System.out.println("↩️ Rolled back: " + last.getTransactionId());
    }

    // ✅ Centralized event publishing
    private void publishEvent(Transaction txn) {
        eventPublisher.publish(
                new TransactionEvent(
                        txn.getTransactionId(),
                        txn.getType(),
                        txn.getStatus()
                )
        );
    }

    public void checkBalance(String accNo) {
        Account account = repo.findById(accNo);

        if (account == null) {
            System.out.println("❌ Account not found");
            return;
        }

        // 🔒 Optional: lock if you want strong consistency
        account.getLock().lock();
        try {
            System.out.println("💰 Balance for " + accNo + " = ₹" + account.getBalance());
        } finally {
            account.getLock().unlock();
        }
    }

    public void printTransactions() {

        List<Transaction> transactions = txnRepo.findAll();

        if (transactions.isEmpty()) {
            System.out.println("⚠️ No transactions found");
            return;
        }

        System.out.println("\n📜 Transaction History:");

        for (Transaction txn : transactions) {
            System.out.println(txn);
        }
    }
    public void getTransactionsByAccount(String accNo) {

        List<Transaction> transactions = txnRepo.findAll();

        boolean found = false;

        for (Transaction txn : transactions) {
            if (accNo.equals(txn.getFromAccount()) ||
                accNo.equals(txn.getToAccount())) {

                System.out.println(txn);
                found = true;
            }
        }

        if (!found) {
            System.out.println("⚠️ No transactions found for account: " + accNo);
        }
    }

    public void getTransactionsByType(TransactionType type) {

        List<Transaction> transactions = txnRepo.findAll();

        boolean found = false;

        for (Transaction txn : transactions) {
            if (txn.getType() == type) {
                System.out.println(txn);
                found = true;
            }
        }

        if (!found) {
            System.out.println("⚠️ No transactions found for type: " + type);
        }
    }

    public void getTransactionById(String txnId) {

        List<Transaction> transactions = txnRepo.findAll();

        for (Transaction txn : transactions) {
            if (txn.getTransactionId().equals(txnId)) {
                System.out.println(txn);
                return;
            }
        }

        System.out.println("❌ Transaction not found: " + txnId);
    }
}