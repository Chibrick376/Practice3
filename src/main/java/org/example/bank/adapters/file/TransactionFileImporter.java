package org.example.bank.adapters.file;

import org.example.bank.adapters.dto.TransactionDto;
import org.example.bank.domain.TransactionStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TransactionFileImporter
{
    public List<TransactionDto> load(Path path) throws IOException
    {
        List<TransactionDto> transactions = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path))
        {
            readHeader(reader);

            long lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null)
            {
                transactions.add(parse(line, ++lineNumber));
            }
        }

        return transactions;
    }

    public long countSuccessful(Path path) throws IOException
    {
        try (BufferedReader reader = Files.newBufferedReader(path))
        {
            readHeader(reader);

            long count = 0;
            long lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null)
            {
                TransactionDto transaction = parse(line, ++lineNumber);
                if (TransactionStatus.SUCCESS.name().equals(transaction.status()))
                    count++;
            }
            return count;
        }
    }

    private void readHeader(BufferedReader reader) throws IOException
    {
        if (!TransactionFileExporter.HEADER.equals(reader.readLine()))
            throw new IOException("Invalid transaction header at line 1");
    }

    private TransactionDto parse(String line, long lineNumber) throws IOException
    {
        String[] fields = line.split(";", -1);
        if (fields.length != 5)
            throw new IOException("Expected 5 transaction fields at line " + lineNumber);

        try
        {
            long id = Long.parseLong(fields[0]);
            double amount = Double.parseDouble(fields[3]);
            TransactionStatus status = TransactionStatus.valueOf(fields[4]);
            return new TransactionDto(id, fields[1], fields[2], amount, status.name());
        }
        catch (IllegalArgumentException exception)
        {
            throw new IOException("Invalid transaction at line " + lineNumber, exception);
        }
    }
}
