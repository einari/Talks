# Screenplay — the same behavior, as intent

`application.play` is the root: it imports the shared concepts, the shell and the Shop module, whose folders mirror the model
(module, feature, slice; one slice per file). [`seed.play`](seed.play) holds the seed data.

```bash
../scripts/run-screenplay.sh            # run the model in a local sandbox (needs the Cratis CLI and Docker)
screenplay test application.play        # every Given/When/Then specification, executable
screenplay .                            # compiles the whole application
screenplay . --check all                # what a renderer would still want (forms, navigation, UI profile)
screenplay export . --format openapi --output /tmp/shop-openapi.json
screenplay export . --format ui      --output /tmp/shop-ui.json
```

Install the CLI with the [Cratis CLI installation guide](https://www.cratis.io/cli/getting-started/); see the
[`cratis run` reference](https://www.cratis.io/cli/reference/run/) for its options.

Read it next to the code: `ReceivePayment` is three lines of rule (`require amount == OrderState.amountDue`,
`message "…"`, `produces PaymentReceived`). Two handlers that do arithmetic (`PlaceOrder`'s total and `ApplyDiscount`'s 10%)
are fenced C#, because Screenplay mappings copy values, they do not calculate. See
[../docs/limitations.md](../docs/limitations.md) for the rest of the honest differences.
