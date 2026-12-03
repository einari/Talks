# Go — Arc Go + Chronicle

A command is a struct with a pure `Decide`; the handler loads the order aggregate, decides against its history and
`Apply`s the fact. Projections are struct tags (`chronicle:"set(OrderPlaced,from=total)"`) plus a fluent builder;
reducers and reactors are handler lists. Facts live in one package (`orders/events`) because Go forbids import cycles.

```bash
docker compose -f ../infrastructure/docker-compose.yml up -d
go run .                                # http://127.0.0.1:5500
CHRONICLE_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35200 go run .   # other port
go test ./...                           # 11 pure specs run anywhere; the 6 projection specs skip without a kernel
CHRONICLE_INTEGRATION_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100 go test ./...
```

```bash
O=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101; C=0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001
curl -s localhost:5500/api/orders/place-order -H 'Content-Type: application/json' -d '{"orderId":"'$O'","customerId":"'$C'","lines":[
  {"productId":"KB-100","productName":"Mechanical keyboard","quantity":1,"unitPrice":89},
  {"productId":"CB-200","productName":"USB-C cable","quantity":2,"unitPrice":12.5}]}'
curl -s "localhost:5500/api/orders/order-by-id?id=$O"
```

Uses `arc.go` v0.1.4 and a pseudo-version of its Chronicle integration (not yet tagged), `chronicle.go` v0.28.2.
