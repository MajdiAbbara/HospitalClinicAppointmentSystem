
# ADR-001: Use Layered Architecture

## Status
Accepted

## Context
The Hospital and Clinic Appointment Management System requires a clear structure to separate business logic, data access, domain models, and application entry points.

## Decision
We decided to use Layered Architecture with the following packages:

- app: Application entry point.
- model: Domain entities.
- repository: Data access abstraction and implementation.
- service: Business logic and appointment operations.
- notification: Notification handling and communication.
- facade: Simplified interface to the application.

## Alternatives Considered

- Microservices Architecture: Rejected because the project is a small prototype and does not require independently deployed services.
- Monolithic Architecture without layers: Rejected because it would make responsibilities less separated and harder to maintain.

## Consequences

Positive:
- Better separation of responsibilities.
- Easier maintenance and testing.
- Clear package organization.
- Easier future extension.

Negative:
- More classes and interfaces.
- Additional complexity compared with a very simple application.
