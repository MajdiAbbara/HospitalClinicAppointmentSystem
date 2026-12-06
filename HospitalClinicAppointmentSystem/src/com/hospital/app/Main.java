
package com.hospital.app;

import java.time.LocalDateTime;

import com.hospital.facade.HospitalFacade;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.model.Appointment;

public class Main {

    public static void main(String[] args) {

        Patient patient = new Patient(
            1,
            "Ahmad",
            "Ali",
            "555123456",
            "ahmad@example.com"
        );

        Doctor doctor = new Doctor(
            1,
            "Sara",
            "Hassan",
            "Cardiology",
            "555987654",
            "sara@hospital.com"
        );

        HospitalFacade hospital = new HospitalFacade();

        LocalDateTime time =
            LocalDateTime.of(2026, 11, 2, 10, 30);

        Appointment first = hospital.bookAppointment(
            1,
            patient,
            doctor,
            time
        );

        System.out.println("First appointment booked successfully.");

        try {
            hospital.bookAppointment(
                2,
                patient,
                doctor,
                time
            );

        } catch (IllegalStateException e) {
            System.out.println(
                "Booking rejected: " + e.getMessage()
            );
        }

        hospital.cancelAppointment(1);

try {
    hospital.cancelAppointment(1);
} catch (IllegalStateException e) {
    System.out.println(
        "Repeated cancellation rejected: " + e.getMessage()
    );
}


        System.out.println(
            "Appointment status: " + first.getStatus()
        );

        System.out.println(
            "Total appointments: "
            + hospital.getAllAppointments().size()
        );
    }
}
