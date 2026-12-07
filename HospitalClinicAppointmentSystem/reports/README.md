# Project report: Software Design and Architecture

Copy this file (and this whole `reports/` folder) into your own project repository at
`<your-repo>/reports/README.md`, and fill it out as your project progresses. Replace each
`--- answer here ---` placeholder with your actual answer: don't rename headings or remove
questions, since this file may be scraped/validated automatically.

For any question asking for a screenshot or diagram, save the image under `reports/figures/` and
reference it as:

```markdown
![description](figures/<image>.png)
```

## Overall project checklist

This checklist is *exhaustive*: nobody is expected to check every box. See the module-tagged
checklist on the [Projects page](../pages/projects.md) for the full list; this is a condensed
version for quick reference while filling out the report.

* [x] Repository scaffolded, SOLID refactor documented, patterns applied (M1-M4, Sprint A)
* [x] Architectural style chosen and justified (M5)
* [x] Domain model and service decomposition documented (M6, M7)
* [x] Resilience patterns applied to at least one call (M8)
* [x] Architecture Decision Records written (M9)
* [x] Quality attribute evaluated and a refactor made in response (M10)
* [x] Report filled out and submitted (Sprint B)

## Group information

### Question 1: Group members

> List the group number and the student/member ID for each team member.

--- answer here ---
Group number:1

Group members:
- Student ID: 230504544
- Student ID: 240504556

### Question 2: Third-party frameworks

> Did you use any open-source frameworks or libraries not covered in the course? Which ones, and
> how did they help?
>
> _Recommended length: 0-200 words._

The project currently uses Java and its standard library. No third-party frameworks or external libraries have been intentionally integrated into the current prototype. Standard Java features, including collections and LocalDateTime, are used to manage appointment data and dates. Keeping external dependencies to a minimum makes the application easier to set up, understand, and maintain.
## Structure and design principles (Modules 1-2)

### Question 3: Package structure

> How is your codebase organized into packages/modules? What was the reasoning behind that
> structure?
>
> _Recommended length: 100-200 words._

The codebase is organized into packages according to responsibility. The `com.hospital.app` package contains the `Main` class, which is the application entry point. The `com.hospital.model` package contains the core domain classes: `Patient`, `Doctor`, and `Appointment`. The `com.hospital.repository` package defines the `AppointmentRepository` interface and its in-memory implementation. The `com.hospital.service` package contains appointment business logic and factory classes. The `com.hospital.notification` package contains notification interfaces and implementations for the Observer and Strategy patterns. Finally, the `com.hospital.facade` package contains `HospitalFacade`, which provides a simplified interface to the main system operations.

This structure separates domain data, business rules, storage, notifications, and application access. It improves readability and maintainability while allowing individual components to change with fewer effects on unrelated parts of the system.

### Question 4: SOLID in practice

> Describe one place where you deliberately applied a SOLID principle (or refactored toward one).
> Include a short before/after comparison.
>
> _Recommended length: 150-300 words._

A deliberate refactoring was performed to apply the Dependency Inversion Principle (DIP). This principle states that high-level modules should depend on abstractions rather than concrete implementations.

**Before:** Appointment business logic was more closely coupled to the appointment storage implementation, making it harder to change the storage mechanism or test the service independently.

**After:** The `AppointmentRepository` interface was introduced, and `InMemoryAppointmentRepository` implements that interface. `AppointmentService` receives an `AppointmentRepository` through constructor injection instead of depending directly on a specific repository implementation.

This separates appointment business rules from storage details. The service uses the repository to save appointments, retrieve appointments, and check whether a doctor already has a scheduled appointment at a particular time. A different repository implementation could be introduced later without rewriting the same business logic.

This refactoring improves maintainability and testability. It also makes the storage dependency explicit and supports replacing the in-memory implementation with persistent storage in a future version. Automated unit tests and a persistent repository have not yet been added.

## Design patterns (Modules 3-4)

### Question 5: Creational or structural patterns

> Which creational or structural patterns did you use, and what problem did each one solve in
> your system? If you considered one and decided against it, say why.
>
> _Recommended length: 150-300 words._

The project applies two patterns from the creational and structural categories: Factory Method and Facade.

**Factory Method (creational):** The abstract `AppointmentFactory` defines the appointment creation operation and delegates the actual creation to the abstract `createAppointmentInstance` method. `StandardAppointmentFactory` implements this method by creating an `Appointment` object. This separates object creation from the code that uses appointments and provides an extension point for future appointment types if needed.

**Facade (structural):** `HospitalFacade` provides a simplified interface for booking appointments, cancelling appointments, and retrieving the appointment list. It coordinates the repository, appointment service, notification publisher, notification subscriber, and factory. The application entry point can therefore use the main system operations without manually assembling every component.

Factory Method was chosen to separate object creation from its use. Facade was chosen to reduce complexity at the application entry point. Both patterns are implemented in the current prototype. Additional factory variants were not introduced because the current requirements do not yet justify them.

### Question 6: Behavioral patterns

> Which behavioral patterns did you use, and what problem did each one solve?
>
> _Recommended length: 150-300 words._

The project applies the Observer and Strategy behavioral patterns to manage appointment notifications.

**Observer:** `AppointmentPublisher` maintains a list of subscribers and notifies them when relevant appointment events occur. `AppointmentObserver` defines the notification interface, while `NotificationSubscriber` implements it. When an appointment is booked or cancelled, `AppointmentService` publishes the corresponding event. This separates event producers from notification recipients and allows additional observers to be added later.

**Strategy:** `NotificationStrategy` defines a common interface for sending a notification message. `ImmediateNotificationStrategy` sends messages immediately, while `BatchNotificationStrategy` collects messages for later delivery through its `flush` operation. `NotificationSubscriber` receives a strategy through its constructor and can change it through `setStrategy`.

Together, these patterns separate the decision to publish an appointment event from the way a notification is delivered. They also allow notification behavior to be extended without changing the appointment domain model. In the current prototype, notifications are printed or collected in memory; external services such as email or SMS have not been integrated.

## Architectural style (Module 5)

### Question 7: Architectural style

> Which architectural style did you choose (layered, event-driven, microservices, or another)?
> What quality attributes drove that choice, and what did you give up to get them?
>
> _Recommended length: 200-300 words._

The project uses **Layered Architecture**. The code is organized into packages with distinct responsibilities: the application layer (`com.hospital.app`), domain model (`com.hospital.model`), repository layer (`com.hospital.repository`), business logic (`com.hospital.service`), notification components (`com.hospital.notification`), and facade (`com.hospital.facade`).

This style was selected because the project is a small appointment-management prototype developed for a software design course. The main quality attributes considered were maintainability, understandability, testability, and extensibility. Separating business logic from storage makes it easier to replace the in-memory repository in the future. Separating notification behavior through interfaces and design patterns also makes it easier to add new notification strategies without changing the appointment model.

The main trade-off is that the layered structure introduces additional classes and interfaces compared with a simpler single-class application. Operations may also pass through several components, which adds some structural complexity. The current design does not provide independent deployment or scaling of microservices, and appointment data is stored only in memory.

These trade-offs are acceptable for the current scope because the project prioritizes clear responsibilities and demonstrable design principles over distributed deployment. If the system grows, its architecture can be reassessed based on requirements such as persistent storage, external notification services, security, and increased request volume.The project uses **Layered Architecture**. The code is organized into packages with distinct responsibilities: the application layer (`com.hospital.app`), domain model (`com.hospital.model`), repository layer (`com.hospital.repository`), business logic (`com.hospital.service`), notification components (`com.hospital.notification`), and facade (`com.hospital.facade`).

This style was selected because the project is a small appointment-management prototype developed for a software design course. The main quality attributes considered were maintainability, understandability, testability, and extensibility. Separating business logic from storage makes it easier to replace the in-memory repository in the future. Separating notification behavior through interfaces and design patterns also makes it easier to add new notification strategies without changing the appointment model.

The main trade-off is that the layered structure introduces additional classes and interfaces compared with a simpler single-class application. Operations may also pass through several components, which adds some structural complexity. The current design does not provide independent deployment or scaling of microservices, and appointment data is stored only in memory.

These trade-offs are acceptable for the current scope because the project prioritizes clear responsibilities and demonstrable design principles over distributed deployment. If the system grows, its architecture can be reassessed based on requirements such as persistent storage, external notification services, security, and increased request volume.

## Domain-driven design (Module 6)

### Question 8: Domain model

> Describe your domain model. Did you identify more than one bounded context? If yes, what is the
> boundary between them?
>
> _Recommended length: 150-300 words._


The domain model represents the main concepts involved in managing hospital and clinic appointments.

The system contains three main domain entities:

- **Patient:** Represents a person who wants to book an appointment. It stores the patient's ID, name, phone number, and email.
- **Doctor:** Represents a medical professional. It stores the doctor's ID, name, specialization, phone number, and email.
- **Appointment:** Represents a scheduled meeting between a patient and a doctor. It contains references to both entities, the appointment date and time, and its status.

An appointment must be associated with a valid patient and doctor. Its status can change from SCHEDULED to CANCELLED or COMPLETED. The system prevents a doctor from having two scheduled appointments at the same date and time.

We identified one main bounded context: **Appointment Management**. Patient information, doctor information, booking, cancellation, and appointment status are currently handled within this context.

We did not introduce separate bounded contexts because the current prototype focuses on a single appointment-management domain. Separating patient management or doctor management into independent contexts would add unnecessary complexity at this stage.


## Microservices (Module 7)

### Question 9: Service decomposition

> Is your system one service or several? If several, how did you decide the boundaries? If one,
> explain why splitting it further would not have helped.
>
> _Recommended length: 150-300 words._


The current system is implemented as a single Java application rather than multiple independently deployable services.

The application follows a layered structure with separate responsibilities:

- The application layer contains the Main class and starts the system.
- The facade layer provides a simplified interface through HospitalFacade.
- The service layer contains appointment business logic in AppointmentService.
- The repository layer handles appointment storage through AppointmentRepository and InMemoryAppointmentRepository.
- The notification layer manages appointment events and notification strategies.
- The model layer contains Patient, Doctor, and Appointment.

We decided to keep the application as a single service because the current project is a small prototype with one main business domain: appointment management. Splitting it into microservices would introduce additional complexity, such as network communication, service deployment, distributed data management, and failure handling.

The current layered design provides separation of responsibilities while keeping the system easier to develop, test, and maintain. If the application grows in the future, patient management, doctor management, or notification delivery could be considered for separate services when there is a clear need for independent scaling or deployment.

At this stage, the system does not contain independently deployable services.


### Question 10: API design

> How do your services (or your service and its clients) communicate? Describe the API contract
> for at least one endpoint.
>
> _Recommended length: 100-200 words._


The current application does not expose a REST API or HTTP endpoints. It is a Java application in which the Main class interacts with the system through the HospitalFacade.

The HospitalFacade acts as the main interface for application operations. It provides methods for booking appointments, cancelling appointments, and retrieving all appointments.

The current API contract is represented by the following Java methods:

- bookAppointment(Appointment appointment): accepts an appointment and attempts to book it. It rejects invalid appointments and scheduling conflicts.
- cancelAppointment(int appointmentId): cancels an existing scheduled appointment. It reports an error if the appointment does not exist or cannot be cancelled.
- getAllAppointments(): returns the list of appointments.

These methods provide a simple application-level interface without network communication. A REST API could be introduced in a future version to allow external clients, such as web or mobile applications, to communicate with the appointment system.


## Distributed systems and resilience (Module 8)

### Question 11: Resilience patterns

> Where did you apply a retry, timeout, or circuit breaker? What failure was it protecting
> against?
>
> _Recommended length: 100-200 words._


The application implements the Retry Pattern to improve the reliability of notification delivery.

The NotificationGateway interface defines the notification sending operation, while HttpNotificationGateway implements communication with an HTTP notification endpoint using Java HttpClient.

RetryingNotificationGateway acts as a wrapper around the notification gateway. It retries the operation up to three times when an exception occurs or the HTTP server returns an unsuccessful status code.

An HTTP integration test was implemented using a local test server. The server returned HTTP 503 for the first two requests and HTTP 200 for the third request. The retry mechanism successfully repeated the requests and completed the notification delivery.

The implementation also uses connection and request timeouts to prevent the application from waiting indefinitely.

This approach improves reliability when temporary network or server failures occur. However, the current test uses a local server and does not represent a production notification provider.


### Question 12: Consistency trade-offs

> Did any part of your system have to choose between consistency and availability? How did you
> resolve it?
>
> _Recommended length: 0-200 words. Skip if not applicable._


The application maintains data consistency through validation rules in the AppointmentService and Appointment domain model.

Before booking an appointment, the system checks whether the doctor already has a scheduled appointment at the requested date and time. This prevents conflicting bookings.

Appointment status transitions are also controlled. An appointment can only be cancelled or completed when its current status is SCHEDULED.

The application currently uses an in-memory repository. This provides simple and fast access to data, but appointments are lost when the application stops.

The main trade-off is simplicity versus persistence and scalability. Since the prototype is a single application, distributed consistency mechanisms are not currently required. A future database implementation could provide persistent storage and transaction support.


## Architecture documentation (Module 9)

### Question 13: Architecture Decision Records

> Include at least one Architecture Decision Record (context, decision, consequences) for a real
> trade-off your group made.


The project includes an Architecture Decision Record (ADR) named ADR-001-Architecture-Style.md.

The ADR documents the decision to use Layered Architecture for the Hospital and Clinic Appointment Management System.

It explains the context, the selected architecture, the alternatives considered, and the positive and negative consequences of the decision.

The main reason for selecting Layered Architecture was to separate responsibilities between the application, domain models, business logic, repositories, and notification components.

Microservices were considered but rejected because the project is a small prototype and does not require independently deployable services.

This ADR helps document architectural decisions and provides a reference for future development.


### Question 14: Architecture diagram

> Include a C4-style (or equivalent) diagram of your overall system architecture and explain the
> steps in it.
>
> _Recommended length: 200-400 words + diagram._

The architecture diagram illustrates the overall structure of the Hospital and Clinic Appointment Management System.

The system follows a Layered Architecture, separating the application into different components with specific responsibilities.

First, the Main Application starts the system and communicates with the HospitalFacade. The Facade provides a simplified interface for the main operations, such as booking and cancelling appointments.

The AppointmentService handles the business logic. When a user books an appointment, the service validates the information and checks whether the doctor already has an appointment at the requested date and time.

The service uses the AppointmentRepository interface to access appointment data. The current implementation is InMemoryAppointmentRepository, which stores appointments in memory.

The domain model consists of three main classes: Patient, Doctor, and Appointment. These classes represent the main entities of the system.

For notifications, AppointmentPublisher informs NotificationSubscriber when an appointment is booked or cancelled. The notification component supports different notification strategies. It also supports an HTTP notification gateway with a retry mechanism to handle temporary failures.

Finally, the HTTP gateway communicates with the notification endpoint using Java HttpClient. If a request fails, RetryingNotificationGateway retries it up to three times.

This architecture improves separation of responsibilities, maintainability, and testability. It also makes it easier to extend the system in the future.


![Hospital System Architecture](figures/architecture-diagram.png)


## Quality evaluation and refactoring (Module 10)

### Question 15: Quality attribute scenario

> State one quality attribute scenario you evaluated your design against (for example: "the
> system should handle a 10x traffic spike without manual intervention"). What did the evaluation
> find?
>
> _Recommended length: 150-300 words._

### Quality Attribute: Reliability

The selected quality attribute for this system is Reliability, especially for appointment notifications.

**Scenario:**

- **Source:** The AppointmentService.
- **Stimulus:** A notification request fails because the HTTP notification server temporarily returns an error.
- **Environment:** The application is running normally, but the notification endpoint is temporarily unavailable.
- **Response:** The system automatically retries the notification request up to three times.
- **Response Measure:** The notification should be delivered successfully if the server becomes available within the retry attempts. If all attempts fail, the system reports an error instead of waiting indefinitely.

**Evaluation:**

We evaluated this scenario using a local HTTP test server. The server returned HTTP 503 for the first two requests and HTTP 200 for the third request.

The test confirmed that RetryingNotificationGateway detected the failures, retried the requests, and successfully delivered the notification on the third attempt.

This evaluation demonstrates that the retry mechanism improves notification reliability when temporary failures occur. However, permanent server failures still require additional handling in a production environment.


### Question 16: Refactor driven by the evaluation

> Describe a refactor you made as a direct result of that evaluation.
>
> _Recommended length: 100-200 words._

### Refactoring: Separation of Appointment Conflict Validation

During the quality evaluation, we identified that AppointmentService was responsible for both appointment management and checking scheduling conflicts.

To improve maintainability and separation of responsibilities, we extracted the appointment conflict validation logic into a new class called AppointmentConflictValidator.

**Before Refactoring:**
AppointmentService handled the booking process, including checking whether a doctor already had an appointment at the requested date and time.

**After Refactoring:**
AppointmentConflictValidator is now responsible for checking scheduling conflicts. AppointmentService delegates this validation to the new class before saving an appointment.

**Evaluation:**
After the refactoring, we executed Main.java and ConsistencyTest.java. The tests confirmed that valid appointments can still be booked, conflicting appointments are rejected, and cancellation rules continue to work correctly.

This refactoring improves code organization, maintainability, and the ability to test appointment validation independently. The system's existing behavior remained unchanged.

## Overall discussion

### Question 17: Struggles

> What were the biggest struggles in the project, and how did you address them?
>
> _Recommended length: 200-400 words._

During the development of the Hospital and Clinic Appointment Management System, we faced several technical challenges.

**1. Applying Design Patterns:**
One challenge was understanding how to apply design patterns correctly without making the system unnecessarily complicated. We addressed this by implementing Factory Method, Facade, Observer, and Strategy patterns, each with a specific responsibility.

**2. Preventing Appointment Conflicts:**
We needed to ensure that a doctor could not have two scheduled appointments at the same date and time. We implemented validation in the service layer and later refactored it into a separate AppointmentConflictValidator class.

**3. Handling Notification Failures:**
Another challenge was dealing with temporary notification server failures. We implemented the Retry Pattern using an HTTP notification gateway and tested it with a local HTTP server that returned temporary errors before succeeding.

**4. Maintaining Code Organization:**
As the project grew, keeping responsibilities separated became important. We organized the code into packages such as model, service, repository, notification, facade, and app.

These challenges helped us understand the importance of software architecture, separation of concerns, testing, and maintainable code.

### Question 18: Contributions and AI tool usage

> State each team member's individual contributions. Additionally, state if/how you used
> generative AI tools (ChatGPT, Copilot, etc.) in the project.
>
> _Recommended length: 50-300 words._

### Group Contributions

The project was developed collaboratively by the two group members.

**Group Member 1 – Student ID: 230504544**
- Worked on the application structure and Java implementation.
- Contributed to appointment management and business logic.
- Participated in implementing and testing design patterns.

**Group Member 2 – Student ID: 240504556**
- Contributed to the system design and architecture documentation.
- Participated in implementing notification components and testing.
- Helped prepare the project report and diagrams.

Both members contributed to reviewing the implementation, testing the system, and discussing architectural decisions.

### AI Tool Usage

AI tools, including ChatGPT, were used as development assistants during the project.

They helped explain design patterns, suggest code improvements, identify implementation issues, and improve technical documentation.

AI-generated suggestions were reviewed, adapted, and tested by the group members before being included in the project. The group members remained responsible for the final implementation and decisions.


### Question 19: Extras

> Did you implement anything not covered by the questions above? What, and why?
>
> _Recommended length: 0-200 words._

The project includes several additional features that improve its functionality and reliability.

- **Appointment Status Management:** Appointments support SCHEDULED, CANCELLED, and COMPLETED states with validation to prevent invalid status transitions.
- **Appointment Conflict Prevention:** The system prevents doctors from having multiple scheduled appointments at the same date and time.
- **Flexible Notifications:** The notification component supports Immediate and Batch notification strategies.
- **HTTP Notification Integration:** The system includes an HTTP notification gateway using Java HttpClient.
- **Retry Mechanism:** Failed notification requests can be retried up to three times.
- **Integration Testing:** A local HTTP test server was used to simulate temporary server failures and verify successful retry behavior.

These additional features demonstrate the practical application of software design principles, design patterns, and reliability techniques.