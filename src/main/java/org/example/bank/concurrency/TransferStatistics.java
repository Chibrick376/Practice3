package org.example.bank.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

final class TransferStatistics
{
    private final AtomicInteger successfulTransfers = new AtomicInteger();
    private final AtomicInteger failedTransfers = new AtomicInteger();

    void recordSuccess()
    {
        successfulTransfers.incrementAndGet();
    }

    void recordFailure()
    {
        failedTransfers.incrementAndGet();
    }

    int successfulTransfers()
    {
        return successfulTransfers.get();
    }

    int failedTransfers()
    {
        return failedTransfers.get();
    }
}
