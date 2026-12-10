# Automated test report

- Backend: `cd backend && ./mvnw test` — **10 tests, 0 failures, 0 errors, 0 skipped** (verified with Maven 3.9.9 and Java 21 on 2026-12-10).
- Booking service unit tests: 4 tests covering successful reservation and price snapshot, invalid ticket count, capacity conflicts and past-event rejection.
- API integration tests: 6 tests using Spring Boot, MockMvc and an isolated H2 database. They cover user registration and duplicate email, incorrect login password, public event discovery, role-protected event creation, required authentication, search filters/range validation, and booking cancellation ownership, seat restoration and repeat cancellation.
- Frontend: `npm --prefix frontend run build` — **success** (Vite production bundle; previously verified).

The API integration tests are automated and reproducible. Earlier API smoke checks were manual: registration, booking/history, cancellation, seat restoration, duplicate cancellation (409), and regular-user admin denial (403).

## History / TDD note

These additional tests were added after the initial implementation commit. Their successful run is reproducible from the repository, but the existing initial commit does not record a historical Red–Green–Refactor sequence. Do not represent the original implementation as having a test-first commit history.
