package org.example.bank.application;

import org.example.bank.domain.Transaction;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class TransferEventPublisher
{
    private final CopyOnWriteArrayList<TransferListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(TransferListener listener)
    {
        listeners.add(Objects.requireNonNull(listener, "Listener must not be null"));
    }

    public void publish(Transaction transaction)
    {
        for (TransferListener listener : listeners)
        {
            listener.onTransferCompleted(transaction);
        }
    }
}
