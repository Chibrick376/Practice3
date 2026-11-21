package org.example.bank.application;

import org.example.bank.domain.AccountNumber;

/**
 * Заявка на перевод между счетами.
 */
public record TransferRequest(
        AccountNumber from,
        AccountNumber to,
        double amount)
{
}