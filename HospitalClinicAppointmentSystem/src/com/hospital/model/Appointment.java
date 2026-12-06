
package com.hospital.model;

import java.time.LocalDateTime;

public class Appointment {

    private int appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime appointmentDateTime;
    private String status;

    public Appointment(int appointmentId, Patient patient,
                       Doctor doctor,
                       LocalDateTime appointmentDateTime) {

        if (patient == null || doctor == null) {
            throw new IllegalArgumentException(
                "Patient and doctor are required."
            );
        }

        if (appointmentDateTime == null) {
            throw new IllegalArgumentException(
                "Appointment date and time are required."
            );
        }

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDateTime = appointmentDateTime;
        this.status = "SCHEDULED";
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void cancel() {
        if (!"SCHEDULED".equals(status)) {
            throw new IllegalStateException(
                "Only scheduled appointments can be cancelled."
            );
        }

        status = "CANCELLED";
    }

    public void complete() {
        if (!"SCHEDULED".equals(status)) {
            throw new IllegalStateException(
                "Only scheduled appointments can be completed."
            );
        }

        status = "COMPLETED";
    }
}
