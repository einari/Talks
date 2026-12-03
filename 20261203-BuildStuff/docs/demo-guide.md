# Demo guide — 45 minutes

**Message:** *We've spent decades building software that forgets. It's time we started building software that remembers.*

The story is one order. The same order, the same numbers (114.00 → 11.40 off → 102.60), in every part. The audience
should be able to follow it without reading code.

## Before you go on stage

Do this the day before, and again an hour before. Run things **one at a time**; the machine is shared.

```bash
docker compose -f infrastructure/docker-compose.yml up -d        # kernel; wait for "healthy"
curl -sk https://localhost:35000/health                          # -> Healthy
scripts/test-all.sh                                              # every suite green, no kernel needed
scripts/test-all.sh --kernel                                     # and the kernel-backed ones
```

Pre-start the C# app so the seeded history is there and the first request is not cold:

```bash
dotnet run --project csharp/Shop      # http://localhost:5100 ; seeds ~115 facts for 36 orders on first start
```

Open in tabs: the Workbench (`https://localhost:35000`, accept the certificate once), `csharp/Shop/Orders/`,
`screenplay/shop.play`, `docs/comparison.md`. Bump the editor font. Kill any other container using port 35000 first.

Have a terminal ready with these (all against the C# app on :5100):

```bash
ORDER=6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101
B=localhost:5100/api/shop/orders
curl -s "$B/order-details/order-by-id?id=$ORDER" | jq .data
curl -s "$B/order-timeline/timeline-for-order?id=$ORDER" | jq '.data.entries[]'
curl -s  $B/customer-activity/all-customers | jq '.data[0:3]'
```

## Run of show

| Min | Part | What | Where |
| --- | --- | --- | --- |
| 0–5 | Open | The thesis. A database stores *what is*; a log stores *what happened*. | slides |
| 5–15 | **1 — The mechanics** | Command → Handler → Event → Projection → Read model | C# |
| 15–27 | **2 — A complete implementation** | What Chronicle and Arc do for you; history; time travel | C# + Workbench |
| 27–37 | **3 — Screenplay** | The same behavior as intent | `shop.play` |
| 37–42 | **4 — Visual modeling** | The same model, seen | Studio |
| 42–45 | Close | The agentic era; the message | slides |

## Part 1 — Understand the mechanics (10 min)

Open `csharp/Shop/Orders/PlaceOrder/PlaceOrder.cs`. It is 30 lines. Walk it top to bottom and **say each word**:

1. **The command** — `PlaceOrder`: an *intent*. It can be refused.
2. **The validation** — `PlaceOrderValidator`: runs *before* the handler. "An order needs at least one item."
3. **The handler** — `Handle()`: *decides what happened*. It returns an event. It does not write to a database.
4. **The event** — `OrderPlaced`: a *fact*. Past tense. Immutable. Notice what is **not** in it: the order id (that is
   the *event source*) and the time (that is the event's *occurrence time*).

Say: **"The event is the durable fact. Everything else is derived."**

Now show the other end, `OrderDetails/OrderReadModel.cs`. Point at the attributes:
`[SetFrom<OrderPlaced>]`, `[AddFrom<PaymentReceived>]`, `[SubtractFrom<DiscountApplied>]`. Say: **"The read model is a
derived view. Each attribute says which fact contributes which property. Nothing here *decides* anything."**

Then run it live:

```bash
curl -s -X POST localhost:5100/api/shop/orders/place-order/place-order -H 'Content-Type: application/json' -d '{
  "orderId":"11111111-1111-1111-1111-111111111111",
  "customerId":"0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001",
  "lines":[{"productId":"KB-100","productName":"Mechanical keyboard","quantity":1,"unitPrice":89.0},
           {"productId":"CB-200","productName":"USB-C cable","quantity":2,"unitPrice":12.5}]}' | jq .isSuccess
curl -s "$B/order-details/order-by-id?id=11111111-1111-1111-1111-111111111111" | jq .data
```

Show the **refusal** too (an empty `"lines":[]`): the handler never runs, nothing is recorded. Say: **"A refused command
leaves no trace in the log, because nothing *happened*."**

> If a live request fails on stage, `scripts/test-all.sh` and the specs already prove it. Fall back to the spec
> (`csharp/Shop.Specs/Orders/PlaceOrder/when_placing_an_order.cs`) — it reads as Given/When/Then.

## Part 2 — A complete implementation (12 min)

### The vertical slice (2 min)
Show the folder tree: `PlaceOrder/ ApplyDiscount/ ReceivePayment/ ShipOrder/ RefundOrder/ OrderDetails/`.
Say: **"Organised by what the business does, not by technical layer. No Controllers, no Services, no Repositories."**

### What the framework gives you (3 min)
Show `Program.cs` — six lines. Say what you did **not** write: HTTP routing, binding, serialization, validation
plumbing, the event append, the guard against a competing write, the projection engine, the read-model storage.

Show `ApplyDiscount/ApplyDiscount.cs`. The handler takes `OrderState` — **the order's own history**, folded on demand.
Say: **"The decision is made against what already happened. If anything is recorded for this order between the read and
the append, the append is refused."**

Walk the lifecycle with curl: `apply-discount`, a **wrong** `receive-payment` (114 — refused: "Payment must be exactly the
outstanding amount, 102.60"), the right one (102.6), `ship-order`, `refund-order`. After each, re-run the order query and
watch `status` and `financialStatus` change.

### Four ways to read facts (3 min)
Show, in this order, one file each:
- `OrderDetails/OrderReadModel.cs` — **declarative** (attributes). The default.
- `CustomerActivity/CustomerActivity.cs` — **fluent**. Same facts, a different view: one row per *customer*.
- `OrderTimeline/OrderTimeline.cs` — a **reducer**: the order as a story.
- `NotifyShipment/NotifyShipment.cs` — a **reactor**. Say: **"Projections can be rebuilt as often as you like, so they
  never send email. A reactor acts, and `OnceOnly` stops a replay from acting twice."**

### Why history matters — time travel (4 min)
This is the centre of the talk.

1. The seeded history is a month of trading: 36 orders, ~115 facts, some abandoned, some refunded.
   `curl $B/customer-activity/all-customers` — a leaderboard nobody ever wrote to. It *was derived*.
2. Open the **Workbench**. Show the event log in order. Say: **"This is the system. The tables are a cache."**
3. **The rule that changes.** Open `ApplyDiscount/DiscountPolicy`. Today: 10% from 100. Change `EligibleFrom` to `150` in
   the editor and say what *would* happen: new orders under 150 get nothing — **but every old order keeps the discount it
   was granted**, because `DiscountApplied` stored `10%, 11.40`, not the rule. (Do not restart; describe it.)
4. **Rebuild.** In the Workbench, replay the `order-details` read model. Say: **"I just threw the read model away and
   rebuilt it from the facts. Same answer. No event was touched."** This is Scenario F — show it as a spec:
   `OrderDetails/when_the_projection_is_rebuilt.cs` ("should_not_modify_any_historical_event").
5. Show the timeline for Ada's order — five chapters, with real times. Say: **"A database can tell you the order is
   refunded. Only a log can tell you it was discounted, paid, shipped, and *then* refunded — and when."**

> The Workbench's replay controls were not rehearsed while building this (see `limitations.md`). If it behaves
> differently from this script, do step 4 from the spec instead; the point is the same.

## Part 3 — Screenplay (10 min)

Open `screenplay/shop.play`. Say: **"Same behavior. No language."**

Scroll, don't read:

1. **The vocabulary** (top): `concept OrderId : Uuid`, `concept Money : Decimal` with `decimals <= 2`. Domain words, once.
2. **A slice** — `ReceivePayment`. Read three lines aloud:
   `require amount == OrderState.amountDue` / `message "Payment must be exactly the outstanding amount."` /
   `produces PaymentReceived`. Say: **"That is the entire business rule. No handler, no HTTP, no database."**
3. **The projection** — `OrderReadModelProjection`: `from DiscountApplied → discount = amount, subtract total by amount`.
   Put it next to the C# attributes (split screen). Same semantics.
4. **The specification** — `RebuildingFromTheFullHistory`: `given` five facts, `then readmodel` — Scenario F, in business
   language.
5. Run it: `cd screenplay && screenplay test shop.play` → **16 passed**. Say: **"The model is not a diagram. It runs."**

Say the contrast: **"In Part 2 I implemented the mechanics. Here I described the intent. The framework, or an agent,
fills in the rest — and the semantics do not change."** Then open `docs/comparison.md` and show the table: the same
`PlaceOrder` in Kotlin, Java, TypeScript, Go, Elixir. One slide, seven expressions.

Be straight about the limit (it makes you credible): the two handlers that do arithmetic (the order total and the 10%)
are code, because Screenplay mappings copy values, they do not calculate. Show the fenced C# in `PlaceOrder`.

## Part 4 — Visual modeling (5 min)

The model is structured for Studio: slices, screens (`Orders`, `OrderDetail`), all five actions, queries. Import the
`screenplay/` folder in Cratis Studio and walk the same story as a picture: the timeline, with commands, facts and views
on their lanes.

> Prepared, not rehearsed: this model has no shell, forms or UI profile yet, so expect to add a navigation entry in Studio
> (the compiler's `--check all` says so). Decide before the day whether Part 4 is live or a recording.

## Close (3 min) — why this matters in the agentic era

- **Agents act; you need to know why.** A system of record that keeps *what happened, in order, with who and when* is the
  audit trail an autonomous agent needs. A table that was overwritten cannot answer "what did the agent see when it
  decided?"
- **Facts are a contract.** Events are small, named and typed. They are what an agent can safely *read* and *react to*;
  commands are what it is *allowed to ask for*, and a refused command leaves no trace.
- **You can always be wrong and recover.** Rebuild a read model; change a rule; replay. The history is the safety net.
- **Intent is the new source.** Screenplay is the layer an agent and a human can both read. Code becomes the part that is
  generated and re-generated; the timeline is the part that is kept.

End on the line: **"We've spent decades building software that forgets. It's time we started building software that
remembers."**

## If something goes wrong

| Symptom | Fix |
| --- | --- |
| Port 35000 in use | `CHRONICLE_PORT=35100 docker compose -f infrastructure/docker-compose.yml up -d`, then `Cratis__Chronicle__ConnectionString=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100` |
| C# app returns 500 | the kernel is not healthy yet — `curl -sk https://localhost:35000/health`, wait, retry |
| History not seeded | it only seeds into an empty store; drop the `TimelineDemoCSharp` event store (`docker compose down -v`) and restart |
| Read model looks empty right after a command | projections are asynchronous; wait a second and re-query |
| `dotnet` errors about SDK 11 | `csharp/global.json` allows roll-forward to the latest feature band; install .NET 11 |
| Anything else | `scripts/test-all.sh` — if the suites are green, the code is fine and it is the environment |
