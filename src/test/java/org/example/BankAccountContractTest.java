package org.example;

import org.example.bank.domain.AccountFactory;
import org.example.bank.domain.AccountNumber;
import org.example.bank.domain.AccountType;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.DefaultAccountFactory;
import org.example.bank.domain.InsufficientFundsException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountContractTest
{
    private final AccountFactory factory = new DefaultAccountFactory();

    @ParameterizedTest
    @EnumSource(AccountType.class)
    void withdrawHonorsBankAccountContract(AccountType type)
    {
        BankAccount account = factory.create(type, new AccountNumber("0000000001"), "Ivan", 2_000);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-100));
        assertEquals(2_000, account.getBalance(), 0.01);

        account.withdraw(500);
        assertEquals(1_500, account.getBalance(), 0.01);

        assertThrows(InsufficientFundsException.class, () -> account.withdraw(100_000));
        assertEquals(1_500, account.getBalance(), 0.01);
    }
}
