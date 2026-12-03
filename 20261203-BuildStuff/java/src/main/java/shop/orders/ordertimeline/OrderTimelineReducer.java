package shop.orders.ordertimeline;

import io.cratis.chronicle.events.EventContext;
import io.cratis.chronicle.observation.Reducer;
import java.util.ArrayList;
import shop.orders.applydiscount.DiscountApplied;
import shop.orders.placeorder.OrderPlaced;
import shop.orders.receivepayment.PaymentReceived;
import shop.orders.refundorder.OrderRefunded;
import shop.orders.shiporder.OrderShipped;

/**
 * A projection maps properties; a reducer folds: each event is a function from the story so far to the next story.
 * That makes it the right tool when the answer is an ordered history. The fold is pure — the order and the time
 * come from the event's context, never from the machine.
 */
@Reducer
public final class OrderTimelineReducer {
    public OrderTimeline placed(OrderPlaced event, OrderTimeline state, EventContext context) {
        var items = event.lines().stream().mapToInt(line -> line.quantity().value()).sum();
        return add(state, context, "Placed", items + " items, " + event.total());
    }

    public OrderTimeline discounted(DiscountApplied event, OrderTimeline state, EventContext context) {
        return add(state, context, "Discounted", event.percentage().stripTrailingZeros().toPlainString() + "% off, saving " + event.amount());
    }

    public OrderTimeline paid(PaymentReceived event, OrderTimeline state, EventContext context) {
        return add(state, context, "Paid", event.amount().toString());
    }

    public OrderTimeline shipped(OrderShipped event, OrderTimeline state, EventContext context) {
        return add(state, context, "Shipped", "tracking " + event.trackingNumber());
    }

    public OrderTimeline refunded(OrderRefunded event, OrderTimeline state, EventContext context) {
        return add(state, context, "Refunded", event.amount() + " — " + event.reason());
    }

    private static OrderTimeline add(OrderTimeline state, EventContext context, String what, String detail) {
        var entries = new ArrayList<TimelineEntry>(state == null ? java.util.List.of() : state.entries());
        entries.add(new TimelineEntry(what, context.getOccurred(), detail));
        return new OrderTimeline(context.getEventSourceId(), java.util.List.copyOf(entries));
    }
}
