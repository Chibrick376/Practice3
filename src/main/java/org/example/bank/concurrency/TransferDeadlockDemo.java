package org.example.bank.concurrency;

import org.example.bank.application.BlockedAccountRegistry;
import org.example.bank.application.TransactionJournal;
import org.example.bank.application.TransferService;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DebitAccount;
import org.example.bank.domain.NoCommission;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

public class TransferDeadlockDemo
{
    private static final int ATTEMPTS_PER_THREAD = 100_000;
    private static final long JOIN_TIMEOUT_MS = 1_000;

    public static void main(String[] args) throws InterruptedException
    {
        BankAccount a = new DebitAccount(new AccountNumber("0000000001"), "A", ATTEMPTS_PER_THREAD);
        BankAccount b = new DebitAccount(new AccountNumber("0000000002"), "B", ATTEMPTS_PER_THREAD);
        Thread first = transferThread("Thread 1", a, b);
        Thread second = transferThread("Thread 2", b, a);

        first.start();
        second.start();
        try
        {
            first.join(JOIN_TIMEOUT_MS);
            second.join(JOIN_TIMEOUT_MS);

            if (!first.isAlive() && !second.isAlive())
            {
                System.out.println("Both transfer threads completed.");
                return;
            }

            ThreadMXBean threads = ManagementFactory.getThreadMXBean();
            ThreadInfo firstInfo = threads.getThreadInfo(first.getId());
            ThreadInfo secondInfo = threads.getThreadInfo(second.getId());

            if (waitsFor(firstInfo, second, b) && waitsFor(secondInfo, first, a))
            {
                System.out.println("Deadlock detected:");
                System.out.println("Thread 1 locked A");
                System.out.println("Thread 2 locked B");
                System.out.println("Thread 1 waits for B");
                System.out.println("Thread 2 waits for A");
            }
            else
            {
                System.out.println("Timed out without confirming a circular wait.");
            }
        }
        finally
        {
            first.interrupt();
            second.interrupt();
        }
    }

    private static Thread transferThread(String name, BankAccount from, BankAccount to)
    {
        TransferService transfers = new TransferService(
                new NoCommission(), message -> {}, new BlockedAccountRegistry(), new TransactionJournal());
        Thread thread = new Thread(() ->
        {
            for (int i = 0; i < ATTEMPTS_PER_THREAD && !Thread.currentThread().isInterrupted(); i++)
            {
                transfers.transfer(from, to, 1);
            }
        }, name);
        // Захват монитора не прерывается, поэтому демонстрация использует daemon-потоки.
        thread.setDaemon(true);
        return thread;
    }

    private static boolean waitsFor(ThreadInfo waiting, Thread owner, BankAccount account)
    {
        return waiting != null
                && waiting.getThreadState() == Thread.State.BLOCKED
                && waiting.getLockOwnerId() == owner.getId()
                && waiting.getLockInfo() != null
                && waiting.getLockInfo().getIdentityHashCode() == System.identityHashCode(account);
    }
}
