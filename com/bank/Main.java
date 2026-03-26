package com.bank;

import com.bank.application.BankApplicationService;
import com.bank.domain.model.TransactionType;
import com.bank.domain.service.TransferDomainService;
import com.bank.infrastructure.messaging.SimpleEventPublisher;
import com.bank.infrastructure.repository.InMemoryAccountRepository;
import com.bank.infrastructure.repository.InMemoryTransactionRepository;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // ✅ Manual Dependency Injection (DDD)
         BankApplicationService bank =
                new BankApplicationService(
                        new InMemoryAccountRepository(),
                        new TransferDomainService(),
                        new InMemoryTransactionRepository(),
                        new SimpleEventPublisher()
                );

        System.out.println("🚀 Bank System Started...");

        while (true) {

            // ✅ Clean Menu UI
            System.out.println("\n===== BANK MENU =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Rollback");
            System.out.println("6. Check Balance");
            System.out.println("7. Transaction History");
            System.out.println("8. Filter by Account");
            System.out.println("9. Filter by Type");
            System.out.println("10. Search Transaction");
            System.out.println("11. Exit");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (Exception e) {
                System.out.println("❌ Invalid input");
                continue;
            }

            if (choice == 11) {
                System.out.println("👋 Exiting Bank App");
                break;
            }

            try {
                switch (choice) {

                    case 1:
                        System.out.print("Account No: ");
                        String accNo = sc.nextLine();

                        System.out.print("Name: ");
                        String name = sc.nextLine();

                        bank.createAccount(accNo, name);
                        break;

                    case 2:
                        System.out.print("Account No: ");
                        accNo = sc.nextLine();

                        System.out.print("Amount: ");
                        int depositAmount = Integer.parseInt(sc.nextLine());

                        if (depositAmount <= 0) {
                            System.out.println("❌ Invalid amount");
                            break;
                        }

                        bank.deposit(accNo, depositAmount);
                        break;

                    case 3:
                        System.out.print("Account No: ");
                        accNo = sc.nextLine();

                        System.out.print("Amount: ");
                        int withdrawAmount = Integer.parseInt(sc.nextLine());

                        if (withdrawAmount <= 0) {
                            System.out.println("❌ Invalid amount");
                            break;
                        }

                        bank.withdraw(accNo, withdrawAmount);
                        break;

                    case 4:
                        System.out.print("From Account: ");
                        String from = sc.nextLine();

                        System.out.print("To Account: ");
                        String to = sc.nextLine();

                        System.out.print("Amount: ");
                        int transferAmount = Integer.parseInt(sc.nextLine());

                        if (transferAmount <= 0) {
                            System.out.println("❌ Invalid amount");
                            break;
                        }

                        bank.transfer(from, to, transferAmount);
                        break;

                    case 5:
                        bank.rollback();
                        break;

                    case 6:
                        System.out.print("Account No: ");
                        accNo = sc.nextLine();

                        bank.checkBalance(accNo);
                        break;

                    case 7:
                        bank.printTransactions();
                        break;

                    case 8:
                        System.out.print("Account No: ");
                        accNo = sc.nextLine();

                        bank.getTransactionsByAccount(accNo);
                        break;

                    case 9:
                        System.out.print("Enter type (DEPOSIT/WITHDRAW/TRANSFER): ");
                        String typeInput = sc.nextLine().toUpperCase();

                        try {
                            TransactionType type = TransactionType.valueOf(typeInput);
                            bank.getTransactionsByType(type);
                        } catch (IllegalArgumentException e) {
                            System.out.println("❌ Invalid transaction type");
                        }
                        break;

                    case 10:
                        System.out.print("Enter Transaction ID: ");
                        String txnId = sc.nextLine();

                        bank.getTransactionById(txnId);
                        break;

                    default:
                        System.out.println("❌ Invalid choice");
                }

            } catch (Exception e) {
                // ✅ Global safety (very important)
                System.out.println("❌ Error: " + e.getMessage());
            }
        }

        sc.close();
    }
}