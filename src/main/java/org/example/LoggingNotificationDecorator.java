package org.example;

import java.util.Objects;

public class LoggingNotificationDecorator implements NotificationService
{
    private final NotificationService delegate;

    public LoggingNotificationDecorator(NotificationService delegate)
    {
        this.delegate = Objects.requireNonNull(delegate, "Delegate must not be null");
    }

    @Override
    public void notify(String message)
    {
        System.out.println("[LOG] " + message);
        delegate.notify(message);
    }
}
