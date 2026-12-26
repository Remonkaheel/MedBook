# MedBook

MedBook is a clinic appointment and medical-records REST API built with Java 21 and Spring Boot. It is a from-scratch portfolio project: doctor and patient accounts with role-based access, appointment booking that cannot double-book a doctor, and medical records attached to those appointments.

**Status: work in progress. Day 4 of a 14-day build, started 20 December 2026.** Only what is listed under "Current state" exists in this repository today. Everything else is planned, and nothing is written down as done before it is committed.

## Current state

On `main` today:

- A Spring Boot 4.2.1 / Java 21 Maven project, with the Maven wrapper (`mvnw`) included.
- Domain model (`entity` and `enums`): `User`, `DoctorProfile`, `PatientProfile`, `Appointment`, plus `Role` and `AppointmentStatus` enums, with the JPA mappings:
  - one-to-one from `DoctorProfile` and `PatientProfile` to `User`, owning side, with a unique `user_id`;
  - `Appointment` many-to-one to `DoctorProfile` and to `PatientProfile`, no cascade, no back-reference collections;
  - `LAZY` fetching on every relation;
  - enums stored as strings (`@Enumerated(EnumType.STRING)`).
- Spring Data JPA repositories (`UserRepository`, `DoctorProfileRepository`, `PatientProfileRepository`, `AppointmentRepository`) and a service layer (`UserService`) with email normalization (`Locale.ROOT`), duplicate protection, and `@Transactional`.
- First vertical slice for `User`: `RegisterRequest` and `UserResponse` records, bean validation (`@Valid`), `UserController` (`POST /api/users` returning `201 Created` with a `Location` header and `Role.PATIENT` enforced server-side, and `GET /api/users/{id}`), plus `GlobalExceptionHandler` (`400`, `404`, `409`).
- Dev-profile admin seeder (`@Profile("dev")`) and temporary smoke/runner setup.
- `application.properties` with `ddl-auto=validate`, `open-in-view=false`, and SQL logging on. Hibernate checks the schema against the entities at startup and never creates or alters it.
- The schema is owned by Flyway: `src/main/resources/db/migration/V1__init_schema.sql` creates `users`, `doctor_profiles`, `patient_profiles` and `appointments`, with their foreign keys, the unique `user_id` constraints on both profile tables, the `end_time > start_time` check on `appointments`, and the indexes on `users (email)`, `appointments (doctor_id, start_time)` and `appointments (patient_id)`.
- An in-memory H2 database in PostgreSQL compatibility mode. A fresh run produces the four tables plus `flyway_schema_history`; the migration applies once and does nothing on the next start, and the data is gone when the app stops.

Not in the repository yet: doctor/patient/appointment endpoints, booking overlap/concurrency tests, Spring Security and JWT, medical records, `JOIN FETCH` tuning, PostgreSQL configuration, email notifications, Swagger/OpenAPI, unit tests beyond the context-load test, Docker/Compose, pagination/sorting, and CI.

## API

Two endpoints exist so far, both for `User`. Controllers work only with DTOs (`RegisterRequest`, `UserResponse` records) and never return entities.

- `POST /api/users` takes `fullName`, `email`, `password` and `phone`, and returns `201 Created` with `Location: /api/users/{id}` and the created user. `fullName`, `email` and `password` are required, `email` must be a valid address, the password must be at least 6 characters, and the role is always `PATIENT`: it is set in the service and never read from the request.
- `GET /api/users/{id}` returns `200 OK` with the user.

Errors come from one `GlobalExceptionHandler`, and all of them share the same body: `status`, `error`, `message`, `path`, `timestamp`, plus `details` when there is field-level information.

- `400` for a body that fails validation, with the field messages in `details` (`{"email": "Invalid email format"}`), and for a body that cannot be parsed.
- `404` for an id that does not exist.
- `409` for an email that is already registered, and for a database constraint violation.

## Running it locally

You need JDK 21. Nothing else: the Maven wrapper downloads Maven, and the database is in-memory.
```
git clone https://github.com/Remonkaheel/MedBook.git
cd MedBook
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The app starts on http://localhost:8080. On startup Flyway applies `V1__init_schema.sql` and creates the four tables plus `flyway_schema_history`; the next start finds the migration recorded and skips it. Because `ddl-auto=validate`, a mismatch between the entities and the migration fails the startup instead of quietly changing the schema.

`POST /api/users` and `GET /api/users/{id}` are available. The H2 console is at http://localhost:8080/h2-console, with JDBC URL `jdbc:h2:mem:medbook`, user `sa` and an empty password.

To start with the `dev` profile, which seeds an `ADMIN` account (`admin@medbook.local`):
```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows, use `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`.

## Roadmap

The build runs 14 days, one topic at a time, studying each piece before using it.

Done:

- Day 1: domain model, entities, enums and JPA relationships.
- Day 2: Spring Data repositories and `UserService`.
- Day 3: `User` DTOs, validation, `UserController`, and `GlobalExceptionHandler` (with public registration locked to `PATIENT` and dev admin seeding).
- Day 4: Flyway with `V1__init_schema.sql` for the whole schema, and Hibernate switched to `ddl-auto=validate`, done on a branch and a pull request.

Next:

1. Doctor, patient, and appointment endpoints.
2. Booking rules: a doctor cannot be double-booked, and time ranges are validated. The double-booking case is first written as a failing concurrency test, then fixed with a row lock and a unique index.
3. Spring Security with JWT and role-based access (ADMIN, DOCTOR, PATIENT).
4. Medical records and prescriptions tied to appointments.
5. Fixing N+1 queries with `JOIN FETCH`.
6. PostgreSQL in place of H2.
7. Booking confirmation email.
8. Swagger / OpenAPI documentation.
9. JUnit and Mockito unit tests.
10. Docker and Docker Compose, so the app and its database start with one command.
11. Pagination and sorting.
12. README screenshots, a short design note, and CI.

## Author

Remon Kaheel, 2025 Computer Science graduate, backend developer (Java, Spring Boot, SQL).

- GitHub: https://github.com/Remonkaheel
- Repository: https://github.com/Remonkaheel/MedBook
- Email: oremoo97@gmail.com
