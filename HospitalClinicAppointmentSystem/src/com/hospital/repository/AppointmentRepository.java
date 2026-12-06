
package com.hospital.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.hospital.model.Appointment;

public interface AppointmentRepository {

    void save(Appointment appointment);

    List<Appointment> findAll();

    Optional<Appointment> findById(int appointmentId);

    boolean hasScheduledAppointment(
            int doctorId,
            LocalDateTime dateTime
    );
}
