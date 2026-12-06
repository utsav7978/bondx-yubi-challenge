# Yubi Engineering Campus Challenge – BondX

**Problem:** Problem 1 – High-Precision Bond Pricing Engine  
**Candidate Name:** Utsav Kumar Singh  
**Institution:** VIT-AP University  
**College Roll Number:** 23BCE8802  
**GitHub Repository:** https://github.com/utsav7978/bondx-yubi-challenge.git 
**Target Commit SHA:** 7546ed6eff0d7a91c0ae526a6694f70318c861ab

## 1. Problem Definition

Problem 1 requires a deterministic, high-throughput bond pricing engine that processes market data, bond term-sheet conventions, day-count fractions, cash-flow schedules and price elasticity. The system must provide reliable financial calculations, reproducible results and maintainable architecture.

## 2. Solution Approach with Use Case

BondX provides REST APIs to create and retrieve fixed-rate bonds, register market snapshots and perform financial calculations.

A user can:
1. Create a bond with its face value, coupon rate, maturity, payment frequency and conventions.
2. Submit a market snapshot containing zero-rate yield-curve data.
3. Calculate bond valuation using the selected market snapshot.
4. Generate future coupon and principal cash flows.
5. Calculate accrued interest and yield to maturity.
6. Evaluate sensitivity to interest-rate changes and estimate price elasticity of demand.

The initial implementation focuses on fixed-rate bullet bonds. Sample market data is provided for evaluation.

## 3. User Interface Design

BondX is a backend-focused application without a separate graphical frontend. Swagger UI provides interactive API documentation and allows users and evaluators to execute REST requests and inspect responses.

## 4. System Architecture and Technical Approach

The application uses Java 21, Spring Boot 3.4.12, Maven and PostgreSQL. Spring Data JPA handles persistence, while Flyway manages database migrations. Docker Compose provides the application and database environment.

The architecture separates API controllers, services, persistence and the core financial calculation engine.

The calculation engine implements day-count conventions, cash-flow schedule generation, yield-curve interpolation, bond pricing, accrued interest, yield-to-maturity calculation, sensitivity analysis and price elasticity.

BigDecimal is used for monetary and financial calculations. StrictMath is used at the fractional discount-exponentiation boundary. The implementation uses linear interpolation over ACT/365F curve tenors and annual compounding for discounting.

## 5. Invariants, Concurrency and Edge Conditions

Bond inputs are validated, and invalid configurations and calculation inputs are rejected. The calculation components are stateless and use immutable inputs to support concurrent requests without shared calculation state.

The automated tests cover bond pricing, day-count calculations, cash-flow schedules, price elasticity and concurrent pricing execution. Additional independent financial reference fixtures, API integration tests and broader calendar and stub-period edge cases remain areas for further validation.

## 6. Empirical Benchmarks and Performance Metrics

The automated test suite currently contains 15 tests, all passing. The Maven package build completed successfully. Docker Compose successfully built and started the application and PostgreSQL database, and the health endpoint returned HTTP 200 with status UP.

Formal throughput, latency percentile and JMH benchmark measurements have not yet been executed. No unmeasured performance figures are claimed.

## 7. Trade-Off Analysis and Scalability Limits

A modular monolithic architecture was selected to keep deployment and transaction management straightforward while separating financial calculations from persistence and API concerns.

PostgreSQL provides persistent storage for bonds, market snapshots and valuation history. The current implementation focuses on fixed-rate bullet bonds and individual valuation requests. Batch processing, richer holiday calendars, additional instrument types and expanded benchmarking are potential future improvements.

At higher workloads, batch valuation, optimized curve access, caching of immutable market snapshots and horizontal application scaling can be considered.

## 8. AI Assistance Audit Log

**AI tools used:** ChatGPT was used for project planning, code generation assistance, implementation guidance, debugging and documentation.

**Issue identified:** During the submission review, the initial AI-generated project description and implementation scope were broader than the verification evidence available. In particular, the existing tests did not establish independent financial reference parity or comprehensive API integration coverage.

**Diagnosis:** Reviewing the implementation status and the test suite showed that 15 passing tests demonstrated the tested calculation and concurrency cases, but did not establish complete financial correctness across all conventions and edge cases.

**Correction:** The submission was revised to distinguish implemented functionality from remaining validation work. Unsupported claims of complete production readiness and unmeasured performance were removed.

**Verification:** `mvn test` completed successfully with 15 tests passing and zero failures or errors. `mvn clean package` completed successfully, and Docker-based application startup and the health endpoint were verified.