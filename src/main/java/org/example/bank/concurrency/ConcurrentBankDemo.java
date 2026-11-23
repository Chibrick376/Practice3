package org.example.bank.concurrency;

import java.util.Random;
import java.util.function.Consumer;

public class ConcurrentBankDemo
{
    private static final int INITIAL_TOTAL = 500_000;
    private static final int CLIENT_COUNT = 4;
    private static final int ATTEMPTS_PER_CLIENT = 10_000;

    public static void main(String[] args) throws InterruptedException
    {
        ConcurrentBank bank = new ConcurrentBank();
        int accountCount = bank.snapshot().balances().size();
        Audit audit = new Audit();
        Statistics statistics = new Statistics();
        Thread auditor = new Thread(() -> monitor(bank, audit::observe), "bank-audit");
        Thread reporter = new Thread(() -> monitor(bank, statistics::observe), "bank-statistics");
        Thread[] clients = new Thread[CLIENT_COUNT];

        for (int i = 0; i < clients.length; i++)
        {
            int seed = i;
            clients[i] = new Thread(() -> runClient(bank, accountCount, seed), "client-" + (i + 1));
        }

        try
        {
            auditor.start();
            reporter.start();
            for (Thread client : clients)
                client.start();
            for (Thread client : clients)
                client.join();
        }
        finally
        {
            for (Thread client : clients)
                client.interrupt();
            auditor.interrupt();
            reporter.interrupt();

            boolean interrupted = joinAll(clients, auditor, reporter);
            if (interrupted)
                throw new InterruptedException("Interrupted while stopping bank threads");
        }

        ConcurrentBank.Snapshot result = bank.snapshot();
        if (audit.inconsistent || result.total() != INITIAL_TOTAL)
            throw new IllegalStateException("Bank invariant violated");

        System.out.println("Balances A–E: " + result.balances());
        System.out.println("Total: " + result.total());
        System.out.println("Successful transfers: " + result.successfulTransfers());
        System.out.println("Audit snapshots: " + audit.samples);
        System.out.println("Statistics snapshots: " + statistics.samples);
        System.out.println("Transfers observed by statistics: " + statistics.observedTransfers);
    }

    private static void runClient(ConcurrentBank bank, int accountCount, int seed)
    {
        Random random = new Random(seed);
        for (int i = 0; i < ATTEMPTS_PER_CLIENT && !Thread.currentThread().isInterrupted(); i++)
        {
            int from = random.nextInt(accountCount);
            int to = (from + 1 + random.nextInt(accountCount - 1)) % accountCount;
            bank.transfer(from, to, 1 + random.nextInt(1_000));
        }
    }

    private static boolean joinAll(Thread[] clients, Thread auditor, Thread reporter)
    {
        boolean interrupted = false;
        for (Thread client : clients)
            interrupted |= join(client);
        interrupted |= join(auditor);
        interrupted |= join(reporter);
        return interrupted;
    }

    private static boolean join(Thread thread)
    {
        boolean interrupted = false;
        while (true)
        {
            try
            {
                thread.join();
                return interrupted;
            }
            catch (InterruptedException exception)
            {
                interrupted = true;
            }
        }
    }

    private static void monitor(ConcurrentBank bank, Consumer<ConcurrentBank.Snapshot> observe)
    {
        do
        {
            observe.accept(bank.snapshot());
            try
            {
                Thread.sleep(1);
            }
            catch (InterruptedException exception)
            {
                Thread.currentThread().interrupt();
            }
        }
        while (!Thread.currentThread().isInterrupted());
    }

    private static class Audit
    {
        private boolean inconsistent;
        private int samples;

        void observe(ConcurrentBank.Snapshot snapshot)
        {
            inconsistent |= snapshot.total() != INITIAL_TOTAL
                    || snapshot.balances().stream().anyMatch(balance -> balance < 0);
            samples++;
        }
    }

    private static class Statistics
    {
        private long observedTransfers;
        private int samples;

        void observe(ConcurrentBank.Snapshot snapshot)
        {
            observedTransfers = snapshot.successfulTransfers();
            samples++;
        }
    }
}
