package org.example.bank.concurrency;

import org.example.bank.domain.AccountUtils;
import org.example.bank.domain.BankAccount;

import java.util.Comparator;
import java.util.List;

final class BankMonitor implements Runnable
{
    private static final long CHECK_INTERVAL_MS = 10;

    private final List<BankAccount> orderedAccounts;
    private final double expectedTotal;

    BankMonitor(List<BankAccount> accounts, double expectedTotal)
    {
        if (accounts.stream().map(BankAccount::getNumber).distinct().count() != accounts.size())
            throw new IllegalArgumentException("Monitor requires unique account numbers");

        this.orderedAccounts = accounts.stream()
                .sorted(Comparator.comparing(account -> account.getNumber().value()))
                .toList();
        this.expectedTotal = expectedTotal;
    }

    @Override
    public void run()
    {
        try
        {
            while (!Thread.currentThread().isInterrupted())
            {
                double total = snapshotTotal(0);
                System.out.printf("[MONITOR] total=%.0f %s%n", total, total == expectedTotal ? "OK" : "ERROR");
                Thread.sleep(CHECK_INTERVAL_MS);
            }
        }
        catch (InterruptedException exception)
        {
            Thread.currentThread().interrupt();
        }
    }

    private double snapshotTotal(int index)
    {
        if (index == orderedAccounts.size())
            return AccountUtils.totalBalance(orderedAccounts);

        // Как и при переводе, мониторы захватываются по возрастанию номера.
        synchronized (orderedAccounts.get(index))
        {
            return snapshotTotal(index + 1);
        }
    }
}
