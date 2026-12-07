
package com.hospital.service;

import java.util.List;

import com.hospital.model.Appointment;
import com.hospital.notification.AppointmentPublisher;
import com.hospital.repository.AppointmentRepository;

public class AppointmentService {

    private final AppointmentRepository repository;
    private final AppointmentPublisher publisher;
    private final AppointmentConflictValidator conflictValidator;

    public AppointmentService(
            AppointmentRepository repository,
            AppointmentPublisher publisher) {

        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        if (publisher == null) {
            throw new IllegalArgumentException("Publisher cannot be null.");
        }

        this.repository = repository;
        this.publisher = publisher;
        this.conflictValidator =
            new AppointmentConflictValidator(repository);
    }

    public void bookAppointment(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        if (!"SCHEDULED".equals(appointment.getStatus())) {
            throw new IllegalArgumentException(
                "Only scheduled appointments can be booked."
            );
        }

        conflictValidator.validate(appointment);

        repository.save(appointment);

        publisher.notifyObservers("BOOKED", appointment);
    }

    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    public void cancelAppointment(int appointmentId) {

        Appointment appointment = repository
            .findById(appointmentId)
            .orElseThrow(() ->
                new IllegalArgumentException("Appointment not found.")
            );

        appointment.cancel();

        publisher.notifyObservers("CANCELLED", appointment);
    }

    public void completeAppointment(int appointmentId) {

        Appointment appointment = repository
            .findById(appointmentId)
            .orElseThrow(() ->
                new IllegalArgumentException("Appointment not found.")
            );

        appointment.complete();

        publisher.notifyObservers("COMPLETED", appointment);
    }
}
