# TypeScript — Arc TypeScript (`@cratis/platform`) + Chronicle

Decorator-driven: `@command()`, `@eventType()`, `@readModel()` with `@setFrom`/`@addFrom`/`@subtractFrom`,
`@reducer` + `@handles`, `@reactor` + `@onceOnly`. Refusals use `rejected(ValidationResult.error(...))`.

```bash
docker compose -f ../infrastructure/docker-compose.yml up -d
npm install
npm run generate                        # proxies + generated metadata (re-run after changing a command or read model)
npm start                               # http://localhost:5400
CHRONICLE_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35200 npm start   # other port
npm test                                # 12 specs, no kernel
npm run test:kernel                     # 6 read-model specs against a real kernel (CHRONICLE_CONNECTION_STRING)
```

```bash
O=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101; C=0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001
curl -s localhost:5400/api/orders/place-order/place-order -H 'Content-Type: application/json' -d '{"orderId":"'$O'","customerId":"'$C'","lines":[
  {"productId":"KB-100","productName":"Mechanical keyboard","quantity":1,"unitPrice":89},
  {"productId":"CB-200","productName":"USB-C cable","quantity":2,"unitPrice":12.5}]}'
curl -s "localhost:5400/api/orders/order-details/order-by-id?id=$O"
```
