# Screenplay — the same behavior, as intent

`shop.play` describes the five slices, the four views and the reaction. `timeline.play` holds the order-timeline reducer.

```bash
screenplay test shop.play               # 16 specifications, all executable
screenplay .                            # compiles the whole application (both files): 0 errors, 0 warnings
screenplay . --check all                # what a renderer would still want (forms, navigation, UI profile)
screenplay export . --format openapi --output /tmp/shop-openapi.json
screenplay export . --format ui      --output /tmp/shop-ui.json
```

Read it next to the code: `ReceivePayment` is three lines of rule (`require amount == OrderState.amountDue`,
`message "…"`, `produces PaymentReceived`). Two handlers that do arithmetic (`PlaceOrder`'s total and `ApplyDiscount`'s 10%)
are fenced C#, because Screenplay mappings copy values, they do not calculate. See
[../docs/limitations.md](../docs/limitations.md) for the rest of the honest differences.
