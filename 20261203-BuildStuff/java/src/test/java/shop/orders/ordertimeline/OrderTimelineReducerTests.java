package shop.orders.ordertimeline;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import shop.Sample;

class OrderTimelineReducerTests {
    private OrderTimeline fold(List<Sample.Recorded> history) {
        var reducer = new OrderTimelineReducer();
        OrderTimeline state = null;
        for (var fact : history) {
            var event = fact.event();
            var context = fact.context();
            if (event instanceof shop.orders.placeorder.OrderPlaced e) {
                state = reducer.placed(e, state, context);
            } else if (event instanceof shop.orders.applydiscount.DiscountApplied e) {
                state = reducer.discounted(e, state, context);
            } else if (event instanceof shop.orders.receivepayment.PaymentReceived e) {
                state = reducer.paid(e, state, context);
            } else if (event instanceof shop.orders.shiporder.OrderShipped e) {
                state = reducer.shipped(e, state, context);
            } else if (event instanceof shop.orders.refundorder.OrderRefunded e) {
                state = reducer.refunded(e, state, context);
            } else {
                throw new IllegalArgumentException("Unknown fact " + event);
            }
        }
        return state;
    }

    private List<Sample.Recorded> history() {
        return Sample.record(Sample.PLACED, Sample.DISCOUNTED, Sample.PAID, Sample.SHIPPED, Sample.REFUNDED);
    }

    @Test
    void the_reducer_tells_the_whole_history_as_a_story_in_order() {
        var timeline = fold(history());

        assertEquals(List.of("Placed", "Discounted", "Paid", "Shipped", "Refunded"), timeline.entries().stream().map(TimelineEntry::what).toList());
        assertEquals("10% off, saving 11.40", timeline.entries().get(1).detail());
        assertEquals("102.60 — Arrived damaged", timeline.entries().get(4).detail());
    }

    /**
     * Scenario F: rebuilding history.
     * Given an order with a complete event history and a read model built from it, when the read model is rebuilt
     * from the same recorded facts, then it is identical and no fact was modified.
     */
    @Test
    void rebuilding_from_the_same_facts_gives_the_same_story_and_changes_no_fact() {
        var facts = history();
        var contextsBefore = facts.stream().map(Sample.Recorded::context).toList();

        var existing = fold(facts);
        var rebuilt = fold(facts);

        assertEquals(existing, rebuilt);
        assertEquals(contextsBefore, facts.stream().map(Sample.Recorded::context).toList());
        assertEquals(5, facts.size());
    }
}
