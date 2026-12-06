
package com.hospital.notification;

import java.util.ArrayList;
import java.util.List;

import com.hospital.model.Appointment;

public class AppointmentPublisher {

    private final List<AppointmentObserver> observers = new ArrayList<>();

    public void subscribe(AppointmentObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null.");
        }

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(AppointmentObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String event, Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentEvent(event, appointment);
        }
    }
}
