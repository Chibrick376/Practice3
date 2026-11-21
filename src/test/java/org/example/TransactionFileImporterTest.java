package org.example;

import org.example.bank.adapters.dto.TransactionDto;
import org.example.bank.adapters.file.TransactionFileExporter;
import org.example.bank.adapters.file.TransactionFileImporter;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.Transaction;
import org.example.bank.domain.TransactionStatus;
import org.example.bank.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionFileImporterTest
{
    @TempDir
    Path tempDir;

    private final TransactionFileImporter importer = new TransactionFileImporter();

    @Test
    void loadsExportedTransactionsInOrderAndPreservesEmptyAccountFields() throws IOException
    {
        Path file = tempDir.resolve("transactions.txt");
        AccountNumber from = new AccountNumber("1111111111");
        AccountNumber to = new AccountNumber("2222222222");
        List<Transaction> transactions = List.of(
                new Transaction(TransactionType.TRANSFER, from, 1_000, TransactionStatus.SUCCESS, to),
                new Transaction(TransactionType.DEPOSIT, to, 50.5, TransactionStatus.SUCCESS),
                new Transaction(TransactionType.TRANSFER, from, 25, TransactionStatus.REJECTED));

        new TransactionFileExporter().export(file, transactions);

        assertEquals(List.of(
                new TransactionDto(1, "1111111111", "2222222222", 1_000, "SUCCESS"),
                new TransactionDto(2, "", "2222222222", 50.5, "SUCCESS"),
                new TransactionDto(3, "1111111111", "", 25, "REJECTED")), importer.load(file));
    }

    @Test
    void loadsEmptyListFromHeaderOnlyFile() throws IOException
    {
        Path file = tempDir.resolve("empty.txt");
        new TransactionFileExporter().export(file, List.of());

        assertEquals(List.of(), importer.load(file));
    }

    @Test
    void countsOnlySuccessfulStatusesInLargeFile() throws IOException
    {
        Path file = tempDir.resolve("large.txt");
        try (var writer = Files.newBufferedWriter(file))
        {
            writer.write("id;from;to;amount;status\n");
            for (int id = 1; id <= 10_000; id++)
            {
                String status = id % 4 == 0 ? "SUCCESS" : "REJECTED";
                writer.write(id + ";1111111111;2222222222;10.0;" + status + "\n");
            }
        }

        assertEquals(2_500L, importer.countSuccessful(file));
    }

    @Test
    void countsZeroForHeaderOnlyFile() throws IOException
    {
        Path file = tempDir.resolve("empty-count.txt");
        new TransactionFileExporter().export(file, List.of());

        assertEquals(0L, importer.countSuccessful(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "2;1111111111;2222222222;50.0",
            "oops;1111111111;2222222222;50.0;SUCCESS",
            "2;1111111111;2222222222;oops;SUCCESS",
            "2;1111111111;2222222222;50.0;UNKNOWN"
    })
    void reportsLineNumberForMalformedRow(String row) throws IOException
    {
        Path file = tempDir.resolve("invalid.txt");
        Files.write(file, List.of("id;from;to;amount;status", "1;1111111111;;5.0;SUCCESS", row));

        IOException exception = assertThrows(IOException.class, () -> importer.load(file));

        assertTrue(exception.getMessage().contains("line 3"));

        IOException countException = assertThrows(IOException.class, () -> importer.countSuccessful(file));
        assertEquals(exception.getMessage(), countException.getMessage());
    }

    @Test
    void rejectsFileWithoutExpectedHeader() throws IOException
    {
        Path file = tempDir.resolve("wrong-header.txt");
        Files.writeString(file, "id;amount;status");

        IOException exception = assertThrows(IOException.class, () -> importer.load(file));

        assertTrue(exception.getMessage().contains("line 1"));
    }
}
