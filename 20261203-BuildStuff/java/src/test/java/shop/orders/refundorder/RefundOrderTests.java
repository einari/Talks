package shop.orders.refundorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cratis.arc.chronicle.ChronicleCommandScenarios;
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule;
import io.cratis.arc.testing.CommandScenario;
import io.cratis.arc.testing.java.BlockingCommandScenario;
import org.junit.jupiter.api.Test;
import shop.Sample;
import shop.orders.OrderState;

class RefundOrderTests {
    private final ShopArcModuleArcArtifactModule module = new ShopArcModuleArcArtifactModule();

    private CommandScenario<RefundOrder> scenarioFor(OrderState state) {
        return new CommandScenario<>(module, RefundOrder.class).withReadModelForKey(OrderState.class, Sample.ORDER_ID.value(), state);
    }

    /**
     * Scenario E (command side).
     * Given an order has been paid and not refunded, when a refund is issued,
     * then an OrderRefunded event is recorded for the amount that was paid.
     */
    @Test
    void refunding_a_paid_order_records_order_refunded_for_what_was_paid() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED, Sample.PAID));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new RefundOrder(Sample.ORDER_ID, Sample.REFUND_REASON)).shouldSucceed();
        }
        var event = ChronicleCommandScenarios.chronicle(configured).shouldHaveAppendedEvent(Sample.ORDER_ID.value(), OrderRefunded.class);
        assertTrue(event.amount().isSameAs(Sample.AMOUNT_DUE));
        assertEquals(Sample.REFUND_REASON, event.reason());
    }

    @Test
    void an_order_cannot_be_refunded_twice() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED, Sample.PAID, Sample.REFUNDED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new RefundOrder(Sample.ORDER_ID, Sample.REFUND_REASON)).shouldBeAuthorized()
                .shouldHaveValidation(null, "The order has already been refunded.", null);
        }
        ChronicleCommandScenarios.chronicle(configured).shouldHaveNoAppendedEvents();
    }
}
