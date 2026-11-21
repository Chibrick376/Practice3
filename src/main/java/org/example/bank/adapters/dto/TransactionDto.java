package org.example.bank.adapters.dto;

import org.example.bank.domain.Transaction;
import org.example.bank.domain.TransactionType;

public record TransactionDto(
        long id,
        String from,
        String to,
        double amount,
        String status)
{
    public static TransactionDto fromDomain(long id, Transaction transaction)
    {
        String account = transaction.account().value();
        String destination = transaction.destination() == null ? "" : transaction.destination().value();
        boolean deposit = transaction.type() == TransactionType.DEPOSIT;
        String from = deposit ? "" : account;
        String to = deposit ? account : destination;
        return new TransactionDto(id, from, to, transaction.amount(), transaction.status().name());
    }
}
