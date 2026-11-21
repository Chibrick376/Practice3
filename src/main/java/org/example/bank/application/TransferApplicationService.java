package org.example.bank.application;

import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.ports.RepositoryReader;

public class TransferApplicationService
{
    private final RepositoryReader<AccountNumber, BankAccount> accounts;
    private final TransferService transferService;

    public TransferApplicationService(RepositoryReader<AccountNumber, BankAccount> accounts,
                                      TransferService transferService)
    {
        if (accounts == null)
            throw new IllegalArgumentException("Repository must not be null");
        if (transferService == null)
            throw new IllegalArgumentException("TransferService must not be null");

        this.transferService = transferService;
        this.accounts = accounts;
    }

    public void transfer(
            AccountNumber fromNumber,
            AccountNumber toNumber,
            double amount)
    {
        BankAccount from = accounts.findById(fromNumber);
        if (from == null)
            throw new IllegalArgumentException("Source account not found");

        BankAccount to = accounts.findById(toNumber);
        if (to == null)
            throw new IllegalArgumentException("Destination account not found");

        transferService.transfer(from, to, amount);
    }

    public boolean hasBlockedAccounts()
    {
        BlockedAccountRegistry blocked = transferService.getBlockedAccounts();
        return accounts.findAll().stream()
                .anyMatch(a -> blocked.isBlocked(a.getId()));
    }
}
