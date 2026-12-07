package com.hospital.ui;

import com.hospital.facade.HospitalFacade;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight built-in HTTP server providing a web UI and JSON API
 * on top of {@link HospitalFacade} using only the Java standard library.
 */
public class WebUiServer {

    private final int port;
    private final HospitalFacade facade;
    private final List<Patient> patients = new ArrayList<>();
    private final List<Doctor> doctors = new ArrayList<>();
    private final AtomicInteger nextPatientId = new AtomicInteger(1);
    private final AtomicInteger nextDoctorId = new AtomicInteger(1);
    private final AtomicInteger nextAppointmentId = new AtomicInteger(1);
    private HttpServer server;

    public WebUiServer(int port) {
        this.port = port;
        this.facade = new HospitalFacade();
        seedInitialData();
    }

    private void seedInitialData() {
        Patient p1 = addPatientInternal("Ahmad", "Ali", "555-123456", "ahmad@example.com");
        addPatientInternal("Layla", "Omar", "555-234567", "layla@example.com");

        Doctor d1 = addDoctorInternal("Sara", "Hassan", "Cardiology", "555-987654", "sara@hospital.com");
        addDoctorInternal("Khaled", "Mansour", "Pediatrics", "555-876543", "khaled@hospital.com");

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withHour(10).withMinute(30).withSecond(0).withNano(0);
        facade.bookAppointment(nextAppointmentId.getAndIncrement(), p1, d1, tomorrow);
    }

    private Patient addPatientInternal(String firstName, String lastName, String phone, String email) {
        Patient patient = new Patient(nextPatientId.getAndIncrement(), firstName, lastName, phone, email);
        patients.add(patient);
        return patient;
    }

    private Doctor addDoctorInternal(String firstName, String lastName, String specialization, String phone, String email) {
        Doctor doctor = new Doctor(nextDoctorId.getAndIncrement(), firstName, lastName, specialization, phone, email);
        doctors.add(doctor);
        return doctor;
    }

    public synchronized void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handleIndex);
        server.createContext("/api/state", this::handleState);
        server.createContext("/api/patients", this::handleCreatePatient);
        server.createContext("/api/doctors", this::handleCreateDoctor);
        server.createContext("/api/appointments", this::handleBookAppointment);
        server.createContext("/api/appointments/cancel", this::handleCancelAppointment);
        server.createContext("/api/appointments/complete", this::handleCompleteAppointment);
        server.start();
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Path htmlPath = Path.of("web", "index.html");
        if (!Files.exists(htmlPath)) {
            sendText(exchange, 404, "text/plain; charset=UTF-8", "web/index.html not found.");
            return;
        }
        byte[] content = Files.readAllBytes(htmlPath);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, content.length);
        exchange.getResponseBody().write(content);
        exchange.close();
    }

    private synchronized void handleState(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        sendJson(exchange, 200, buildStateJson());
    }

    private synchronized void handleCreatePatient(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = parseFormBody(exchange);
        String firstName = requireParam(params, "firstName");
        String lastName = requireParam(params, "lastName");
        if (firstName == null || lastName == null) {
            sendJson(exchange, 400, "{\"error\":\"First name and last name are required.\"}");
            return;
        }
        String phone = params.getOrDefault("phone", "").trim();
        String email = params.getOrDefault("email", "").trim();
        Patient patient = addPatientInternal(firstName, lastName, phone, email);
        sendJson(exchange, 201, patientToJson(patient));
    }

    private synchronized void handleCreateDoctor(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = parseFormBody(exchange);
        String firstName = requireParam(params, "firstName");
        String lastName = requireParam(params, "lastName");
        String specialization = requireParam(params, "specialization");
        if (firstName == null || lastName == null || specialization == null) {
            sendJson(exchange, 400, "{\"error\":\"First name, last name, and specialization are required.\"}");
            return;
        }
        String phone = params.getOrDefault("phone", "").trim();
        String email = params.getOrDefault("email", "").trim();
        Doctor doctor = addDoctorInternal(firstName, lastName, specialization, phone, email);
        sendJson(exchange, 201, doctorToJson(doctor));
    }

    private synchronized void handleBookAppointment(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = parseFormBody(exchange);
        try {
            int patientId = Integer.parseInt(params.getOrDefault("patientId", ""));
            int doctorId = Integer.parseInt(params.getOrDefault("doctorId", ""));
            String dateTimeRaw = requireParam(params, "dateTime");
            if (dateTimeRaw == null) {
                sendJson(exchange, 400, "{\"error\":\"Appointment date and time are required.\"}");
                return;
            }
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeRaw);

            Patient patient = patients.stream()
                    .filter(p -> p.getPatientId() == patientId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Selected patient not found."));

            Doctor doctor = doctors.stream()
                    .filter(d -> d.getDoctorId() == doctorId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Selected doctor not found."));

            Appointment appointment = facade.bookAppointment(
                    nextAppointmentId.getAndIncrement(),
                    patient,
                    doctor,
                    dateTime
            );
            sendJson(exchange, 201, appointmentToJson(appointment));
        } catch (NumberFormatException | DateTimeParseException e) {
            sendJson(exchange, 400, "{\"error\":\"Invalid patient, doctor, or date/time format.\"}");
        } catch (IllegalStateException e) {
            sendJson(exchange, 409, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private synchronized void handleCancelAppointment(HttpExchange exchange) throws IOException {
        handleStatusAction(exchange, true);
    }

    private synchronized void handleCompleteAppointment(HttpExchange exchange) throws IOException {
        handleStatusAction(exchange, false);
    }

    private void handleStatusAction(HttpExchange exchange, boolean cancel) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = parseFormBody(exchange);
        try {
            int appointmentId = Integer.parseInt(params.getOrDefault("appointmentId", ""));
            if (cancel) {
                facade.cancelAppointment(appointmentId);
                sendJson(exchange, 200, "{\"status\":\"CANCELLED\"}");
            } else {
                facade.completeAppointment(appointmentId);
                sendJson(exchange, 200, "{\"status\":\"COMPLETED\"}");
            }
        } catch (NumberFormatException e) {
            sendJson(exchange, 400, "{\"error\":\"Invalid appointment ID.\"}");
        } catch (IllegalStateException e) {
            sendJson(exchange, 409, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private String buildStateJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"patients\":[");
        for (int i = 0; i < patients.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(patientToJson(patients.get(i)));
        }
        sb.append("],\"doctors\":[");
        for (int i = 0; i < doctors.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(doctorToJson(doctors.get(i)));
        }
        sb.append("],\"appointments\":[");
        List<Appointment> appointments = facade.getAllAppointments();
        for (int i = 0; i < appointments.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(appointmentToJson(appointments.get(i)));
        }
        sb.append("]}");
        return sb.toString();
    }

    private String patientToJson(Patient p) {
        return "{\"id\":" + p.getPatientId()
                + ",\"fullName\":\"" + escapeJson(p.getFullName()) + "\""
                + ",\"phone\":\"" + escapeJson(p.getPhone()) + "\""
                + ",\"email\":\"" + escapeJson(p.getEmail()) + "\"}";
    }

    private String doctorToJson(Doctor d) {
        return "{\"id\":" + d.getDoctorId()
                + ",\"fullName\":\"" + escapeJson(d.getFullName()) + "\""
                + ",\"specialization\":\"" + escapeJson(d.getSpecialization()) + "\""
                + ",\"phone\":\"" + escapeJson(d.getPhone()) + "\""
                + ",\"email\":\"" + escapeJson(d.getEmail()) + "\"}";
    }

    private String appointmentToJson(Appointment a) {
        return "{\"id\":" + a.getAppointmentId()
                + ",\"patientId\":" + a.getPatient().getPatientId()
                + ",\"patientName\":\"" + escapeJson(a.getPatient().getFullName()) + "\""
                + ",\"doctorId\":" + a.getDoctor().getDoctorId()
                + ",\"doctorName\":\"" + escapeJson(a.getDoctor().getFullName()) + "\""
                + ",\"specialization\":\"" + escapeJson(a.getDoctor().getSpecialization()) + "\""
                + ",\"dateTime\":\"" + escapeJson(a.getAppointmentDateTime().toString()) + "\""
                + ",\"status\":\"" + escapeJson(a.getStatus()) + "\"}";
    }

    private Map<String, String> parseFormBody(HttpExchange exchange) throws IOException {
        Map<String, String> result = new HashMap<>();
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (body.isBlank()) {
                return result;
            }
            for (String pair : body.split("&")) {
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length > 1
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        : "";
                result.put(key, value);
            }
        }
        return result;
    }

    private String requireParam(Map<String, String> params, String key) {
        String val = params.get(key);
        if (val == null || val.isBlank()) {
            return null;
        }
        return val.trim();
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json; charset=UTF-8", json);
    }

    private void sendText(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
