
## Test data strategy

- **Reference data** is seeded by Liquibase (`test` context) and is read-only: no test changes it.
- **Everything else is created by the test itself** through the API, with unique values from `OrderRequestBuilder`.
- **Unique values** mean a test never finds or changes another test's rows, so tests are independent and can run in parallel.
- **No cleanup between tests:** truncating a table would delete rows that other parallel tests are still using, which causes random failures.
- **The database is disposable:** Testcontainers starts a fresh stack per run, and Ryuk removes the containers (with all data) at the end.
