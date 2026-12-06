# BondX – High-Precision Bond Pricing Engine

BondX is a Java 21 / Spring Boot service for fixed-rate bond terms, market curve snapshots, deterministic cash-flow schedules, bond valuation and a separate constant-elasticity demand estimate. The calculation package is plain Java and can be invoked without starting Spring.

## Problem addressed

Problem 1 asks for a deterministic, high-throughput bond engine that handles market data, term-sheet conventions, day-count fractions, cash-flow schedules and price elasticity. This implementation provides a deliberately scoped first version; limitations are listed below rather than claiming unsupported conventions.

## Stack

Java 21, Spring Boot 3.4.12, Maven, PostgreSQL 16, Spring Data JPA, Flyway, BigDecimal, REST, springdoc OpenAPI, JUnit 5, Docker Compose.

## Architecture

- `domain`: immutable bond terms and convention enums.
- `engine`: day-count calculator, schedule generator, curve interpolation, pricing, YTM solver, parallel-shift DV01/modified-duration sensitivity and elasticity. No Spring or persistence imports.
- `service`: orchestration and persistence boundary.
- `persistence`: JPA entities and repositories.
- `api`: request validation, controllers and consistent response envelope.

The pricing engine receives immutable terms, a valuation date, a curve and holiday set. It does not access repositories. Stateless engine instances are safe to share across requests. The API currently uses an empty holiday set; pass a configured calendar when integrating a real calendar source.

## Financial assumptions

- Coupon bonds are fixed-rate, bullet principal repayment, with annual/semi-annual/quarterly/monthly frequencies.
- ACT/ACT means **ISDA**: split the accrual interval at calendar-year boundaries and divide each segment by 365 or 366. ACT/360 and ACT/365 Fixed use actual calendar days. 30/360 uses the US/NASD-style 30-day adjustment coded in `DayCountCalculator`.
- Regular dates are generated backwards from maturity (or a configured last coupon date), and forwards from a configured first coupon date when it is supplied alone. Optional first/last coupon dates therefore create explicit irregular stub periods between issue, coupon boundaries and maturity.
- Business-day adjustment supports Following, Modified Following and Preceding; weekends and an injected holiday set are excluded.
- Curve nodes are annual zero yields discounted with **annual compounding**: `DF(t) = 1 / (1 + z(t))^t`. Zero rates are linearly interpolated by ACT/365F tenor and flat-extrapolated beyond the last node.
- The fractional power is evaluated with `StrictMath.pow` and converted back to BigDecimal at a documented transcendental boundary. Amount aggregation and interpolation use BigDecimal. This is deterministic for a fixed JVM/runtime but not a pure arbitrary-precision fractional-power implementation.
- Accrued interest uses elapsed day-count fraction from the previous contractual coupon date. Clean = dirty - accrued. These documented schedule/pricing conventions must be independently checked against authoritative market references before production financial use.
- Parallel curve sensitivity reprices at +1bp and -1bp; DV01 is `(P(-1bp)-P(+1bp))/2` and modified duration is `(P(-1bp)-P(+1bp))/(2 × P(0) × 0.0001)`.
- YTM is solved by bounded bisection on the same annual-compounded cash-flow equation, between -95% and 500%, with 200 iterations and 1e-14 yield-width tolerance.
- Demand estimate: `Q(P) = Qref * (P / Pref)^(-epsilon)`. It is an estimate, not observed demand.

## Run

Prerequisites: Docker Engine and Docker Compose. Then:

```bash
docker compose up --build
```

API: `http://localhost:8080`; Swagger UI: `http://localhost:8080/swagger-ui.html`; health: `http://localhost:8080/actuator/health`. PostgreSQL and the application container both have health checks. Compose enables the `demo` profile: after migrations, the app calculates and stores one sample valuation using the seeded instrument and curve, and logs the result.

Local Maven commands (the `mvnw` bootstrap downloads Maven 3.9.9 on first use): `./mvnw test`, `./mvnw package`. Run JMH with `./mvnw -Pjmh -DskipTests package` and then `java -jar target/bondx-yubi-challenge-1.0.0.jar '.*PricingBenchmark.*'` after packaging the JMH profile. JMH SampleTime output includes latency percentiles; Throughput mode reports operations per second.

Local execution requires PostgreSQL 16 and environment variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`; defaults are for local development only. Run `./mvnw test` and `./mvnw package`.

## API examples

Create a bond:

```http
POST /api/v1/bonds
Content-Type: application/json
{"name":"Demo 5Y","faceValue":1000,"couponRate":0.05,"issueDate":"2025-01-01","maturityDate":"2030-01-01","frequency":"SEMI_ANNUAL","currency":"INR","dayCount":"ACT_ACT","businessDayConvention":"MODIFIED_FOLLOWING"}
```

Register a curve:

```http
POST /api/v1/market-snapshots
Content-Type: application/json
{"valuationDate":"2026-01-01","description":"Demo curve","nodes":[{"year":0,"zeroRate":0.04},{"year":1,"zeroRate":0.042},{"year":5,"zeroRate":0.045}]}
```

Value it with `POST /api/v1/bonds/{bondId}/valuations` and body `{"marketSnapshotId":"<snapshot-uuid>","valuationDate":"2026-01-01"}`. Parallel rate sensitivity is available at `POST /api/v1/bonds/{bondId}/sensitivity` with the same market snapshot/date body. Dedicated calculation endpoints are `POST /api/v1/bonds/{bondId}/cash-flows` and `POST /api/v1/bonds/{bondId}/accrued-interest` with `{"valuationDate":"2026-01-01"}`, plus `POST /api/v1/bonds/{bondId}/yield-to-maturity` with `{"valuationDate":"2026-01-01","dirtyPrice":1000}`. The migration seeds a sample bond `11111111-1111-1111-1111-111111111111` and curve `22222222-2222-2222-2222-222222222222` for valuation date `2026-01-01`. Elasticity: `POST /api/v1/elasticity` with `{"price":102,"referencePrice":100,"referenceDemand":10000,"elasticity":1.4}`. Valuation history: `GET /api/v1/bonds/{bondId}/valuations`.


A valuation response uses the following envelope (identifiers and calculated decimals are generated at runtime; this is a schema illustration, not a claimed run result):

```json
{
  "success": true,
  "data": {
    "valuationId": "<generated-uuid>",
    "bondId": "<bond-uuid>",
    "marketSnapshotId": "<snapshot-uuid>",
    "valuationDate": "2026-01-01",
    "dirtyPrice": "<calculated-decimal>",
    "accruedInterest": "<calculated-decimal>",
    "cleanPrice": "<calculated-decimal>",
    "yieldToMaturity": "<calculated-decimal>",
    "cashFlows": []
  },
  "message": "OK"
}
```

## Database

Flyway V1 creates `bonds`, `market_snapshots` and `valuations` plus lookup indexes. Hibernate schema generation is set to `validate`.

## Tests and benchmarks

Run `./mvnw test`. Current unit tests cover core day-count examples, coupon schedules, pricing identity/determinism, elasticity invariants and concurrent calls to the stateless engine. API/database integration tests and independent financial reference fixtures remain to be expanded. JMH source is under `src/jmh/java`; use `./mvnw -Pjmh -DskipTests package` to build the benchmark profile. Benchmark protocol is in `benchmarks/README.md`; measured results are pending and must not be inferred from design targets.

## Known limitations

No external market data integration; no floating-rate, amortizing or callable bonds; no end-of-month schedule rule; no persisted holiday calendar; no batch endpoint; no convexity analytics; no independent reference-price dataset; the JMH profile is implemented but still requires execution and result capture. The exact 30/360 variant and coupon-stub rules need confirmation against the challenge's official convention requirements. This is an engineering baseline, not certified production pricing software.
