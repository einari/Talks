# C# — Cratis Arc + Chronicle

The one C# implementation: Arc turns commands and read models into endpoints, Chronicle stores the facts and builds the read models.
It deliberately shows every way Chronicle turns facts into something useful:

| Slice | Technique | Why |
| --- | --- | --- |
| `OrderDetails` | **Declarative projection** — model-bound attributes on the read model | The default: the mapping lives next to the shape it fills |
| `CustomerActivity` | **Fluent projection** — `IProjectionFor<T>` | When the mapping needs more than an attribute (here: re-keying by customer) |
| `OrderTimeline` | **Reducer** — static `Reduce` methods | When the answer is an ordered history rather than mapped properties |
| `NotifyShipment` | **Reactor** — `[Reactor]` + `[OnceOnly]` | Effects follow facts; projections never send email |
| `OrderState` | **Passive decision model** | What commands read to accept or refuse; Chronicle guards the append |

```text
Shop/Orders/
  Concepts.cs        OrderId, CustomerId, ProductId, Quantity, Money, OrderLine, statuses
  OrderState.cs      passive decision model the state-changing slices read
  PlaceOrder/        command + validator + OrderPlaced
  ApplyDiscount/     command + DiscountPolicy + DiscountApplied
  ReceivePayment/    command + PaymentReceived
  ShipOrder/         command + validator + OrderShipped
  RefundOrder/       command + validator + OrderRefunded
  OrderDetails/      OrderReadModel (attribute projection) + queries
  CustomerActivity/  fluent projection, re-keyed by customer
  OrderTimeline/     reducer: the order told as a story
  NotifyShipment/    reactor: tell the customer once
Shop/Development/    DemoHistory: a month of generated, deterministic history
Shop.Specs/          Given/When/Then for scenarios A–F (in-process, no kernel)
```

## Run it

```bash
docker compose up -d                                  # from the repo root: kernel on :35100
./run.sh                                              # Shop in Development, from csharp/: http://localhost:5100
# kernel on another port?
Cratis__Chronicle__ConnectionString='chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35200' dotnet run --project Shop
```

On first start the app appends ~115 facts for 36 orders, each stamped with when it "happened" over the last 30 days
(`Demo:SeedHistory=false` turns it off; it never appends twice).

```bash
curl localhost:5100/api/shop/orders/order-details/all-orders
curl "localhost:5100/api/shop/orders/order-details/order-by-id?id=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"
curl "localhost:5100/api/shop/orders/order-timeline/timeline-for-order?id=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"
curl  localhost:5100/api/shop/orders/customer-activity/all-customers
```

Time travel in the Chronicle Workbench at <https://localhost:35100> (accept the development certificate):
the event log in order, each order's timeline, and the read-model replay.

## Test it

```bash
dotnet test Shop.Specs
```
