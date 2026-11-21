package org.example.bank.adapters.file;

import org.example.bank.adapters.dto.TransactionDto;
import org.example.bank.domain.Transaction;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TransactionFileExporter
{
    static final String HEADER = "id;from;to;amount;status";

    public void export(Path path, List<Transaction> transactions) throws IOException
    {
        Path parent = path.getParent();
        if (parent != null)
            Files.createDirectories(parent);

        try (BufferedWriter writer = Files.newBufferedWriter(path))
        {
            writer.write(HEADER);
            writer.newLine();

            long id = 1;
            for (Transaction transaction : transactions)
            {
                TransactionDto row = TransactionDto.fromDomain(id++, transaction);
                writer.write(String.join(";", Long.toString(row.id()), row.from(), row.to(),
                        Double.toString(row.amount()), row.status()));
                writer.newLine();
            }
        }
    }
}
