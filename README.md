# Credit requests

Local Spring Boot exercise using Java 21, Maven 3.9 and in-memory H2. Use synthetic data only. Authentication is outside the exercise and data resets on restart.

Run `mvn test` or start the API with `mvn spring-boot:run`.

Submit a request in euros, then look it up using the returned UUID.

```sh
curl -i localhost:8080/requests -H 'Content-Type: application/json' \
  -d '{"customerRef":"C-42","amount":2500.00,"termMonths":24}'
curl localhost:8080/requests/REPLACE_WITH_UUID
```

Amounts must be positive with at most two decimal places. Terms range from 1 to 120 months. New requests are PENDING.
