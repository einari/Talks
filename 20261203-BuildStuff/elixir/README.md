# Elixir — Arc Elixir (Plug + Bandit) + Chronicle

A command is a module: `use Cratis.Arc.Command`, `validate/2`, `provide/2` (loads the order's history through a passive
reducer) and `handle/2`, which returns `{:append, event}` or `{:error, refusal}`. No Phoenix.

```bash
docker compose -f ../infrastructure/docker-compose.yml up -d
mix deps.get
mix run --no-halt                       # http://localhost:5600
CHRONICLE_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35200 mix run --no-halt   # other port
mix test                                # 15 specs, no kernel
CHRONICLE_INTEGRATION_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100 mix test --only integration
```

```bash
O=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101; C=0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001
curl -s localhost:5600/api/orders/place-order/place-order -H 'Content-Type: application/json' -d '{"id":"'$O'","customerId":"'$C'","lines":[
  {"productId":"KB-100","productName":"Mechanical keyboard","quantity":1,"unitPrice":89},
  {"productId":"CB-200","productName":"USB-C cable","quantity":2,"unitPrice":12.5}]}'
curl -s "localhost:5600/api/orders/order-details/order-by-id?id=$O"
```

The command's key is `id`. Read-model statuses are written with `"$value(Placed)"` in `define/1`; the plain literal is stored
as a property reference, not a string.
