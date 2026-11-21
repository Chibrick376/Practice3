package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.bank.adapters.dto.AccountDto;
import org.example.bank.adapters.json.JsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonStorageTest
{
    @TempDir
    Path tempDir;

    private final JsonStorage storage = new JsonStorage();

    @Test
    void roundTripsAccountsOfDifferentTypes() throws IOException
    {
        Path path = tempDir.resolve("accounts.json");
        List<AccountDto> source = List.of(
                new AccountDto("0000000001", "Иван", 1_250.50, "DebitAccount"),
                new AccountDto("0000000002", "Анна", 9_000, "SavingsAccount"),
                new AccountDto("0000000003", "Мария", -2_100.25, "CreditAccount"));

        storage.saveAccounts(path, source);

        assertEquals(source, storage.loadAccounts(path));
    }

    @Test
    void roundTripsEmptyList() throws IOException
    {
        Path path = tempDir.resolve("empty.json");
        List<AccountDto> source = List.of();

        storage.saveAccounts(path, source);

        assertEquals(source, storage.loadAccounts(path));
    }

    @Test
    void rejectsMalformedJson() throws IOException
    {
        Path path = tempDir.resolve("malformed.json");
        Files.writeString(path, "[{\"number\":");

        assertThrows(JsonProcessingException.class, () -> storage.loadAccounts(path));
    }

    @Test
    void reportsMissingFile()
    {
        Path path = tempDir.resolve("missing.json");

        assertThrows(FileNotFoundException.class, () -> storage.loadAccounts(path));
    }
}
