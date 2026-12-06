# Implementation and Verification Status

## Implemented in source

- Java 21 / Spring Boot 3.4.12 Maven application structure.
- Bond CRUD, market snapshot registration, valuation, history, cash-flow, accrued-interest, YTM, sensitivity and elasticity REST endpoints.
- PostgreSQL entities and Flyway migrations, including deterministic sample bond and curve data.
- ACT/ACT ISDA, ACT/360, ACT/365 Fixed and 30/360 US/NASD-style day count implementations.
- Fixed-rate coupon schedules with optional first/last coupon dates, weekend/holiday adjustment hooks and bullet principal at maturity.
- Zero-curve interpolation, annual-compounded discounting, dirty/clean price, accrued interest, bounded YTM bisection, parallel ±1bp DV01/modified duration and constant-elasticity demand estimate.
- Stateless calculation components, concurrency test source, JUnit test source and a JMH benchmark profile.
- Dockerfile, Compose PostgreSQL/app services, health checks, demo startup valuation, Maven bootstrap scripts, README and eight-section SUBMISSION template.

## Checks actually performed in the available environment

- Compiled the pure Java domain and calculation engine with the installed Java 21 compiler.
- Ran manual smoke programs for day-count output, deterministic bond price, clean/dirty/accrued identity, YTM recovery, irregular coupon periods and parallel-rate sensitivity.
- Parsed `pom.xml` as XML and `docker-compose.yml` as YAML.
- Checked the submission template remains below 800 words.

## Not verified here

Maven is not installed and external dependency downloads are unavailable in this environment. Docker is also unavailable. Therefore the complete Spring Boot application has **not** been Maven-compiled or started here; JUnit tests, Flyway migrations against PostgreSQL, Docker Compose startup, the demo runner and JMH benchmarks have **not** been executed. No benchmark metrics are claimed.

## Remaining engineering work before final submission

- Run `./mvnw test`, `./mvnw package`, and `docker compose up --build` on a network-enabled machine with Docker.
- Validate all conventions and stub cases against authoritative independent financial reference examples and the exact challenge specification.
- Connect the holiday-set hook to a persisted/configurable named market calendar and expose it through the API.
- Add REST/database integration tests, broader independent reference fixtures, extreme-value tests and load testing.
- Execute the JMH profile and record hardware/JVM/workload plus throughput and p50/p95/p99 results.
- Consider batch valuation and immutable market-data caching after baseline profiling.
