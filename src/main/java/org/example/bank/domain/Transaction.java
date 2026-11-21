package org.example.bank.domain;

/**
 * Результат одной банковской операции.
 */
public record Transaction(
        TransactionType type,
        AccountNumber account,
        double amount,
        TransactionStatus status,
        AccountNumber destination)
{
    public Transaction(TransactionType type, AccountNumber account, double amount, TransactionStatus status)
    {
        this(type, account, amount, status, null);
    }
}
