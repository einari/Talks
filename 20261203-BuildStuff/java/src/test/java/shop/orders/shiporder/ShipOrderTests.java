package shop.orders.shiporder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cratis.arc.chronicle.ChronicleCommandScenarios;
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule;
import io.cratis.arc.testing.CommandScenario;
import io.cratis.arc.testing.java.BlockingCommandScenario;
import org.junit.jupiter.api.Test;
import shop.Sample;
import shop.orders.OrderState;

class ShipOrderTests {
    private final ShopArcModuleArcArtifactModule module = new ShopArcModuleArcArtifactModule();

    private CommandScenario<ShipOrder> scenarioFor(OrderState state) {
        return new CommandScenario<>(module, ShipOrder.class).withReadModelForKey(OrderState.class, Sample.ORDER_ID.value(), state);
    }

    /**
     * Scenario D (command side).
     * Given an order has been paid, when the order is shipped, then an OrderShipped event is recorded.
     */
    @Test
    void shipping_a_paid_order_records_order_shipped() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED, Sample.PAID));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ShipOrder(Sample.ORDER_ID, Sample.TRACKING_NUMBER)).shouldSucceed();
        }
        var event = ChronicleCommandScenarios.chronicle(configured).shouldHaveAppendedEvent(Sample.ORDER_ID.value(), OrderShipped.class);
        assertEquals(Sample.TRACKING_NUMBER, event.trackingNumber());
    }

    @Test
    void an_order_that_has_not_been_paid_cannot_ship() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ShipOrder(Sample.ORDER_ID, Sample.TRACKING_NUMBER)).shouldBeAuthorized()
                .shouldHaveValidation(null, "An order must be paid before it is shipped.", null);
        }
        ChronicleCommandScenarios.chronicle(configured).shouldHaveNoAppendedEvents();
    }
}
