package org.example.bank.adapters;

import org.example.bank.ports.NotificationService;

/**
 * Простейшая реализация NotificationService —
 * выводит сообщение в консоль.
 */
public class ConsoleNotificationService implements NotificationService
{

    @Override
    public void notify(String message)
    {
        System.out.println(message);
    }
}
