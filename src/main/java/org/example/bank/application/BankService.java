package org.example.bank.application;

import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.ports.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Прикладной фасад для команд и запросов банка.
 */
public class BankService
{
    private final AccountService accountService;
    private final TransferApplicationService transfers;
    private final BankReportService reports;

    public BankService(Repository<AccountNumber, BankAccount> accounts,
                       TransferService transferService)
    {
        this.accountService = new AccountService(accounts);
        this.transfers = new TransferApplicationService(accounts, transferService);
        this.reports = new BankReportService(accounts);
    }

    public void openAccount(BankAccount account)
    {
        accountService.openAccount(account);
    }

    public BankAccount findAccount(AccountNumber number)
    {
        return accountService.findAccount(number);
    }

    public boolean closeAccount(AccountNumber number)
    {
        return accountService.closeAccount(number);
    }

    public void transfer(
            AccountNumber fromNumber,
            AccountNumber toNumber,
            double amount)
    {
        transfers.transfer(fromNumber, toNumber, amount);
    }

    public boolean hasBlockedAccounts()
    {
        return transfers.hasBlockedAccounts();
    }

    public List<BankAccount> findAccounts(Predicate<? super BankAccount> condition)
    {
        return reports.findAccounts(condition);
    }

    public List<BankAccount> sortedAccounts(Comparator<? super BankAccount> comparator)
    {
        return reports.sortedAccounts(comparator);
    }

    public List<BankAccount> findRichAccounts(double minBalance)
    {
        return reports.findRichAccounts(minBalance);
    }

    public List<BankAccount> findDebitAccounts()
    {
        return reports.findDebitAccounts();
    }

    public List<BankAccount> findAccountsByOwner(String owner)
    {
        return reports.findAccountsByOwner(owner);
    }

    public List<AccountSummary> getAccountSummaries()
    {
        return reports.getAccountSummaries();
    }

    public List<BankAccount> richestFirst()
    {
        return reports.richestFirst();
    }

    public List<BankAccount> sortedByNumber()
    {
        return reports.sortedByNumber();
    }

    public List<BankAccount> sortedByTypeThenBalance()
    {
        return reports.sortedByTypeThenBalance();
    }

    public List<BankAccount> sortedByOwnerThenNumber()
    {
        return reports.sortedByOwnerThenNumber();
    }

    public boolean allAccountsPositive()
    {
        return reports.allAccountsPositive();
    }

    public boolean noCreditAccounts()
    {
        return reports.noCreditAccounts();
    }

    public Optional<BankAccount> findFirstRichAccount(double minBalance)
    {
        return reports.findFirstRichAccount(minBalance);
    }
}
