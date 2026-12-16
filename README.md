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

## Record a decision

Set ID to the UUID returned by submission.

```sh
curl -i "localhost:8080/requests/$ID/decision" -H 'Content-Type: application/json' \
  -d '{"outcome":"REJECTED","reviewer":"analyst-2","reason":"Missing documentation"}'
curl "localhost:8080/requests/$ID/decision"
```

A pending request can be approved or rejected once. Approval takes the same payload with outcome APPROVED and an optional reason. A rejection requires a nonblank reason. Reviewer names are limited to 64 characters and reasons to 255. The local demo uses a supplied reviewer alias.
