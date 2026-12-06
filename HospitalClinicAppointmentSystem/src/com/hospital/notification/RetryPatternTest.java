
package com.hospital.notification;

import java.util.concurrent.atomic.AtomicInteger;

public class RetryPatternTest {

    public static void main(String[] args) {

        AtomicInteger attempts = new AtomicInteger(0);

        NotificationGateway unstableGateway = message -> {

            int currentAttempt = attempts.incrementAndGet();

            if (currentAttempt < 3) {
                throw new RuntimeException("Temporary notification failure.");
            }

            System.out.println("Notification delivered: " + message);
        };

        NotificationGateway retryGateway =
            new RetryingNotificationGateway(unstableGateway, 3);

        try {
            retryGateway.send("Appointment booked successfully.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Total attempts: " + attempts.get());
    }
}

