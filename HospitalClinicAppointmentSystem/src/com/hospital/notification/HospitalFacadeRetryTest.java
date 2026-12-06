
package com.hospital.notification;

import java.time.LocalDateTime;

import com.hospital.facade.HospitalFacade;
import com.hospital.model.Patient;
import com.hospital.model.Doctor;
import com.sun.net.httpserver.HttpServer;

public class HospitalFacadeRetryTest {

    public static void main(String[] args) throws Exception {

        HttpServer server = NotificationTestServer.start();

        try {
            NotificationGateway gateway =
                new HttpNotificationGateway(
                    "http://localhost:8080/notifications"
                );

            HospitalFacade facade = new HospitalFacade(gateway);

            Patient patient = new Patient(
                1, "Ahmad", "Ali", "0500000000", "ahmad@test.com"
            );

            Doctor doctor = new Doctor(
                1, "Sara", "Hassan", "Cardiology",
                "0500000001", "sara@test.com"
            );

            facade.bookAppointment(
                1001,
                patient,
                doctor,
                LocalDateTime.of(2026, 12, 10, 10, 30)
            );

            System.out.println("Appointment booking completed.");
            System.out.println(
                "Total appointments: " + facade.getAllAppointments().size()
            );
            facade.cancelAppointment(1001);

            System.out.println("Appointment cancellation completed.");

            System.out.println(
                "Appointment status: "
                + facade.getAllAppointments().get(0).getStatus()
            );

        } finally {
            server.stop(0);
        }
    }
}
