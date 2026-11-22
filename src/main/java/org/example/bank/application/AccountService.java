package org.example.bank.application;

import org.example.bank.application.annotations.RequiresRole;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.ports.Repository;

public class AccountService
{
    private final Repository<AccountNumber, BankAccount> accounts;

    public AccountService(Repository<AccountNumber, BankAccount> accounts)
    {
        if (accounts == null)
            throw new IllegalArgumentException("Repository must not be null");

        this.accounts = accounts;
    }

    public void openAccount(BankAccount account)
    {
        if (account == null)
            throw new IllegalArgumentException("Account must not be null");

        accounts.save(account);
    }

    public BankAccount findAccount(AccountNumber number)
    {
        return accounts.findById(number);
    }

    @RequiresRole("ADMIN")
    public boolean closeAccount(AccountNumber number)
    {
        return accounts.deleteById(number);
    }
}
