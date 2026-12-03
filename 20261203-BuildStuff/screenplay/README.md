# Screenplay — the same behavior, as intent

`application.play` is the root: it imports the shared concepts, the shell and the Shop module, whose folders mirror the model
(module, feature, slice; one slice per file). [`seed.play`](seed.play) holds the seed data.

```bash
cratis run                              # run the model in a local sandbox (needs the Cratis CLI and Docker)
screenplay test application.play        # every Given/When/Then specification, executable
screenplay .                            # compiles the whole application
screenplay . --check all                # what a renderer would still want (forms, navigation, UI profile)
screenplay export . --format openapi --output /tmp/shop-openapi.json
screenplay export . --format ui      --output /tmp/shop-ui.json
```

Install the CLI with the [Cratis CLI installation guide](https://www.cratis.io/cli/getting-started/); see the
[`cratis run` reference](https://www.cratis.io/cli/reference/run/) for its options.

## Render it to code

The model is not only runnable, it can be **rendered** into a real application with `cratis render`. Two scripts do it, each
into a `Generated` folder in this directory (git-ignored: render again to recreate it):

| Script | Target | Output | Then |
| --- | --- | --- | --- |
| [`../scripts/render-cratis.sh`](../scripts/render-cratis.sh) | **Cratis**: C# on Arc + Chronicle | `Generated/Cratis` | `cd Generated/Cratis && dotnet run` (see its `README.md`) |
| [`../scripts/render-axon.sh`](../scripts/render-axon.sh) | **Axon**: a Java application (experimental) | `Generated/Axon` | `cd Generated/Axon && ./mvnw spring-boot:run` (JDK 25+) |

```bash
scripts/render-cratis.sh            # from the repository root
scripts/render-axon.sh
scripts/render-cratis.sh --check    # only report what a render would change; writes nothing
```

Both render the application as `Shop`, and pass any extra option on to `cratis render` (see the
[`cratis render` reference](https://www.cratis.io/cli/reference/)). The Axon target is experimental: the render prints warnings
and writes an `UNSUPPORTED.md` into `Generated/Axon` listing what is not implemented, so read it before trusting the result.
Never edit the generated code: change the `.play` files and render again.

Read it next to the code: `ReceivePayment` is three lines of rule (`require amount == OrderState.amountDue`,
`message "…"`, `produces PaymentReceived`). Two handlers that do arithmetic (`PlaceOrder`'s total and `ApplyDiscount`'s 10%)
are fenced C#, because Screenplay mappings copy values, they do not calculate. See
[../docs/limitations.md](../docs/limitations.md) for the rest of the honest differences.
