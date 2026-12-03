# Limitations and honest differences

The languages do not have identical capabilities, and some of what the brief asks for needs a footnote.
Everything here was hit while building the samples, not guessed.

## Integration: native SDK vs API

**All six languages use a native Chronicle client.** There is no API-only integration in this repository, because every
requested language has a native SDK. They are not equally mature:

| Language | Chronicle client | Arc layer used | Notes |
| --- | --- | --- | --- |
| C# | `Cratis.Chronicle` 19.183.2 | `Cratis` (Arc) 23.18.0 | the reference implementation |
| Kotlin | `io.cratis:chronicle` 7.14.0 | `io.cratis:cratis` 7.11.1 | Spring Boot |
| Java | the same Kotlin artifacts | the same | a Kotlin-based SDK with Java-friendly APIs; Arc generates Kotlin adapters for Java classes |
| TypeScript | `@cratis/chronicle` 6.80.2 | `@cratis/platform` 1.0.0 | |
| Go | `chronicle.go` v0.28.2 | `arc.go` v0.1.4 + chronicle integration (pseudo-version) | the Arc Chronicle integration is not yet tagged |
| Elixir | `cratis_chronicle` 5.0.0 | `cratis_arc` 2.0.0 | |

Java is **not** a separate SDK: it is the Kotlin SDK used from Java. Calling it "native Java" would overstate it.

## Where the sample had to differ

- **`OrderId` and the timestamp are not in the event payload.** The order id is the event source id and the time is
  the event's occurrence time; the corpus is explicit about this. The read model exposes both as `id` and `placedAt`.
- **Go keeps its events in one package.** Go forbids import cycles and every slice both records facts and reads other
  slices' facts, so `orders/events` holds the five facts (one small file each) and every slice imports it. Every other
  language keeps the event inside its own slice.
- **Go registers each event type once, centrally** (`events.Register`); Chronicle rejects a duplicate registration.
- **Money is not a decimal everywhere.** C# and Kotlin/Java use decimal types. TypeScript, Go and Elixir use a
  cent-rounded number/float concept; for a demo that is exact for the amounts used, for production it would not be.
- **Kotlin/Java's `Money.toString()` and the `BigDecimal` scale.** `102.6` and `102.60` differ by `equals`; the code
  compares with `isSameAs`. A real application would normalise earlier.
- **A refunded order is not closed in the C#/Kotlin/Java/TypeScript/Go/Elixir decision models;** it is in the
  **Screenplay**, where the protected decision view *removes* a refunded order (a protected read must handle removal).
  The visible consequence: a second refund is refused with a generic "not found" in Screenplay, and with the specific
  "already refunded" message everywhere else.

## What cannot be tested in-process

An in-process test kit cannot reimplement Chronicle's projection engine. Where a kit does not offer it, the spec says
so and the **kernel-backed** variant runs against a real Chronicle (`docker compose up`):

| Language | In-process gap | What covers it |
| --- | --- | --- |
| Kotlin / Java | no projection or reactor scenario in the test kit | the application was driven through every command and query against a real kernel; reducer and command specs run in-process |
| TypeScript | the harness cannot project an event holding a list of lines (`UnsupportedEventSequenceOperation`), and cannot project `occurred` | `ChronicleKernelScenario` specs (`npm run test:kernel`) |
| Go | a projection is the kernel's job | `chronicletest` kernel engine (skipped without `CHRONICLE_INTEGRATION_CONNECTION_STRING`) |
| Elixir | the in-memory kernel cannot serve a *decision read*, and its projection support is limited | decision specs fold the real reducer in-process and call the real `handle/2`; read models run on a kernel |

The decision specs in Elixir therefore exercise the handler and the reducer, not Arc's `provide/2` plumbing; that part is
covered by driving the running app.

## Screenplay

- **Opaque handlers cannot be executed.** `PlaceOrder` (total = Σ unit price × quantity) and `ApplyDiscount` (10% of the
  subtotal) need arithmetic, which Screenplay mappings do not do ("mappings copy values; they do not calculate"). Those
  two handlers are fenced C#. The runner can prove everything *around* them (their refusals) but not reach the body.
  So scenarios A and B are covered on the **read side** and by their refusals, not as an executed command.
- **The order timeline reducer is in its own file (`timeline.play`)** because the runner reports a model with a reducer
  body as unsupported ("opaque transitions require a target provider"). `screenplay test shop.play` runs all 16
  specifications; `screenplay .` compiles the whole application including the timeline.
- **`file` attachments must stay inside the model root,** so the reducer and reaction carry inline C# bodies rather than
  pointing at the real source files.
- **A projection that reads `occurred` needs `given clock`** in every specification that seeds facts.
- **No Stage or Studio run was done.** The model compiles clean (0 errors, 0 warnings), exports to UI and OpenAPI, and
  has two screens with all five actions, but it has no `form`s, navigation entry or UI profile, so
  `screenplay --check all` still reports `PLAY0532`/`PLAY0537`. Part 4 in Studio is therefore *prepared*, not rehearsed:
  import `screenplay/` into Studio and add a shell.

## Known intermittent: Elixir kernel scenario F

On a heavily loaded machine the Elixir kernel-backed rebuild spec failed twice in about ten runs with
`amount_paid == 205.2` (exactly double) while every other field was correct. I could not reproduce it on demand
(six clean runs with instrumentation) and did **not** establish whether the store held a duplicate `PaymentReceived` or
the projection applied one twice. `add`/`subtract` projections are not idempotent on a redelivered event, so treat this as
an open question to settle before relying on that spec in CI; the C#, TypeScript and Go rebuild specs were stable.
The TypeScript kernel specs had a different, understood race (they read the read model once, without waiting for the
projection) and now retry until the projection catches up.

## The kernel

- **One shared kernel.** Every demo uses its own *event store* name (`TimelineDemoCSharp`, `…Kotlin`, `…Java`,
  `…TypeScript`, `…Go`, `…Elixir`), so they can share one container without touching each other. Event store names
  cannot contain a dot.
- **The development image is for demos.** `cratis/chronicle:latest-development` bundles MongoDB and development
  credentials (`chronicle-dev-client`). Not for anything else.
- **Chronicle's Workbench** is served on the same port as the kernel (`https://localhost:35000`), with a development
  certificate you have to accept. I confirmed it responds; I did not walk its screens, so the demo guide's Workbench
  steps are what the product offers, not a rehearsed click-path.

## Versions drift

The corpus documentation sometimes describes APIs newer than the published packages (for example the field-level
projection declarations for Elixir and `ProjectionSlice` for C#). The code follows the **published packages**; where the
corpus and the compiler disagreed, the compiler won. If you upgrade a package, re-run the suites.
