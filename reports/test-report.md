# Automated test report

- Backend: `work/tools/apache-maven-3.9.9/bin/mvn -Dmaven.repo.local=work/m2repo -f backend/pom.xml test` — **BUILD SUCCESS**
- Booking service: 4 tests, 0 failures, 0 errors, 0 skipped.
- Frontend: `npm --prefix frontend run build` — **success** (Vite production bundle).

Scenarios: successful reservation with booking-time price; zero-ticket rejection; over-capacity rejection without changing seats; past-event booking rejection.

API smoke checks against the running demo profile: registration, booking and booking history, cancellation, seat restoration, duplicate cancellation (409), and regular-user admin access denial (403) all passed.
