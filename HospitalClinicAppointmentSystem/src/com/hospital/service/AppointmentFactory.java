
package com.hospital.service;

import java.time.LocalDateTime;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;

public abstract class AppointmentFactory {

    public Appointment createAppointment(
            int appointmentId,
            Patient patient,
            Doctor doctor,
            LocalDateTime dateTime) {

        if (patient == null) {
            throw new IllegalArgumentException(
                "Patient cannot be null."
            );
        }

        if (doctor == null) {
            throw new IllegalArgumentException(
                "Doctor cannot be null."
            );
        }

        if (dateTime == null) {
            throw new IllegalArgumentException(
                "Appointment date and time cannot be null."
            );
        }

        return createAppointmentInstance(
            appointmentId,
            patient,
            doctor,
            dateTime
        );
    }

    protected abstract Appointment createAppointmentInstance(
            int appointmentId,
            Patient patient,
            Doctor doctor,
            LocalDateTime dateTime
    );
}
