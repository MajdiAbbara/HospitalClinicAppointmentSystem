
package com.hospital.facade;

import java.time.LocalDateTime;
import java.util.List;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import com.hospital.notification.AppointmentPublisher;
import com.hospital.notification.NotificationSubscriber;
import com.hospital.notification.NotificationStrategy;
import com.hospital.notification.NotificationGateway;
import com.hospital.notification.ImmediateNotificationStrategy;

import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.InMemoryAppointmentRepository;

import com.hospital.service.AppointmentFactory;
import com.hospital.service.StandardAppointmentFactory;
import com.hospital.service.AppointmentService;

public class HospitalFacade {

    private final AppointmentFactory factory;
    private final AppointmentService appointmentService;

    public HospitalFacade() {
        this(null);
    }

    public HospitalFacade(NotificationGateway notificationGateway) {

        AppointmentRepository repository =
            new InMemoryAppointmentRepository();

        AppointmentPublisher publisher =
            new AppointmentPublisher();

        NotificationStrategy strategy =
            new ImmediateNotificationStrategy();

        NotificationSubscriber subscriber;

        if (notificationGateway == null) {
            subscriber = new NotificationSubscriber(strategy);
        } else {
            subscriber = new NotificationSubscriber(
                strategy,
                notificationGateway
            );
        }

        publisher.subscribe(subscriber);

        this.factory = new StandardAppointmentFactory();

        this.appointmentService = new AppointmentService(
            repository,
            publisher
        );
    }

    public Appointment bookAppointment(
            int appointmentId,
            Patient patient,
            Doctor doctor,
            LocalDateTime dateTime) {

        Appointment appointment = factory.createAppointment(
            appointmentId,
            patient,
            doctor,
            dateTime
        );

        appointmentService.bookAppointment(appointment);

        return appointment;
    }

    public void cancelAppointment(int appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
    }

    public void completeAppointment(int appointmentId) {
        appointmentService.completeAppointment(appointmentId);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }
}
