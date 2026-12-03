# Java — Arc Kotlin from plain Java (Spring Boot) + Chronicle

Same slices as every other implementation; idiomatic Java: `record` commands and events, `ConceptAs` records, `Optional` for absent state,
annotation-driven projections, `@Reducer`, `@Reactor @OnceOnly`. KSP generates the command and query adapters.

```bash
docker compose -f ../infrastructure/docker-compose.yml up -d
./gradlew bootRun                       # http://localhost:5300
CRATIS_CHRONICLE_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35200 ./gradlew bootRun   # other kernel port
./gradlew test                          # no kernel needed
```

```bash
O=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101; C=0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001
curl -s localhost:5300/api/place-order -H 'Content-Type: application/json' -d '{"orderId":"'$O'","customerId":"'$C'","lines":[
  {"productId":"KB-100","productName":"Mechanical keyboard","quantity":1,"unitPrice":89},
  {"productId":"CB-200","productName":"USB-C cable","quantity":2,"unitPrice":12.5}]}'
curl -s -X QUERY localhost:5300/api/orders/by-id -H 'Content-Type: application/json' -d '{"arguments":{"id":"'$O'"}}'
```

Queries use the HTTP `QUERY` method with `{"arguments": …}`. Commands: `place-order`, `apply-discount`, `receive-payment`,
`ship-order`, `refund-order`. Other queries: `/api/orders`, `/api/timelines/by-id`, `/api/customers`.
The shipment notice is written to the application log.

Kotlin has no projection or reactor test scenario, so those paths were verified by driving the running app end to end
(see [../docs/limitations.md](../docs/limitations.md)).

**Java is the Kotlin SDK used from Java**, not a separate SDK. You write no Kotlin: Arc's compiler plugin generates the
adapters. Targets Java 17, so no pattern-matching `switch`.
