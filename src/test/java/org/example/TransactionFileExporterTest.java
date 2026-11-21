package org.example;

import org.example.bank.adapters.file.TransactionFileExporter;
import org.example.bank.application.BlockedAccountRegistry;
import org.example.bank.application.TransactionJournal;
import org.example.bank.application.TransferService;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DebitAccount;
import org.example.bank.domain.NoCommission;
import org.example.bank.domain.Transaction;
import org.example.bank.domain.TransactionStatus;
import org.example.bank.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionFileExporterTest
{
    @TempDir
    Path tempDir;

    @Test
    void createsDirectoriesAndExportsJournalInOrder() throws IOException
    {
        Path file = tempDir.resolve("reports/transfers.txt");
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Ivan", 2_000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Petr", 0);
        TransactionJournal journal = new TransactionJournal();
        TransferService service = new TransferService(
                new NoCommission(), message -> {}, new BlockedAccountRegistry(), journal);
        service.transfer(from, to, 1_000);
        journal.add(new Transaction(TransactionType.TRANSFER, from.getNumber(), 50, TransactionStatus.REJECTED));

        new TransactionFileExporter().export(file, journal.findAll());

        assertEquals(List.of(
                "id;from;to;amount;status",
                "1;1111111111;2222222222;1000.0;SUCCESS",
                "2;1111111111;;50.0;REJECTED"), Files.readAllLines(file));
    }

    @Test
    void writesOnlyHeaderForEmptyList() throws IOException
    {
        Path file = tempDir.resolve("empty.txt");

        new TransactionFileExporter().export(file, List.of());

        assertEquals(List.of("id;from;to;amount;status"), Files.readAllLines(file));
    }
}
