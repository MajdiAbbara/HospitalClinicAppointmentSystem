# Hospital and Clinic Appointment Management System

## 1. Project Overview

A Java application for managing hospital and clinic appointments. The system supports appointment booking, cancellation, conflict validation, and event notifications.

## 2. Main Use Cases

- Create patients and doctors.
- Create and book appointments.
- Prevent a doctor from receiving two scheduled appointments at the same date and time.
- Cancel scheduled appointments.
- Notify subscribers when appointments are booked or cancelled.
- Support immediate and batched notification strategies.

## 3. Architecture

The project uses **Layered Architecture** to separate domain models, appointment storage, business logic, notifications, and the application facade.

### Main Packages

- `com.hospital.app`: Application entry point.
- `com.hospital.model`: Patient, Doctor, and Appointment entities.
- `com.hospital.repository`: Appointment storage abstraction and in-memory implementation.
- `com.hospital.service`: Appointment business logic and factory classes.
- `com.hospital.notification`: Observer and Strategy implementations.
- `com.hospital.facade`: Simplified interface to the appointment system.

## 4. Design Patterns

### Factory Method — Creational

`AppointmentFactory` defines the appointment creation method, while `StandardAppointmentFactory` implements the concrete creation operation.

### Facade — Structural

`HospitalFacade` provides a simplified interface for booking, cancelling, and listing appointments.

### Observer — Behavioral

`AppointmentPublisher` notifies subscribed observers when appointment events occur.

### Strategy — Behavioral

`NotificationStrategy` allows interchangeable notification behavior through `ImmediateNotificationStrategy` and `BatchNotificationStrategy`.

## 5. SOLID Refactoring

The repository abstraction separates storage from business logic.

**Before:** Appointment storage and conflict checking were handled directly by the service through an internal list.

**After:** `AppointmentService` depends on the `AppointmentRepository` interface, and `InMemoryAppointmentRepository` implements the storage operations.

This change demonstrates Dependency Inversion Principle (DIP) and improves testability and maintainability.

## 6. Quality Attributes

- **Maintainability:** Responsibilities are separated across classes and packages.
- **Extensibility:** New notification strategies can implement `NotificationStrategy`.
- **Reliability:** The service rejects conflicting bookings and repeated cancellation attempts.

## 7. Testing

Manual console tests verified successful booking, rejection of a conflicting booking, cancellation, rejection of repeated cancellation, and notification delivery.

## 8. Current Limitations

The application is currently a console-based prototype. Appointment data is stored in memory and is not retained after the application closes. No external notification provider or persistent database is currently integrated.
