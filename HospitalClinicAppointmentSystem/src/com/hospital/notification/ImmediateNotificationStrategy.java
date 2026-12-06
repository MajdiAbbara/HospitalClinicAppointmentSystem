
package com.hospital.notification;

public class ImmediateNotificationStrategy
        implements NotificationStrategy {

    @Override
    public void send(String message) {
        System.out.println("Immediate notification: " + message);
    }
}
