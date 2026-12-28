# MedBook

MedBook is a clinic appointment and medical-records REST API built with Java 21 and Spring Boot. It is a from-scratch portfolio project: doctor and patient accounts with role-based access, appointment booking that cannot double-book a doctor, and medical records attached to those appointments.

**Status: work in progress. Day 5 of a 14-day build, started 20 December 2026.** Only what is listed under "Current state" exists in this repository today. Everything else is planned, and nothing is written down as done before it is committed.

## Current state

On `main` today:

- A Spring Boot 4.2.1 / Java 21 Maven project, with the Maven wrapper (`mvnw`) included.
- Domain model (`entity` and `enums`): `User`, `DoctorProfile`, `PatientProfile`, `Appointment`, plus `Role` and `AppointmentStatus` enums, with the JPA mappings:
  - one-to-one from `DoctorProfile` and `PatientProfile` to `User`, owning side, with a unique `user_id`;
  - `Appointment` many-to-one to `DoctorProfile` and to `PatientProfile`, no cascade, no back-reference collections;
  - `LAZY` fetching on every relation;
  - enums stored as strings (`@Enumerated(EnumType.STRING)`).
- Spring Data JPA repositories for all four entities, with the derived queries the API needs: user by email, profile by user id, doctor by specialty, and appointments by doctor or by patient, newest first.
- A DTO layer that keeps entities out of the API: `RegisterRequest`/`UserResponse`, `DoctorCreateRequest`/`DoctorResponse`, `PatientCreateRequest`/`PatientResponse`, `AppointmentCreateRequest`/`AppointmentResponse`. Every response is a Java `record`, and none of them carries a password: `UserResponse` is `id`, `fullName`, `email`, `role`.
- Static mappers (`DoctorMapper`, `PatientMapper`, `AppointmentMapper`) that build the response records inside the service transaction, so no lazy association is read after the session closes (`open-in-view=false`).
- Services (`UserService`, `DoctorService`, `PatientService`, `AppointmentService`) that own the transaction boundary (`@Transactional` on the class, `readOnly` on the reads) and the business rules: a doctor profile can only be created for a user with role `DOCTOR` and a patient profile for a user with role `PATIENT`, neither of them twice; an appointment needs an existing doctor profile and patient profile, and its `endTime` must be after its `startTime`.
- Password hashing with BCrypt through `spring-security-crypto` alone: `PasswordConfig` exposes a `BCryptPasswordEncoder` bean, and registration and the dev seeder both hash before saving. Spring Security itself is not on the classpath yet, so there is no filter chain and the endpoints are unauthenticated. Authentication and role-based access are day 12.
- Controllers for `users`, `doctors`, `patients` and `appointments`, all returning DTOs with explicit status codes: `201 Created` plus a `Location` header on create, `200 OK` on reads, `404` and `409` and `400` on the failures below.
- One `GlobalExceptionHandler` for the whole API. Besides validation and not-found errors it reads the database constraint name out of a `DataIntegrityViolationException` and maps it: duplicate email and duplicate profile to `409`, the `end_time > start_time` check and a foreign-key violation to `400`.
- A dev-profile seeder (`DevUsersSeeder`, `@Profile("dev")`) that creates one `ADMIN`, one `DOCTOR` and one `PATIENT` user with BCrypt-hashed passwords, and skips any user that already exists.
- `application.properties` with `ddl-auto=validate`, `open-in-view=false`, and SQL logging on. Hibernate checks the schema against the entities at startup and never creates or alters it.
- The schema is owned by Flyway: `src/main/resources/db/migration/V1__init_schema.sql` creates `users`, `doctor_profiles`, `patient_profiles` and `appointments`, with their foreign keys, the unique `user_id` constraints on both profile tables, the `end_time > start_time` check on `appointments`, and the indexes on `users (email)`, `appointments (doctor_id, start_time)` and `appointments (patient_id)`.
- An in-memory H2 database in PostgreSQL compatibility mode. A fresh run produces the four tables plus `flyway_schema_history`; the migration applies once and does nothing on the next start, and the data is gone when the app stops.

Not in the repository yet: booking overlap and concurrency handling (the failing test, then the row lock and the unique index), Spring Security and JWT, medical records and prescriptions, `JOIN FETCH` tuning, PostgreSQL configuration, email notifications, Swagger/OpenAPI, unit tests beyond the context-load test, Docker/Compose, pagination and sorting, and CI.

## API

Every controller works with DTO records only and never returns an entity. A created resource comes back as `201 Created` with `Location` pointing at its own URL.

### Users

- `POST /api/users` takes `fullName`, `email`, `password` and an optional `phone`. `fullName`, `email` and `password` are required, `email` must be a valid address, the password must be at least 6 characters, and the role is always `PATIENT`: it is set in the service and never read from the request. The email is stored lowercased.
- `GET /api/users/{id}` returns the user.

### Doctors

- `POST /api/doctors` takes `userId`, `specialty`, an optional `bio` (up to 2000 characters) and `consultationFee`. The user must exist and have role `DOCTOR`, and must not already have a doctor profile.
- `GET /api/doctors` lists every doctor. `GET /api/doctors?specialty=cardiology` filters by specialty, case-insensitively.
- `GET /api/doctors/{id}` returns one doctor profile.

### Patients

- `POST /api/patients` takes `userId` and an optional `dateOfBirth` (must be in the past) and `gender`. The user must exist and have role `PATIENT`, and must not already have a patient profile.
- `GET /api/patients/{id}` returns one patient profile.

### Appointments

- `POST /api/appointments` takes `doctorId`, `patientId`, `startTime` and `endTime` as ISO-8601 local date-times (`2027-01-05T10:00:00`). `startTime` must be in the future and `endTime` after it, and both the doctor profile and the patient profile must exist. An appointment is created as `BOOKED`.
- `GET /api/appointments/{id}` returns one appointment.
- `GET /api/appointments?doctorId=1` or `GET /api/appointments?patientId=1` lists that doctor's or that patient's appointments, newest first. Passing both parameters, or neither, is a `400`.

### Errors

Application errors come from one `GlobalExceptionHandler`, and all of them share the same body: `status`, `error`, `message`, `path`, `timestamp`, plus `details` when there is field-level information.

- `400` for a body that fails validation, with the field messages in `details` (`{"email": "Invalid email format"}`), for a body that cannot be parsed, for a `startTime`/`endTime` pair that is out of order, and for a user whose role does not match the profile being created.
- `404` for an id that does not exist.
- `409` for an email that is already registered, for a second profile on the same user, and for any other constraint the handler cannot name.

Errors raised by Spring itself, before the handler is reached, keep Spring's default body instead: `415` for an unsupported media type, `405` for a wrong method, and the default `404` for a path that matches no controller.

## Running it locally

You need JDK 21. Nothing else: the Maven wrapper downloads Maven, and the database is in-memory.

```
git clone https://github.com/Remonkaheel/MedBook.git
cd MedBook
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The app starts on http://localhost:8080. On startup Flyway applies `V1__init_schema.sql` and creates the four tables plus `flyway_schema_history`; the next start finds the migration recorded and skips it. Because `ddl-auto=validate`, a mismatch between the entities and the migration fails the startup instead of quietly changing the schema.

The H2 console is at http://localhost:8080/h2-console, with JDBC URL `jdbc:h2:mem:medbook`, user `sa` and an empty password.

To start with the `dev` profile, which seeds three users:

```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows, use `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`.

| Role | Email | Password |
| --- | --- | --- |
| `ADMIN` | admin@medbook.local | `Admin123!` |
| `DOCTOR` | doctor@medbook.local | `Doctor123!` |
| `PATIENT` | patient@medbook.local | `Patient123!` |

These are seed accounts for a local in-memory database in the `dev` profile only. The passwords are stored BCrypt-hashed like any other user's, and the seeder does nothing if the users already exist.

## Roadmap

The build runs 14 days, one topic at a time, studying each piece before using it.

Done:

- Day 1: domain model, entities, enums and JPA relationships.
- Day 2: Spring Data repositories and `UserService`.
- Day 3: `User` DTOs, validation, `UserController`, and `GlobalExceptionHandler` (with public registration locked to `PATIENT` and dev admin seeding).
- Day 4: Flyway with `V1__init_schema.sql` for the whole schema, and Hibernate switched to `ddl-auto=validate`, done on a branch and a pull request.
- Day 5: DTOs and mappers for doctor, patient and appointment, the three services and three controllers, BCrypt password hashing, a dev seeder with one user per role, and constraint-name mapping in the exception handler.

Next:

1. Booking rules: a doctor cannot be double-booked. The case is first written as a failing concurrency test, then fixed with a row lock and a unique index.
2. Spring Security with JWT and role-based access (ADMIN, DOCTOR, PATIENT).
3. Medical records and prescriptions tied to appointments.
4. Fixing N+1 queries with `JOIN FETCH`.
5. PostgreSQL in place of H2.
6. Booking confirmation email.
7. Swagger / OpenAPI documentation.
8. JUnit and Mockito unit tests.
9. Docker and Docker Compose, so the app and its database start with one command.
10. Pagination and sorting.
11. README screenshots, a short design note, and CI.

## Author

Remon Kaheel, 2025 Computer Science graduate, backend developer (Java, Spring Boot, SQL).

- GitHub: https://github.com/Remonkaheel
- Repository: https://github.com/Remonkaheel/MedBook
- Email: oremoo97@gmail.com
