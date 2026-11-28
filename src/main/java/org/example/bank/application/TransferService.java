package org.example.bank.application;

import org.example.bank.application.annotations.Audited;
import org.example.bank.domain.BankAccount;
import org.example.bank.domain.CommissionPolicy;
import org.example.bank.domain.Transaction;
import org.example.bank.domain.TransactionStatus;
import org.example.bank.domain.TransactionType;
import org.example.bank.domain.TransferLimitExceededException;
import org.example.bank.ports.NotificationService;

@Audited
public class TransferService
{

    private static final double MAX_TRANSFER_AMOUNT = 50_000;
    private static final Object SAME_NUMBER_LOCK = new Object();

    private final CommissionPolicy commissionPolicy;
    private final TransferEventPublisher transferEvents;
    private final BlockedAccountRegistry blockedAccounts;
    private final TransactionJournal journal;

    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService,
                           BlockedAccountRegistry blockedAccounts,
                           TransactionJournal journal)
    {
        this(commissionPolicy, blockedAccounts, journal, notificationEvents(notificationService));
    }

    public TransferService(CommissionPolicy commissionPolicy,
                           BlockedAccountRegistry blockedAccounts,
                           TransactionJournal journal,
                           TransferEventPublisher transferEvents)
    {
        if (commissionPolicy == null)
            throw new IllegalArgumentException("Commission policy must not be null");
        if (transferEvents == null)
            throw new IllegalArgumentException("Transfer event publisher must not be null");
        if (blockedAccounts == null)
            throw new IllegalArgumentException("Blocked account registry must not be null");
        if (journal == null)
            throw new IllegalArgumentException("Transaction journal must not be null");

        this.commissionPolicy = commissionPolicy;
        this.transferEvents = transferEvents;
        this.blockedAccounts = blockedAccounts;
        this.journal = journal;
    }

    private static TransferEventPublisher notificationEvents(NotificationService notificationService)
    {
        if (notificationService == null)
            throw new IllegalArgumentException("Notification service must not be null");

        TransferEventPublisher events = new TransferEventPublisher();
        events.subscribe(transaction -> notificationService.notify("Transfer " + transaction.amount() + " completed"));
        return events;
    }

    public BlockedAccountRegistry getBlockedAccounts()
    {
        return blockedAccounts;
    }

    public void transfer(BankAccount from, BankAccount to, double amount)
    {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        if (amount > MAX_TRANSFER_AMOUNT)
            throw new TransferLimitExceededException("Transfer limit exceeded");

        if (from.equals(to))
            throw new IllegalArgumentException("Cannot transfer to the same account");

        if (blockedAccounts.isBlocked(from.getNumber()))
            throw new IllegalStateException("Source account is blocked");

        double commission = commissionPolicy.calculate(amount);
        double total = amount + commission;

        moveBalance(from, to, amount, total);

        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                from.getNumber(),
                amount,
                TransactionStatus.SUCCESS,
                to.getNumber()
        );
        journal.add(transaction);
        transferEvents.publish(transaction);
    }

    private void moveBalance(BankAccount from, BankAccount to, double amount, double total)
    {
        int order = from.getNumber().value().compareTo(to.getNumber().value());
        if (order == 0)
        {
            // Разные объекты могут иметь одинаковый номер. Сериализуем только такие переводы.
            synchronized (SAME_NUMBER_LOCK)
            {
                moveBalanceWithLocks(from, to, from, to, amount, total);
            }
            return;
        }

        BankAccount first = order < 0 ? from : to;
        BankAccount second = order < 0 ? to : from;
        moveBalanceWithLocks(first, second, from, to, amount, total);
    }

    private void moveBalanceWithLocks(BankAccount first, BankAccount second,
                                      BankAccount from, BankAccount to, double amount, double total)
    {
        synchronized (first)
        {
            synchronized (second)
            {
                from.withdraw(total);
                to.deposit(amount);
            }
        }
    }
}
