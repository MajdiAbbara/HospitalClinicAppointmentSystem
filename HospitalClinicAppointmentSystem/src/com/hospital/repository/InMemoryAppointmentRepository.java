
package com.hospital.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hospital.model.Appointment;

public class InMemoryAppointmentRepository
        implements AppointmentRepository {

    private final List<Appointment> appointments = new ArrayList<>();

    @Override
    public void save(Appointment appointment) {
        appointments.add(appointment);
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(appointments);
    }

    @Override
    public Optional<Appointment> findById(int appointmentId) {
        return appointments.stream()
                .filter(a -> a.getAppointmentId() == appointmentId)
                .findFirst();
    }

    @Override
    public boolean hasScheduledAppointment(
            int doctorId, LocalDateTime dateTime) {

        return appointments.stream().anyMatch(a ->
                a.getDoctor().getDoctorId() == doctorId
                && a.getAppointmentDateTime().equals(dateTime)
                && "SCHEDULED".equals(a.getStatus())
        );
    }
}
