
package com.hospital.notification;

public class RetryingNotificationGateway implements NotificationGateway {

    private final NotificationGateway gateway;
    private final int maxAttempts;

    public RetryingNotificationGateway(NotificationGateway gateway, int maxAttempts) {
        if (gateway == null) {
            throw new IllegalArgumentException("Gateway cannot be null.");
        }

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Max attempts must be at least 1.");
        }

        this.gateway = gateway;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public void send(String message) {
        RuntimeException lastException = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                gateway.send(message);
                System.out.println("Notification sent successfully.");
                return;
            } catch (RuntimeException e) {
                lastException = e;
                System.out.println("Attempt " + attempt + " failed.");
            }
        }

        throw new IllegalStateException(
            "Notification failed after " + maxAttempts + " attempts.",
            lastException
        );
    }
}
