package shop.orders.ordertimeline

import io.cratis.chronicle.events.EventContext
import io.cratis.chronicle.observation.Reducer
import java.time.Instant
import shop.orders.applydiscount.DiscountApplied
import shop.orders.placeorder.OrderPlaced
import shop.orders.receivepayment.PaymentReceived
import shop.orders.refundorder.OrderRefunded
import shop.orders.shiporder.OrderShipped

/**
 * A projection maps properties; a reducer folds: each event is a function from the story so far to the next story.
 * That makes it the right tool when the answer is an ordered history. The fold is pure — the order and the time
 * come from the event's context, never from the machine.
 */
@Reducer
class OrderTimelineReducer {
    fun placed(event: OrderPlaced, state: OrderTimeline?, context: EventContext): OrderTimeline =
        add(state, context, "Placed", "${event.lines.sumOf { it.quantity.units }} items, ${event.total}")

    fun discounted(event: DiscountApplied, state: OrderTimeline?, context: EventContext): OrderTimeline =
        add(state, context, "Discounted", "${event.percentage.stripTrailingZeros().toPlainString()}% off, saving ${event.amount}")

    fun paid(event: PaymentReceived, state: OrderTimeline?, context: EventContext): OrderTimeline =
        add(state, context, "Paid", "${event.amount}")

    fun shipped(event: OrderShipped, state: OrderTimeline?, context: EventContext): OrderTimeline =
        add(state, context, "Shipped", "tracking ${event.trackingNumber}")

    fun refunded(event: OrderRefunded, state: OrderTimeline?, context: EventContext): OrderTimeline =
        add(state, context, "Refunded", "${event.amount} — ${event.reason}")

    private fun add(state: OrderTimeline?, context: EventContext, what: String, detail: String): OrderTimeline =
        OrderTimeline(context.eventSourceId, (state?.entries ?: emptyList()) + TimelineEntry(what, context.occurred, detail))
}
