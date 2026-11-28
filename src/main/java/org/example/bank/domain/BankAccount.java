package org.example.bank.domain;

/**
 * Базовый абстрактный класс банковского счёта.
 * Хранит номер, владельца и баланс.
 * Напрямую менять баланс снаружи нельзя — только через методы.
 */
public abstract class BankAccount implements Identifiable<AccountNumber>
{

    private final AccountNumber number;
    private final String owner;
    private double balance; // Защищён монитором этого счёта.

    protected BankAccount(AccountNumber number, String owner, double initialBalance)
    {
        if (number == null)
            throw new IllegalArgumentException("Номер счёта не может быть null!");
        if (owner == null || owner.trim().isEmpty())
            throw new IllegalArgumentException("Имя владельца не может быть пустым!");
        if (initialBalance < 0)
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным!");

        this.number = number;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public AccountNumber getNumber()
    {
        return number;
    }

    @Override
    public AccountNumber getId()
    {
        return number;
    }

    public String getOwner()
    {
        return owner;
    }

    public synchronized double getBalance()
    {
        return balance;
    }

    /**
     * Пополнение счёта.
     * Сумма должна быть строго положительной.
     */
    public synchronized void deposit(double amount)
    {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        increaseBalance(amount);
    }

    /**
     * Уменьшает баланс на указанную сумму в пределах доступных средств счёта.
     * При отказе баланс сохраняется.
     *
     * @throws IllegalArgumentException если сумма неположительная
     * @throws InsufficientFundsException если сумма превышает доступные средства
     */
    public abstract void withdraw(double amount);

    protected synchronized void setBalance(double newBalance)
    {
        this.balance = newBalance;
    }

    protected synchronized void increaseBalance(double amount)
    {
        this.balance = this.balance + amount;
    }

    protected synchronized void decreaseBalance(double amount)
    {
        this.balance = this.balance - amount;
    }

    @Override
    public String toString()
    {
        return getClass().getSimpleName() + "{" +
                "number='" + number.value() + '\'' +
                ", owner='" + owner + '\'' +
                ", balance=" + getBalance() +
                '}';
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        BankAccount that = (BankAccount) o;
        return number.equals(that.number);
    }

    @Override
    public int hashCode()
    {
        return number.hashCode();
    }
}