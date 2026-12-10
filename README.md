# Gather — Event Ticket Booking System

A full-stack event discovery and ticket booking app built for the Incubyte assessment. Gather includes a Spring Boot REST API, PostgreSQL persistence, JWT authentication and role-based admin operations, plus a responsive React single-page app.

## Features

- Register and sign in with BCrypt password hashing and signed JWT access tokens.
- Browse upcoming events and search by name, venue, category, date range and ticket price.
- Admin event creation, editing, deletion and seat additions. Create the first admin via environment variables.
- Book tickets with validation and transactional row locking to prevent overselling.
- View personal booking history and cancel a confirmed booking before the event begins. Cancellation returns the seats.
- Consistent JSON errors for invalid requests, missing records, duplicate codes, authorization and conflicts.
- AOP audit logging around annotated service actions.
- PostgreSQL database; Docker Compose persists data in a named volume.

## Technology

- Backend: Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA, Spring Security, Jakarta Validation, Spring AOP, JJWT, PostgreSQL.
- Frontend: React, Vite, HTML5, CSS3, Tailwind CSS, Lucide icons.
- Tests: JUnit 5 and Mockito.

## Run locally

Requirements: Java 21, Docker, Node.js 20+ and npm. Maven is invoked through `backend/mvnw`.

1. Start the database from the repository root:

   ```sh
   docker compose up -d postgres
   ```

2. Start the backend:

   ```sh
   cd backend
   ./mvnw spring-boot:run
   ```

   Optional environment variables: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `PORT`. Configure an admin for local use before starting the backend:

   ```sh
   ADMIN_EMAIL=admin@example.com ADMIN_PASSWORD='change-this-password' ./mvnw spring-boot:run
   ```

   Admin bootstrap only runs when both variables are supplied. Registration always creates a regular user. Change the local JWT secret and database password before deploying.

To run the sample-data demonstration without Docker, use `SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run`. This profile stores data in a local H2 file database at `backend/data/gather`; it persists across restarts. Set the same optional admin environment variables to enable admin operations in the demo.

3. Start the frontend in another terminal:

   ```sh
   cd frontend
   npm install
   npm run dev
   ```

   Open <http://localhost:5173>. Set `VITE_API_URL` if the API is not at `http://localhost:8080/api`.

4. Run backend tests and frontend production build:

   ```sh
   cd backend && ./mvnw test
   cd ../frontend && npm run build
   ```

## REST API

All routes are prefixed by `/api`.

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Create a regular account |
| POST | `/auth/login` | Public | Issue a JWT |
| GET | `/events` | Public | List upcoming events |
| GET | `/events/search?q=&category=&from=&to=&minPrice=&maxPrice=` | Public | Search and filter upcoming events |
| POST | `/events` | Admin | Create an event |
| PUT | `/events/{id}` | Admin | Update an event |
| DELETE | `/events/{id}` | Admin | Delete an event |
| POST | `/events/{id}/add-seats` | Admin | Add seats (`{"seats": 50}`) |
| POST | `/events/{id}/book` | Authenticated | Book (`{"tickets": 2}`) |
| GET | `/bookings/me` | Authenticated | List your bookings |
| POST | `/bookings/{id}/cancel` | Authenticated owner | Cancel before event start |
| GET | `/health` | Public | Health check |

Pass the login token in `Authorization: Bearer <token>`. Event dates use ISO local date-time format, for example `2027-02-12T19:30:00`. Search `from` and `to` use the same format. Category values are `CONCERT`, `CONFERENCE`, `SPORTS`, `THEATRE`, `OTHER`.

## Data and business rules

- Event codes and account emails are unique; database unique constraints back up service validation.
- Ticket quantity must be a positive integer and cannot exceed current availability.
- Past events cannot be booked. Events in the past are excluded from discovery.
- A booking snapshots the ticket price and stores its user, event, quantity, timestamp and status.
- Only a booking's owner can cancel it, only once, and only before the event starts.
- Seat reservation, booking creation, cancellation and seat release run in database transactions. A pessimistic event-row lock serializes competing seat changes.
- Event deletion may be blocked by the database when booking history references it; preserve event history rather than silently orphaning bookings.

## Security and observability

Spring Security is stateless. Public routes are limited to authentication, event discovery and health; booking routes require a valid signed token; event management requires `ADMIN`. Registration cannot self-assign a role. Passwords use BCrypt. CORS permits the local Vite origins. The `@Loggable` annotation and `AuditAspect` record successful action duration and failures without logging passwords, tokens or request bodies. In production, use HTTPS, a high-entropy secret from a secret manager, restricted CORS origins, and managed PostgreSQL credentials.

## Screenshots and test report

The app can be previewed locally at `http://localhost:5173`; capture screenshots of the event discovery, booking history and admin view after starting the stack. Automated test results are recorded in `reports/test-report.md`. The suite includes booking-service unit tests and API integration tests for authentication, admin authorization, event search, booking ownership, cancellation, seat restoration and repeat cancellation. Earlier API smoke checks are identified separately in the report.

## My AI Usage

I used OpenAI Codex to help translate the assessment brief into a feature checklist, scaffold the Spring Boot and React implementation, draft tests, and review validation and authorization paths. I reviewed and adjusted the generated code for the requirements, especially transactional seat locking, ownership checks, role restrictions, and readable API errors. AI assistance accelerated repetitive setup and helped surface edge cases. The visible user and assistant messages available from this coding session are recorded chronologically in `prompts/codex-session.md`; tool calls and hidden system or developer instructions are excluded.

## Submission notes

Start a fresh public repository after the assessment was received, or create a Git bundle after committing all work. Do not claim deployment, screenshots or test results that have not actually been produced. Add screenshots to the repository after capturing them from a running instance. The required AI co-author trailer belongs on each AI-assisted commit if you choose to commit this work. The extra API tests in this submission were added after the original implementation commit; the test report does not claim the original work had a Red–Green–Refactor history.
