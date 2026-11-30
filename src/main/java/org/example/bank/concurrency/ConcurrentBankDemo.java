package org.example.bank.concurrency;

import org.example.bank.application.BlockedAccountRegistry;
import org.example.bank.application.TransactionJournal;
import org.example.bank.application.TransferService;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.AccountUtils;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DebitAccount;
import org.example.bank.domain.NoCommission;

import java.util.List;

public class ConcurrentBankDemo
{
    private static final int CLIENT_COUNT = 5;
    private static final int ATTEMPTS_PER_CLIENT = 10_000;
    private static final double STARTING_BALANCE = 100_000;

    public static void main(String[] args)
    {
        List<BankAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("0000000001"), "A", STARTING_BALANCE),
                new DebitAccount(new AccountNumber("0000000002"), "B", STARTING_BALANCE),
                new DebitAccount(new AccountNumber("0000000003"), "C", STARTING_BALANCE),
                new DebitAccount(new AccountNumber("0000000004"), "D", STARTING_BALANCE),
                new DebitAccount(new AccountNumber("0000000005"), "E", STARTING_BALANCE));

        double initialTotal = AccountUtils.totalBalance(accounts);

        TransferStatistics statistics = new TransferStatistics();
        BankClient[] clients = new BankClient[CLIENT_COUNT];
        Thread[] threads = new Thread[CLIENT_COUNT];

        for (int i = 0; i < CLIENT_COUNT; i++)
        {
            TransferService transfers = new TransferService(
                    new NoCommission(), message -> {}, new BlockedAccountRegistry(), new TransactionJournal());
            clients[i] = new BankClient(accounts, transfers, statistics, ATTEMPTS_PER_CLIENT);
            threads[i] = new Thread(clients[i], "bank-client-" + (i + 1));
        }

        for (Thread thread : threads)
        {
            thread.start();
        }

        Thread monitor = new Thread(new BankMonitor(accounts, initialTotal), "bank-monitor");
        monitor.start();

        try
        {
            awaitThreads(threads);
        }
        finally
        {
            monitor.interrupt();
            awaitThreads(monitor);
        }
        double finalTotal = AccountUtils.totalBalance(accounts);

        for (int i = 0; i < CLIENT_COUNT; i++)
        {
            System.out.printf("%s: attempts=%d, rejected=%d%n",
                    threads[i].getName(), ATTEMPTS_PER_CLIENT, clients[i].failedTransfers());
        }
        for (BankAccount account : accounts)
        {
            System.out.printf("Account %s = %.0f%n", account.getOwner(), account.getBalance());
        }
        System.out.printf("INITIAL_TOTAL = %.0f%n", initialTotal);
        System.out.printf("FINAL_TOTAL = %.0f%n", finalTotal);
        System.out.println("Invariant preserved: " + (initialTotal == finalTotal));

        int successes = statistics.successfulTransfers();
        int failures = statistics.failedTransfers();
        int totalAttempts = CLIENT_COUNT * ATTEMPTS_PER_CLIENT;
        System.out.printf("successfulTransfers=%d, failedTransfers=%d, totalAttempts=%d%n",
                successes, failures, totalAttempts);
        if (successes + failures != totalAttempts)
            throw new IllegalStateException("Transfer counts do not match the number of attempts");
    }

    private static void awaitThreads(Thread... threads)
    {
        boolean interrupted = false;
        for (Thread thread : threads)
        {
            while (thread.isAlive())
            {
                try
                {
                    thread.join();
                }
                catch (InterruptedException exception)
                {
                    interrupted = true;
                }
            }
        }
        if (interrupted)
            Thread.currentThread().interrupt();
    }
}
