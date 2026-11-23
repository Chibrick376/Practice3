package org.example.bank.concurrency;

import java.util.ArrayList;
import java.util.List;

public class ConcurrentBank
{
    private final int[] balances = {100_000, 100_000, 100_000, 100_000, 100_000};
    private long successfulTransfers;

    public synchronized boolean transfer(int from, int to, int amount)
    {
        if (from == to || amount <= 0)
            throw new IllegalArgumentException("A transfer requires different accounts and a positive amount");

        int source = balances[from];
        int destination = balances[to];
        if (source < amount)
            return false;

        balances[from] = source - amount;
        balances[to] = destination + amount;
        successfulTransfers++;
        return true;
    }

    public synchronized Snapshot snapshot()
    {
        List<Integer> accounts = new ArrayList<>(balances.length);
        int total = 0;
        for (int balance : balances)
        {
            accounts.add(balance);
            total += balance;
        }
        return new Snapshot(List.copyOf(accounts), total, successfulTransfers);
    }

    public record Snapshot(List<Integer> balances, int total, long successfulTransfers)
    {
    }
}
