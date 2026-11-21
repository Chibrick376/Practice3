package org.example;

import org.example.bank.adapters.ConsoleNotificationService;
import org.example.bank.adapters.LoggingNotificationDecorator;
import org.example.bank.application.BlockedAccountRegistry;
import org.example.bank.application.TransactionJournal;
import org.example.bank.application.TransferEventPublisher;
import org.example.bank.application.TransferService;
import org.example.bank.domain.AccountFactory;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.AccountType;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DefaultAccountFactory;
import org.example.bank.domain.InsufficientFundsException;
import org.example.bank.domain.NoCommission;
import org.example.bank.domain.PercentCommission;
import org.example.bank.domain.TransferLimitExceededException;
import org.example.bank.ports.NotificationService;

public class Demo
{

    public static void main(String[] args)
    {
        AccountFactory accountFactory = new DefaultAccountFactory();
        NotificationService notificationService = new LoggingNotificationDecorator(
                new ConsoleNotificationService());
        TransferEventPublisher transferEvents = new TransferEventPublisher();
        transferEvents.subscribe(transaction ->
                notificationService.notify("Transfer " + transaction.amount() + " completed"));

        TransferService transferService = new TransferService(
                new NoCommission(),
                new BlockedAccountRegistry(),
                new TransactionJournal(),
                transferEvents
        );

        BankAccount from = accountFactory.create(
                AccountType.DEBIT, new AccountNumber("0000000001"), "Ivan", 10_000);
        BankAccount to = accountFactory.create(
                AccountType.DEBIT, new AccountNumber("0000000002"), "Petr", 2_000);

        System.out.println("=== Успешный перевод ===");
        try
        {
            transferService.transfer(from, to, 5_000);
            System.out.println("Transfer completed");
        }
        catch (InsufficientFundsException e)
        {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("from: " + from);
        System.out.println("to:   " + to);

        System.out.println();
        System.out.println("=== Неуспешный перевод (не хватает денег) ===");
        try
        {
            transferService.transfer(from, to, 5_000);
            System.out.println("Transfer completed");
        }
        catch (InsufficientFundsException e)
        {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("from: " + from);
        System.out.println("to:   " + to);

        System.out.println();
        System.out.println("=== Перевод с превышением лимита ===");
        try
        {
            transferService.transfer(from, to, 100_000);
            System.out.println("Transfer completed");
        }
        catch (TransferLimitExceededException e)
        {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("from: " + from);
        System.out.println("to:   " + to);

        System.out.println();
        System.out.println("=== Перевод на тот же счёт ===");
        try
        {
            transferService.transfer(from, from, 100);
            System.out.println("Transfer completed");
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("from: " + from);

        System.out.println();
        System.out.println("=== Перевод с комиссией 1% ===");
        TransferService withCommission = new TransferService(
                new PercentCommission(1),
                new BlockedAccountRegistry(),
                new TransactionJournal(),
                transferEvents
        );
        BankAccount from2 = accountFactory.create(
                AccountType.DEBIT, new AccountNumber("0000000003"), "Anna", 20_000);
        BankAccount to2 = accountFactory.create(
                AccountType.DEBIT, new AccountNumber("0000000004"), "Olga", 1_000);

        try
        {
            withCommission.transfer(from2, to2, 10_000);
            System.out.println("Transfer completed");
        }
        catch (InsufficientFundsException e)
        {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("from: " + from2);
        System.out.println("to:   " + to2);
    }
}