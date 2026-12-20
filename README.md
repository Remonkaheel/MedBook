# MedBook

MedBook is a clinic appointment and medical-records REST API built with Java 21 and Spring Boot. It is a from-scratch portfolio project: doctor and patient accounts with role-based access, appointment booking that cannot double-book a doctor, and medical records attached to those appointments.

**Status: work in progress. Day 1 of a 14-day build, started 20 December 2026.** Only what is listed under "Current state" exists in this repository today. Everything else is planned, and nothing is written down as done before it is committed.

## Current state

On `main` today:

- A Spring Boot 4.2.1 / Java 21 Maven project, with the Maven wrapper (`mvnw`) included.
- The domain model only: `User`, `DoctorProfile`, `PatientProfile`, `Appointment`, plus the `Role` and `AppointmentStatus` enums, with the JPA mappings:
  - one-to-one from `DoctorProfile` and `PatientProfile` to `User`, owning side, with a unique `user_id`;
  - `Appointment` many-to-one to `DoctorProfile` and to `PatientProfile`, no cascade, no back-reference collections;
  - `LAZY` fetching on every relation;
  - enums stored as strings (`@Enumerated(EnumType.STRING)`).
- `application.properties` with `ddl-auto=update`, `open-in-view=false` and SQL logging on.
- An in-memory H2 database. Hibernate creates the tables at startup and the data is gone when the app stops.

Not in the repository yet: repositories, services, controllers, DTOs, validation, security, tests, Docker, Swagger, email, database migrations, PostgreSQL configuration. All of that is on the roadmap below.

## Running it locally

You need JDK 21. Nothing else: the Maven wrapper downloads Maven, and the database is in-memory.

```
git clone https://github.com/Remonkaheel/MedBook.git
cd MedBook
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The app starts on http://localhost:8080. There are no endpoints yet, so there is nothing to call. The useful output is the startup log, where Hibernate creates the four tables in H2.

## Roadmap

The build runs 14 days, one topic at a time, studying each piece before using it.

Done:

- Day 1: domain model, entities, enums and JPA relationships.

Next:

1. Spring Data repositories and a service layer.
2. DTOs and records for requests and responses, so no entity leaves a controller.
3. REST endpoints for users, doctors, patients and appointments.
4. Booking rules: a doctor cannot be double-booked, and time ranges are validated. The double-booking case is first written as a failing concurrency test, then fixed with a row lock and a unique index.
5. Spring Security with JWT and role-based access (ADMIN, DOCTOR, PATIENT).
6. Medical records and prescriptions tied to appointments.
7. Fixing N+1 queries with `JOIN FETCH`.
8. PostgreSQL in place of H2, and Flyway migrations instead of `ddl-auto=update`.
9. Booking confirmation email.
10. Swagger / OpenAPI documentation.
11. JUnit and Mockito unit tests.
12. Docker and Docker Compose, so the app and its database start with one command.
13. Pagination and sorting.
14. README screenshots, a short design note, and CI.

## Author

Remon Kaheel, 2025 Computer Science graduate, backend developer (Java, Spring Boot, SQL).

- GitHub: https://github.com/Remonkaheel
- Repository: https://github.com/Remonkaheel/MedBook
- Email: oremoo97@gmail.com
