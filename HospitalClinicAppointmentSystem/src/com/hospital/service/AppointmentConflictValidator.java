package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.repository.AppointmentRepository;

public class AppointmentConflictValidator {

    private final AppointmentRepository repository;

    public AppointmentConflictValidator(AppointmentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        this.repository = repository;
    }

    public void validate(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        boolean conflict = repository.hasScheduledAppointment(
            appointment.getDoctor().getDoctorId(),
            appointment.getAppointmentDateTime()
        );

        if (conflict) {
            throw new IllegalStateException(
                "Doctor already has an appointment at this time."
            );
        }
    }
}
