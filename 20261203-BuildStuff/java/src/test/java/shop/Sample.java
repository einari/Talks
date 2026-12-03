package shop;

import io.cratis.chronicle.events.EventContext;
import io.cratis.chronicle.java.BlockingEventSequence;
import io.cratis.chronicle.testing.EventScenario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import shop.orders.CustomerId;
import shop.orders.Money;
import shop.orders.OrderId;
import shop.orders.OrderLine;
import shop.orders.OrderState;
import shop.orders.OrderStateReducer;
import shop.orders.ProductId;
import shop.orders.Quantity;
import shop.orders.applydiscount.DiscountApplied;
import shop.orders.placeorder.OrderPlaced;
import shop.orders.receivepayment.PaymentReceived;
import shop.orders.refundorder.OrderRefunded;
import shop.orders.shiporder.OrderShipped;

/**
 * The sample data every language implementation shares (see /shared/sample-data.json).
 * Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
 */
public final class Sample {
    public static final OrderId ORDER_ID = new OrderId("6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101");
    public static final CustomerId CUSTOMER_ID = new CustomerId("0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001");

    public static final OrderLine KEYBOARD = new OrderLine(new ProductId("KB-100"), "Mechanical keyboard", new Quantity(1), Money.of("89.00"));
    public static final OrderLine CABLE = new OrderLine(new ProductId("CB-200"), "USB-C cable", new Quantity(2), Money.of("12.50"));
    public static final OrderLine STICKER = new OrderLine(new ProductId("ST-300"), "Sticker", new Quantity(1), Money.of("4.00"));
    public static final List<OrderLine> LINES = List.of(KEYBOARD, CABLE);

    public static final Money SUBTOTAL = Money.of("114.00");
    public static final Money DISCOUNT = Money.of("11.40");
    public static final Money AMOUNT_DUE = Money.of("102.60");
    public static final String TRACKING_NUMBER = "TRK-0001";
    public static final String REFUND_REASON = "Arrived damaged";

    public static final OrderPlaced PLACED = new OrderPlaced(CUSTOMER_ID, LINES, SUBTOTAL);
    public static final OrderPlaced PLACED_BELOW_THRESHOLD = new OrderPlaced(CUSTOMER_ID, List.of(STICKER), Money.of("4.00"));
    public static final DiscountApplied DISCOUNTED = new DiscountApplied(new BigDecimal("10"), DISCOUNT);
    public static final PaymentReceived PAID = new PaymentReceived(AMOUNT_DUE);
    public static final OrderShipped SHIPPED = new OrderShipped(TRACKING_NUMBER);
    public static final OrderRefunded REFUNDED = new OrderRefunded(AMOUNT_DUE, REFUND_REASON);

    private Sample() {
    }

    /** An event and the context the log recorded for it. */
    public record Recorded(Object event, EventContext context) {
    }

    /** Append the events to an in-memory event log and read back what was recorded: the facts, with their real contexts. */
    public static List<Recorded> record(Object... events) {
        var scenario = new EventScenario();
        var log = new BlockingEventSequence(scenario.getEventSequence());
        for (var event : events) {
            log.append(ORDER_ID.value(), event);
        }
        var stored = scenario.getEventLog().getEvents();
        var recorded = new ArrayList<Recorded>();
        for (var index = 0; index < events.length; index++) {
            recorded.add(new Recorded(events[index], stored.get(index).getContext()));
        }
        return recorded;
    }

    /** The decision model after some history, folded by the real reducer. */
    public static OrderState stateAfter(Object... events) {
        var reducer = new OrderStateReducer();
        OrderState state = null;
        for (var fact : record(events)) {
            var event = fact.event();
            var context = fact.context();
            if (event instanceof OrderPlaced e) {
                state = reducer.placed(e, state, context);
            } else if (event instanceof DiscountApplied e) {
                state = reducer.discounted(e, state, context);
            } else if (event instanceof PaymentReceived e) {
                state = reducer.paid(e, state, context);
            } else if (event instanceof OrderShipped e) {
                state = reducer.shipped(e, state, context);
            } else if (event instanceof OrderRefunded e) {
                state = reducer.refunded(e, state, context);
            } else {
                throw new IllegalArgumentException("Unknown fact " + event);
            }
        }
        return state;
    }
}
