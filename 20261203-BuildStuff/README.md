# Your system is a timeline

Sample code for the Build Stuff 2026 talk *Your system is a timeline. Start treating it like one.*

One small e-commerce order, told seven times — C#, Kotlin, Java, TypeScript, Go, Elixir and Screenplay — all on
[Cratis Chronicle](https://github.com/Cratis/Chronicle) for event storage and projections.

> We've spent decades building software that forgets. It's time we started building software that remembers.

## The story every implementation tells

A customer places an order. That is a **command**; a **handler** decides what happened and returns an **event**;
Chronicle persists it; a **projection** folds the facts into a **read model**; the app **queries** the read model.

```text
PlaceOrder ─▶ handler ─▶ OrderPlaced ─▶ Chronicle ─▶ projection ─▶ OrderReadModel ─▶ query
   intent       decision     fact          durable      derived        a view          answer
```

Then the order lives on: `DiscountApplied`, `PaymentReceived`, `OrderShipped`, `OrderRefunded`. The event is the
durable fact; the read model is a derived representation you can throw away and rebuild.

| Slice | Command | Fact | Rule it decides on |
| --- | --- | --- | --- |
| `PlaceOrder` | `PlaceOrder` | `OrderPlaced` | at least one item, positive quantities and prices |
| `ApplyDiscount` | `ApplyDiscount` | `DiscountApplied` | **the rule that changes over time**: 10% from 100; once per order |
| `ReceivePayment` | `ReceivePayment` | `PaymentReceived` | exactly the outstanding amount, *after* the discount |
| `ShipOrder` | `ShipOrder` | `OrderShipped` | the order must be paid |
| `RefundOrder` | `RefundOrder` | `OrderRefunded` | the order must be paid, once; returns what was paid |

Why history matters: `DiscountApplied` stores **the outcome** (10%, 11.40), not the rule. Change the threshold tomorrow
and every old order still says what it was granted. Delete the read model and rebuild it from the facts and you get the
same answer. Nothing in the log is ever edited.

## What is where

| Folder | What | Chronicle integration |
| --- | --- | --- |
| [`csharp/`](csharp) | **Cratis Arc** + Chronicle: commands, attribute and fluent projections, reducer, reactor, seeded history | native client |
| [`kotlin/`](kotlin) | **Arc Kotlin** (Spring Boot) + Chronicle | native client |
| [`java/`](java) | **Arc Kotlin** with plain Java records and classes | native client (Kotlin-based, Java-friendly API) |
| [`typescript/`](typescript) | **Arc TypeScript** (`@cratis/platform`) + Chronicle | native client |
| [`go/`](go) | **Arc Go** + Chronicle | native client |
| [`elixir/`](elixir) | **Arc Elixir** (Plug + Bandit) + Chronicle | native client |
| [`screenplay/`](screenplay) | the same behavior as a Cratis Screenplay model | compiler and in-memory runner |
| [`shared/sample-data.json`](shared/sample-data.json) | the data and expected outcomes every implementation uses | — |
| [`infrastructure/`](infrastructure) | `docker-compose.yml` for the Chronicle kernel | — |
| [`docs/`](docs) | [comparison](docs/comparison.md), [demo guide](docs/demo-guide.md), [limitations](docs/limitations.md) | — |

Every language has a **native** Chronicle SDK; none of this is an HTTP shim. Where a language could not do something the
others can, it is in [docs/limitations.md](docs/limitations.md) — not hidden.

## Every slice has the same shape

Vertical slices, not layers. A slice holds its command, handler, validation and event; read models sit beside the view
they serve. No `Controllers/`, `Services/` or `Repositories/` anywhere.

```text
Orders/
  PlaceOrder/       command + validation + OrderPlaced
  ApplyDiscount/    command + DiscountPolicy + DiscountApplied
  ReceivePayment/   command + PaymentReceived
  ShipOrder/        command + validation + OrderShipped
  RefundOrder/      command + validation + OrderRefunded
  OrderState/       passive decision model the four slices above read
  OrderDetails/     OrderReadModel  ← declarative projection (attributes / tags / declarations)
  CustomerActivity/ a second view, re-keyed by customer ← fluent projection
  OrderTimeline/    the order as a story ← reducer
  NotifyShipment/   effect on OrderShipped ← reactor, once only
```

## Run it

You need Docker for the Chronicle kernel, plus the toolchain for whichever language you want to run.

```bash
docker compose up -d     # kernel on :35100, Workbench at https://localhost:35100
```

Port 35100 taken? `CHRONICLE_PORT=35200 docker compose up -d`, and give each app that
port in its connection string (each README shows how).

### Beside other Chronicle stacks (Studio, `cratis run`)

The root [`docker-compose.yml`](docker-compose.yml) runs a kernel on **35100**, so it can run while Cratis Studio
(`./run.sh --alt-ports`, Chronicle on 45000) is up and while `cratis run` in `screenplay/` uses its own defaults (Chronicle
35000, the solution on 9090).

```bash
docker compose up -d                       # kernel on :35100, Workbench at https://localhost:35100
source scripts/parallel-kernel-env.sh      # every sample and scripts/test-all.sh now use it
```

| Language | Prerequisites | Run | Test (no kernel) | App port |
| --- | --- | --- | --- | --- |
| C# | .NET SDK 11 | `dotnet run --project csharp/Shop` | `dotnet test csharp/Shop.Specs` | 5100 |
| Kotlin | JDK 17+ | `cd kotlin && ./gradlew bootRun` | `./gradlew test` | 5200 |
| Java | JDK 17+ | `cd java && ./gradlew bootRun` | `./gradlew test` | 5300 |
| TypeScript | Node 22+ | `cd typescript && npm install && npm start` | `npm test` | 5400 |
| Go | Go 1.26+ | `cd go && go run .` | `go test ./...` | 5500 |
| Elixir | Elixir 1.18+ / OTP 27+ | `cd elixir && mix deps.get && mix run --no-halt` | `mix test` | 5600 |
| Screenplay | the `screenplay` CLI | `cd screenplay && screenplay test shop.play` | (same) | — |

The C# app also **seeds a month of generated history** the first time it starts, so there is something to explore
([csharp/README.md](csharp/README.md)).

`scripts/test-all.sh` runs every suite sequentially; `scripts/test-all.sh --kernel` adds the specs that need a live kernel.

### Specs that need the kernel

An in-process test kit cannot reimplement Chronicle's projection engine, and where a kit does not, the spec says so:

| Language | In-process specs cover | Kernel-backed specs cover | Run them |
| --- | --- | --- | --- |
| C# | everything (A–F) | — | — |
| Kotlin / Java | command decisions, reducers, rebuild (F) | the app was driven end to end over HTTP | — |
| TypeScript | commands, reducers | read-model scenarios A–F | `npm run test:kernel` |
| Go | commands, reducer, reactor | read-model scenarios A–F | `CHRONICLE_INTEGRATION_CONNECTION_STRING=… go test ./...` |
| Elixir | commands, decision model | read-model scenarios A–F, fluent projection | `CHRONICLE_INTEGRATION_CONNECTION_STRING=… mix test --only integration` |
| Screenplay | all 16 specifications | — | — |

## Given / When / Then

Scenarios A–F from the brief, in every implementation. Conceptually identical; idiomatic in each language.

| | Given | When | Then |
| --- | --- | --- | --- |
| **A** | two valid items | `PlaceOrder` | `OrderPlaced` recorded, read model `Placed` |
| **B** | a placed, eligible order | `ApplyDiscount` | `DiscountApplied` recorded, total reduced |
| **C** | a placed order with an amount due | `ReceivePayment` | `PaymentReceived` recorded, order `Paid` |
| **D** | a paid order | `ShipOrder` | `OrderShipped` recorded, shipment reflected |
| **E** | a paid, un-refunded order | `RefundOrder` | `OrderRefunded` recorded, financial status `Refunded` |
| **F** | a complete history and a read model built from it | the projection is rebuilt | same state; **no event modified** |

## Cratis AI corpus

This repository was set up with `cratis ai install --profiles cratis/application,cratis/engineering --harnesses pi,claude
--languages csharp,kotlin,java,typescript,go,elixir,react`. That installed the Cratis rules and skills (under
`.cratis/`, `.claude/`, `.pi/`) that guided the implementations.
