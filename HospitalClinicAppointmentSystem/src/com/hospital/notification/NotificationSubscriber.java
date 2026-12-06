
package com.hospital.notification;

import com.hospital.model.Appointment;

public class NotificationSubscriber implements AppointmentObserver {

    private NotificationStrategy strategy;
    private NotificationGateway gateway;

    // Constructor for the existing notification strategy
    public NotificationSubscriber(NotificationStrategy strategy) {
        this(strategy, strategy == null ? null : strategy::send);
    }

    // Constructor with a custom notification gateway
    public NotificationSubscriber(
            NotificationStrategy strategy,
            NotificationGateway gateway) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Notification strategy cannot be null."
            );
        }

        if (gateway == null) {
            throw new IllegalArgumentException(
                "Notification gateway cannot be null."
            );
        }

        this.strategy = strategy;
        this.gateway = new RetryingNotificationGateway(gateway, 3);
    }

    // Change notification strategy
    public void setStrategy(NotificationStrategy strategy) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Notification strategy cannot be null."
            );
        }

        this.strategy = strategy;

        this.gateway = new RetryingNotificationGateway(
            strategy::send,
            3
        );
    }

    // Handle appointment events
    @Override
    public void onAppointmentEvent(String event, Appointment appointment) {

        String message = "Appointment "
            + appointment.getAppointmentId()
            + " was "
            + event + ".";

        gateway.send(message);
    }
}
