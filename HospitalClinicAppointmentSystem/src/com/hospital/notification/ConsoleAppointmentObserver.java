
package com.hospital.notification;

import com.hospital.model.Appointment;

public class ConsoleAppointmentObserver implements AppointmentObserver {

    @Override
    public void onAppointmentEvent(String event, Appointment appointment) {
        System.out.println(
            "Notification: Appointment "
            + appointment.getAppointmentId()
            + " was "
            + event
            + "."
        );
    }
}
