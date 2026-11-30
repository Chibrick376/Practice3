package org.example.bank.concurrency;

import org.example.bank.application.TransferService;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.InsufficientFundsException;

import java.util.List;
import java.util.Random;

final class BankClient implements Runnable
{
    private final List<BankAccount> accounts;
    private final TransferService transfers;
    private final TransferStatistics statistics;
    private final int attempts;
    private int failedTransfers;

    BankClient(List<BankAccount> accounts, TransferService transfers,
               TransferStatistics statistics, int attempts)
    {
        this.accounts = accounts;
        this.transfers = transfers;
        this.statistics = statistics;
        this.attempts = attempts;
    }

    @Override
    public void run()
    {
        Random random = new Random();
        int accountCount = accounts.size();

        for (int i = 0; i < attempts; i++)
        {
            int from = random.nextInt(accountCount);
            int to = (from + 1 + random.nextInt(accountCount - 1)) % accountCount;
            int amount = 1 + random.nextInt(1_000);

            try
            {
                transfers.transfer(accounts.get(from), accounts.get(to), amount);
                statistics.recordSuccess();
            }
            catch (InsufficientFundsException exception)
            {
                failedTransfers++;
                statistics.recordFailure();
            }
        }
    }

    int failedTransfers()
    {
        return failedTransfers;
    }
}
