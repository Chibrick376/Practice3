package org.example.bank.application;

import org.example.bank.domain.Transaction;

@FunctionalInterface
public interface TransferListener
{
    void onTransferCompleted(Transaction transaction);
}
