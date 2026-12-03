package shop.orders

import io.cratis.arc.chronicle.EventsWithConcurrencyScopes

/** The order must exist: a decision needs history to decide on. */
fun OrderState?.placed(): OrderState =
    this?.takeIf { it.status != OrderStatus.NOT_PLACED } ?: throw OrderRefused("The order does not exist.")

/** Record [event] for this order, but only if nothing else has been recorded for it since the state was read. */
fun OrderState.record(event: Any): EventsWithConcurrencyScopes =
    EventsWithConcurrencyScopes.builder()
        .event(id, event)
        .expectedSequenceNumber(id, lastSequenceNumber)
        .build()
