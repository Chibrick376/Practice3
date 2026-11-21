package org.example.bank.ports;

/**
 * Сервис уведомлений.
 */
@FunctionalInterface
public interface NotificationService
{
    void notify(String message);
}