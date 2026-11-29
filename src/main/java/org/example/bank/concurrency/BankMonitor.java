package org.example.bank.concurrency;

import org.example.bank.domain.AccountUtils;
import org.example.bank.domain.BankAccount;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

final class BankMonitor implements Runnable
{
    private static final long CHECK_INTERVAL_MS = 10;

    private final List<BankAccount> orderedAccounts;
    private final double expectedTotal;
    private final Thread[] clients;

    BankMonitor(List<BankAccount> accounts, double expectedTotal, Thread[] clients)
    {
        if (accounts.stream().map(BankAccount::getNumber).distinct().count() != accounts.size())
            throw new IllegalArgumentException("Monitor requires unique account numbers");

        this.orderedAccounts = accounts.stream()
                .sorted(Comparator.comparing(account -> account.getNumber().value()))
                .toList();
        this.expectedTotal = expectedTotal;
        this.clients = clients.clone();
    }

    @Override
    public void run()
    {
        do
        {
            double total = snapshotTotal(0);
            System.out.printf("[MONITOR] total=%.0f %s%n", total, total == expectedTotal ? "OK" : "ERROR");

            try
            {
                Thread.sleep(CHECK_INTERVAL_MS);
            }
            catch (InterruptedException exception)
            {
                Thread.currentThread().interrupt();
                return;
            }
        }
        while (Arrays.stream(clients).anyMatch(Thread::isAlive));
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
