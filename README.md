# MedBook

MedBook is a clinic appointment and medical-records REST API built with Java 21 and Spring Boot. It is a from-scratch portfolio project: doctor and patient accounts with role-based access, appointment booking that cannot double-book a doctor, and medical records attached to those appointments.

**Status: work in progress. Day 3 of a 14-day build, started 20 December 2026.** Only what is listed under "Current state" exists in this repository today. Everything else is planned, and nothing is written down as done before it is committed.

## Current state

On `main` today:

- A Spring Boot 4.2.1 / Java 21 Maven project, with the Maven wrapper (`mvnw`) included.
- Domain model (`entity` and `enums`): `User`, `DoctorProfile`, `PatientProfile`, `Appointment`, plus `Role` and `AppointmentStatus` enums, with the JPA mappings:
  - one-to-one from `DoctorProfile` and `PatientProfile` to `User`, owning side, with a unique `user_id`;
  - `Appointment` many-to-one to `DoctorProfile` and to `PatientProfile`, no cascade, no back-reference collections;
  - `LAZY` fetching on every relation;
  - enums stored as strings (`@Enumerated(EnumType.STRING)`).
- Spring Data JPA repositories (`UserRepository`, `DoctorProfileRepository`, `PatientProfileRepository`, `AppointmentRepository`) and a service layer (`UserService`) with email normalization (`Locale.ROOT`), duplicate protection, and `@Transactional`.
- First vertical slice for `User`: `RegisterRequest` and `UserResponse` records, bean validation (`@Valid`), `UserController` (`POST /api/users` returning `201 Created` with `Role.PATIENT` enforced server-side, and `GET /api/users/{id}`), plus `GlobalExceptionHandler` (`400`, `404`, `409`).
- Dev-profile admin seeder (`@Profile("dev")`) and temporary smoke/runner setup.
- `application.properties` with `ddl-auto=update`, `open-in-view=false`, and SQL logging on.
- An in-memory H2 database. Hibernate creates the tables at startup and the data is gone when the app stops.

Not in the repository yet: doctor/patient/appointment endpoints, booking overlap/concurrency tests, Spring Security and JWT, medical records, `JOIN FETCH` tuning, PostgreSQL configuration, Flyway migrations, email notifications, Swagger/OpenAPI, unit tests, Docker/Compose, pagination/sorting, and CI.

## Running it locally

You need JDK 21. Nothing else: the Maven wrapper downloads Maven, and the database is in-memory.
```
git clone https://github.com/Remonkaheel/MedBook.git
cd MedBook
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The app starts on http://localhost:8080. `POST /api/users` and `GET /api/users/{id}` are available; Hibernate creates the tables in H2 at startup.

## Roadmap

The build runs 14 days, one topic at a time, studying each piece before using it.

Done:

- Day 1: domain model, entities, enums and JPA relationships.
- Day 2: Spring Data repositories and `UserService`.
- Day 3: `User` DTOs, validation, `UserController`, and `GlobalExceptionHandler` (with public registration locked to `PATIENT` and dev admin seeding).

Next:

1. Doctor, patient, and appointment endpoints.
2. Booking rules: a doctor cannot be double-booked, and time ranges are validated. The double-booking case is first written as a failing concurrency test, then fixed with a row lock and a unique index.
3. Spring Security with JWT and role-based access (ADMIN, DOCTOR, PATIENT).
4. Medical records and prescriptions tied to appointments.
5. Fixing N+1 queries with `JOIN FETCH`.
6. PostgreSQL in place of H2, and Flyway migrations instead of `ddl-auto=update`.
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
