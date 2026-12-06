
package com.hospital.notification;

import java.util.ArrayList;
import java.util.List;

public class BatchNotificationStrategy implements NotificationStrategy {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String message) {
        messages.add(message);
    }

    public void flush() {
        if (messages.isEmpty()) {
            System.out.println("No pending notifications.");
            return;
        }

        System.out.println("Sending batched notifications:");

        for (String message : messages) {
            System.out.println("- " + message);
        }

        messages.clear();
    }
}
