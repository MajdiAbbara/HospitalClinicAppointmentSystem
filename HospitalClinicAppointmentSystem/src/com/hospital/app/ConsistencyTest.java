package com.hospital.app;

import java.time.LocalDateTime;

import com.hospital.facade.HospitalFacade;
import com.hospital.model.Patient;
import com.hospital.model.Doctor;

public class ConsistencyTest {

    public static void main(String[] args) {

        HospitalFacade facade = new HospitalFacade();

        Patient patient1 = new Patient(
            1, "Ahmad", "Ali", "0500000000", "ahmad@test.com"
        );

        Patient patient2 = new Patient(
            2, "Omar", "Khaled", "0500000001", "omar@test.com"
        );

        Doctor doctor = new Doctor(
            1, "Sara", "Hassan", "Cardiology",
            "0500000002", "sara@test.com"
        );

        LocalDateTime time =
            LocalDateTime.of(2026, 12, 10, 10, 30);

        facade.bookAppointment(1, patient1, doctor, time);

        try {
            facade.bookAppointment(2, patient2, doctor, time);
        } catch (IllegalStateException e) {
            System.out.println("Conflict prevented: " + e.getMessage());
        }

        facade.cancelAppointment(1);

        System.out.println(
            "Final status: " + facade.getAllAppointments().get(0).getStatus()
        );

        System.out.println(
            "Total appointments: " + facade.getAllAppointments().size()
        );
    }
}
