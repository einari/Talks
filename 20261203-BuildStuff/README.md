# Your system is a timeline

Sample code for the Build Stuff 2026 talk *Your system is a timeline. Start treating it like one.*

One small e-commerce order, told seven times — C#, Kotlin, Java, TypeScript, Go, Elixir and Screenplay — all on
[Cratis Chronicle](https://github.com/Cratis/Chronicle) for event storage and projections.

**Learn more:** [cratis.io](https://cratis.io) for the platform and its documentation, and
[cratis.studio](https://cratis.studio) for Cratis Studio, where event models are designed and built.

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
| [`docker-compose.yml`](docker-compose.yml) | the Chronicle kernel (with Workbench) on port 35100 | — |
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

### 1. Start Chronicle

Every implementation needs a Chronicle kernel. You need [Docker](https://docs.docker.com/get-docker/), then, from the repository root:

```bash
docker compose up -d       # the kernel (with its own MongoDB) on localhost:35100
docker compose ps          # wait until it says "healthy"
```

| What | Address |
| --- | --- |
| **Chronicle Workbench** | <https://localhost:35100> |
| Chronicle connection string (what the apps use) | `chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100` |

The Workbench is **HTTPS only**: `http://localhost:35100` will not connect. It uses a development certificate, so accept the
browser's certificate warning the first time. The port is published on `127.0.0.1` only, so the kernel (which has
development credentials) is not reachable from other machines.

In the Workbench, pick the event store for the implementation you are running (for example `TimelineDemoCSharp`) to see the
event log, observers and read models, and use **Time Machine** on a read model instance to step through its history.

Port 35100 taken? `CHRONICLE_PORT=35200 docker compose up -d`, and give each app that port in its connection string (each
language's README shows how). The kernel keeps its data inside the container, so `docker compose down && docker compose up -d` starts over with an empty one.

Every sample defaults to this kernel, so there is nothing to configure. `source scripts/parallel-kernel-env.sh` points every
sample and `scripts/test-all.sh` at it explicitly (or at `CHRONICLE_PORT` when you changed it).

### 2. Run an implementation

| Language | Prerequisites | Run | Test (no kernel) | App port |
| --- | --- | --- | --- | --- |
| C# | .NET SDK 11 | `dotnet run --project csharp/Shop` | `dotnet test csharp/Shop.Specs` | 5100 |
| Kotlin | JDK 17+ | `cd kotlin && ./gradlew bootRun` | `./gradlew test` | 5200 |
| Java | JDK 17+ | `cd java && ./gradlew bootRun` | `./gradlew test` | 5300 |
| TypeScript | Node 22+ | `cd typescript && npm install && npm start` | `npm test` | 5400 |
| Go | Go 1.26+ | `cd go && go run .` | `go test ./...` | 5500 |
| Elixir | Elixir 1.18+ / OTP 27+ | `cd elixir && mix deps.get && mix run --no-halt` | `mix test` | 5600 |
| Screenplay | the [Cratis CLI](https://www.cratis.io/cli/getting-started/) | `scripts/run-screenplay.sh` | `cd screenplay && screenplay test application.play` | 9090 |

The C# app also **seeds a month of generated history** the first time it starts (every fact with its own time and
correlation id), so there is something to explore straight away ([csharp/README.md](csharp/README.md)).

`scripts/test-all.sh` runs every suite sequentially; `scripts/test-all.sh --kernel` adds the specs that need a live kernel.

#### The C# frontend

The C# sample generates typed TypeScript proxies beside the C# on every build, and has a small React frontend in
`csharp/Shop/.frontend` (Vite, yarn):

```bash
cd csharp
yarn install               # once
dotnet run --project Shop  # the API on http://localhost:5100
yarn dev                   # the frontend on http://localhost:5173, proxying /api to the API
```

### 3. The Screenplay, with the Cratis CLI

[`screenplay/`](screenplay) holds the same behavior as a [Screenplay](https://www.cratis.io) model: `.play` files
describing commands, events, projections, screens and specifications as intent, not code. The Cratis CLI compiles it, tests
it and **runs it** in a local sandbox, no code needed.

**Install the CLI** by following the [Cratis CLI installation guide](https://www.cratis.io/cli/getting-started/) (Homebrew,
a native binary or the .NET global tool). `cratis run` also needs Docker.

```bash
scripts/run-screenplay.sh  # boots a throwaway Stage sandbox from the model; extra options go to `cratis run`
```

Why a script and not plain `cratis run`? `cratis run` mounts one folder and nothing outside it, and this model is in two
places on purpose: the application in [`screenplay/`](screenplay), and the Carts slices with their `.play` files beside the
C# in [`csharp/Shop/CartsFinished`](csharp/Shop/CartsFinished). The script copies the `.play` files of both into a temporary
folder with the same layout and runs that. (`cd screenplay && cratis run` still works, but without the Carts slices it
refuses the model, because `screenplay/Shop/Shop.play` imports them.)

When it says *Ready*, the sandbox serves:

| What | Address |
| --- | --- |
| The running application (Stage API) | <http://localhost:9090> |
| API reference | <http://localhost:9090/scalar/v1> |
| Chronicle Workbench of the sandbox | <https://localhost:35000>, HTTPS only. Sign in with `admin` / `ChangeMeNow!` (see the [`cratis run` reference](https://www.cratis.io/cli/reference/run/)) |

`cratis run` uses its own kernel on 35000, so it can run at the same time as the kernel from `docker compose` (35100). Press
Ctrl+C to stop it. Add `--sample-data` to seed the sandbox, or use `cratis stop` to stop one that is left running.

Working with the model:

```bash
cd screenplay
screenplay .                          # compile everything reachable from application.play: 0 errors
screenplay test application.play      # run every Given/When/Then specification in the model
screenplay . --check all              # what a renderer would still want (forms, navigation, UI profile)
```

Edit a `.play` file, run `screenplay test application.play`, then restart `scripts/run-screenplay.sh` to see the change live.
[screenplay/README.md](screenplay/README.md) explains the layout, and [`seed.play`](screenplay/seed.play) holds the seed
data the sandbox starts with. The C# **Carts** sample keeps its Screenplay beside the code, in
[`csharp/Shop/CartsFinished`](csharp/Shop/CartsFinished), and is imported by the Shop module.

### Specs that need the kernel

An in-process test kit cannot reimplement Chronicle's projection engine, and where a kit does not, the spec says so:

| Language | In-process specs cover | Kernel-backed specs cover | Run them |
| --- | --- | --- | --- |
| C# | everything (A–F) | — | — |
| Kotlin / Java | command decisions, reducers, rebuild (F) | the app was driven end to end over HTTP | — |
| TypeScript | commands, reducers | read-model scenarios A–F | `npm run test:kernel` |
| Go | commands, reducer, reactor | read-model scenarios A–F | `CHRONICLE_INTEGRATION_CONNECTION_STRING=… go test ./...` |
| Elixir | commands, decision model | read-model scenarios A–F, fluent projection | `CHRONICLE_INTEGRATION_CONNECTION_STRING=… mix test --only integration` |
| Screenplay | every specification in the model | — | — |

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
