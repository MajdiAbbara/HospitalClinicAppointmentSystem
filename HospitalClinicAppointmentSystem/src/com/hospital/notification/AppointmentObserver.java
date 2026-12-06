
package com.hospital.notification;

import com.hospital.model.Appointment;

public interface AppointmentObserver {

    void onAppointmentEvent(String event, Appointment appointment);
}

