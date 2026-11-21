package org.example.bank.application;

import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.CreditAccount;
import org.example.bank.domain.DebitAccount;
import org.example.bank.ports.RepositoryReader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class BankReportService
{
    private final RepositoryReader<AccountNumber, BankAccount> accounts;

    public BankReportService(RepositoryReader<AccountNumber, BankAccount> accounts)
    {
        if (accounts == null)
            throw new IllegalArgumentException("Repository must not be null");

        this.accounts = accounts;
    }

    public List<BankAccount> findAccounts(Predicate<? super BankAccount> condition)
    {
        return accounts.findAll().stream()
                .filter(account -> condition.test(account))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Возвращает счета в заданном порядке.
     * Исходное хранилище не меняется: сортировка выполняется
     * на копии списка.
     */
    public List<BankAccount> sortedAccounts(Comparator<? super BankAccount> comparator)
    {
        if (comparator == null)
            throw new IllegalArgumentException("Comparator must not be null");

        List<BankAccount> result = new ArrayList<>(accounts.findAll());
        result.sort(comparator);
        return result;
    }

    public List<BankAccount> findRichAccounts(double minBalance)
    {
        return accounts.findAll().stream()
                .filter(a -> a.getBalance() >= minBalance)
                .toList();
    }

    public List<BankAccount> findDebitAccounts()
    {
        return accounts.findAll().stream()
                .filter(DebitAccount.class::isInstance)
                .toList();
    }

    public List<BankAccount> findAccountsByOwner(String owner)
    {
        return accounts.findAll().stream()
                .filter(a -> a.getOwner().equals(owner))
                .toList();
    }

    public List<AccountSummary> getAccountSummaries()
    {
        return accounts.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    private AccountSummary toSummary(BankAccount account)
    {
        return new AccountSummary(
                account.getId(),
                account.getClass().getSimpleName(),
                account.getBalance());
    }

    public List<BankAccount> richestFirst()
    {
        return accounts.findAll().stream()
                .sorted(Comparator
                        .comparingDouble(BankAccount::getBalance)
                        .reversed())
                .toList();
    }

    public List<BankAccount> sortedByNumber()
    {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing(a -> a.getId().value()))
                .toList();
    }

    public List<BankAccount> sortedByTypeThenBalance()
    {
        return accounts.findAll().stream()
                .sorted(Comparator
                        .comparing((BankAccount a) -> a.getClass().getSimpleName())
                        .thenComparingDouble(BankAccount::getBalance))
                .toList();
    }

    public List<BankAccount> sortedByOwnerThenNumber()
    {
        return accounts.findAll().stream()
                .sorted(Comparator
                        .comparing(BankAccount::getOwner)
                        .thenComparing(a -> a.getId().value()))
                .toList();
    }

    public boolean allAccountsPositive()
    {
        return accounts.findAll().stream()
                .allMatch(a -> a.getBalance() > 0);
    }

    public boolean noCreditAccounts()
    {
        return accounts.findAll().stream()
                .noneMatch(CreditAccount.class::isInstance);
    }

    public Optional<BankAccount> findFirstRichAccount(double minBalance)
    {
        return accounts.findAll().stream()
                .filter(a -> a.getBalance() >= minBalance)
                .findFirst();
    }
}
