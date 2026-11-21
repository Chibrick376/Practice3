package org.example;

import org.example.bank.application.BlockedAccountRegistry;
import org.example.bank.application.TransactionJournal;
import org.example.bank.application.TransferEventPublisher;
import org.example.bank.application.TransferService;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DebitAccount;
import org.example.bank.domain.InsufficientFundsException;
import org.example.bank.domain.NoCommission;
import org.example.bank.domain.Transaction;
import org.example.bank.domain.TransactionStatus;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransferObserverTest
{
    @Test
    void publishesRecordedTransactionToEveryListenerOnlyOnSuccess()
    {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 200);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Petr", 0);
        TransactionJournal journal = new TransactionJournal();
        TransferEventPublisher events = new TransferEventPublisher();
        List<Transaction> received = new ArrayList<>();

        events.subscribe(transaction ->
        {
            assertEquals(100, from.getBalance(), 0.01);
            assertEquals(100, to.getBalance(), 0.01);
            assertSame(journal.findAll().get(0), transaction);
            received.add(transaction);
        });
        events.subscribe(received::add);

        TransferService service = new TransferService(
                new NoCommission(), new BlockedAccountRegistry(), journal, events);

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 300));
        assertTrue(received.isEmpty());
        assertEquals(0, journal.size());

        service.transfer(from, to, 100);

        assertEquals(2, received.size());
        assertSame(received.get(0), received.get(1));
        assertEquals(TransactionStatus.SUCCESS, received.get(0).status());
    }
}
