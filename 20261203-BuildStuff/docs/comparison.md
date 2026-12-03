# One scenario, seven expressions

The same concepts, how each language says them. Everything below is in the repository; nothing is invented. Paths are
relative to each implementation's `Orders/` slice folder (Go and Elixir use their own naming).

## The mechanics, side by side

### The command, its handler and its event

| | The command | The handler | The fact it returns |
| --- | --- | --- | --- |
| **C#** | `[Command] record PlaceOrder(...)` | `Handle()` on the record, returns the event | `[EventType] record OrderPlaced(...)` |
| **Kotlin** | `@Command data class PlaceOrder(...)` | `fun handle()` on the class | `@EventType data class OrderPlaced(...)` |
| **Java** | `@Command record PlaceOrder(...)` | `handle()` on the record | `@EventType record OrderPlaced(...)` |
| **TypeScript** | `@command() class PlaceOrder` | `handle()` method | `@eventType() class OrderPlaced` |
| **Go** | `struct PlaceOrder` + `Register` | a `handle` function, `Decide` is pure | `struct OrderPlaced` in `events` |
| **Elixir** | `use Cratis.Arc.Command` module | `handle/2`, returns `{:append, event}` | `use ...EventType` module |
| **Screenplay** | `command PlaceOrder` | `handler` (opaque) or `produces` mappings | `event OrderPlaced` |

In C#, Kotlin, Java and TypeScript **returning the event is the whole persistence story**: Arc appends it. Go and Elixir
make the append an explicit result (`order.Apply(ctx, event)`, `{:append, event}`), which reads a little more verbosely
and is just as safe.

### Where the order id lives

The order id is the **event source id**, not a payload field, in every language. The timestamp is the event's
*occurrence time* from its context. So `OrderPlaced` carries the customer, the lines and the total, and the read model
gets `id` and `placedAt` from the event's metadata.

### Deciding against history

Four slices (`ApplyDiscount`, `ReceivePayment`, `ShipOrder`, `RefundOrder`) decide from the order's own history.

| | How a command reads the order's history | How the append is guarded |
| --- | --- | --- |
| **C#** | `Handle(OrderState? order)` — a **passive** model-bound read model | Chronicle guards the append |
| **Kotlin / Java** | `handle(order: OrderState?)` / `handle(Optional<OrderState>)` — a reducer | `EventsWithConcurrencyScopes` with the last sequence number |
| **TypeScript** | `@inject(commandReadModel(OrderState, { optional: true }))` | Arc's Chronicle integration |
| **Go** | `orderstate.Orders.Get(ctx, inv)` — an **aggregate** that replays history | `order.Apply` commits with the loaded position |
| **Elixir** | `provide/2` → `DecisionReads.get_detached` — a **passive reducer** | the detached read carries the guard |
| **Screenplay** | `reads OrderState by orderId` + `command reads protected` | declared: the model guards the decision |

A command that decides on stale facts must not win. Every language has a way to say that; the *spelling* differs.

### The read side: four ways Chronicle turns facts into something useful

| Technique | When | C# | Kotlin / Java | TypeScript | Go | Elixir | Screenplay |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **Declarative projection** (the default) | the mapping sits beside the shape it fills | attributes: `[SetFrom<OrderPlaced>]`, `[AddFrom<…>]` | annotations: `@SetFrom`, `@AddFrom` | decorators: `@setFrom`, `@addFrom` | struct tags: `chronicle:"set(OrderPlaced,from=total)"` | `define/1` with `from(Event, set: …)` | `projection … => …` |
| **Fluent projection** | the mapping needs more than a tag can say — here, re-keying by customer | `IProjectionFor<T>` | `IProjectionFor<T>` | `IProjectionFor<T>` | `projections.NewBuilder` | `from(…, key: :customer_id)` | `from … key customerId` |
| **Reducer** | the answer is an ordered history | `static Reduce(...)` | `@Reducer` class | `@reducer` + `@handles` | `reducers.On` handlers | `use Reducer`, `reduce/3` | `reducer … on …` |
| **Reactor** | an effect that follows a fact | `[Reactor] [OnceOnly]` | `@Reactor @OnceOnly` | `@reactor` `@onceOnly` | `reactors.OnceOnly()` | `use Reactor, once_only: true` | `reaction … when …` |

The rule of thumb is the same everywhere: **projections fold and can be rebuilt as often as you like, so they must not
have effects; a reactor acts, and `once only` keeps a replay of history from acting twice.**

### How the read model is queried

| | Query |
| --- | --- |
| **C#** | `static OrderById(OrderId, IReadModels)` on the read model — Arc serves it |
| **Kotlin / Java** | `@Path` `static` method on the read model, `getInstanceByKey` |
| **TypeScript** | `@query(...)` static method, `ChronicleReadModels.findInstanceById` |
| **Go** | `queries.Register[OrderReadModel](builder, "OrderById", …)` |
| **Elixir** | `query :order_by_id` in a `use Cratis.Arc.ReadModel` module |
| **Screenplay** | `query OrderById => OrderReadModel optional` |

## The same behavior, in numbers

All seven agree on Ada's order (`shared/sample-data.json`): 89.00 + 2 × 12.50 = **114.00**; the 10% discount is **11.40**;
**102.60** is due, paid, shipped and refunded. Every implementation refuses the same six things with the same messages.

## Given / When / Then, idiomatic in each

| | Command side | Read side | Rebuild (F) |
| --- | --- | --- | --- |
| **C#** | `Slice<PlaceOrder>` `.GivenEvents(…)` `.Run()` | `ReadModelScenario<T>` | rebuilt `ReadModelScenario` ≡ original; events compared |
| **Kotlin** | `CommandScenario` `.execute(…)` `.shouldSucceed()` | reducer scenario | fold twice, compare the story, count the events |
| **Java** | `CommandScenario` + `BlockingCommandScenario` | reducer folded over recorded events | same, with real recorded contexts |
| **TypeScript** | `ChronicleCommandScenario.for(…)` | `ChronicleKernelScenario` (kernel) | read back through the store, events unchanged |
| **Go** | a pure `Decide(state)` test | `chronicletest.NewReadModelScenario` (kernel) | two folds, compared |
| **Elixir** | `DecisionCase` over a real reducer | `KernelCase` (kernel) | replay stored facts into a second, empty store |
| **Screenplay** | `specification … given … when … then` | `then readmodel …` | the full history as `given`, final state as `then` |

## What the abstraction ladder looks like

Plain intent (Screenplay) → framework (Arc) → infrastructure (Chronicle). The Screenplay describes **what and why** in
about 590 lines for all five slices, four views and a reaction, with 16 executable specifications. The C#, Kotlin,
Java, TypeScript, Go and Elixir implementations are **how**, with the framework taking everything between the intent and
the event store: routing, binding, validation plumbing, the append, the guard, the projection engine, and the
read-model storage. Nothing about the *semantics* changes as you go down.
