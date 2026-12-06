
package com.hospital.service;

import java.time.LocalDateTime;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;

public class StandardAppointmentFactory extends AppointmentFactory {

    @Override
    protected Appointment createAppointmentInstance(
            int appointmentId,
            Patient patient,
            Doctor doctor,
            LocalDateTime dateTime) {

        return new Appointment(
            appointmentId,
            patient,
            doctor,
            dateTime
        );
    }
}
