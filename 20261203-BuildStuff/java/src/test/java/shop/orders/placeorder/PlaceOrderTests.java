package shop.orders.placeorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cratis.arc.chronicle.ChronicleCommandScenarios;
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule;
import io.cratis.arc.testing.CommandScenario;
import io.cratis.arc.testing.java.BlockingCommandScenario;
import java.util.List;
import org.junit.jupiter.api.Test;
import shop.Sample;

class PlaceOrderTests {
    private final ShopArcModuleArcArtifactModule module = new ShopArcModuleArcArtifactModule();

    /**
     * Scenario A (command side).
     * Given a customer who selected two items with valid prices, when the customer places the order,
     * then an OrderPlaced event is recorded with the order's details.
     */
    @Test
    void placing_an_order_records_order_placed_with_the_orders_details() {
        var configured = new CommandScenario<>(module, PlaceOrder.class);
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new PlaceOrder(Sample.ORDER_ID, Sample.CUSTOMER_ID, Sample.LINES)).shouldSucceed();
        }
        var event = ChronicleCommandScenarios.chronicle(configured).shouldHaveAppendedEvent(Sample.ORDER_ID.value(), OrderPlaced.class);
        assertEquals(Sample.CUSTOMER_ID, event.customerId());
        assertEquals(Sample.LINES, event.lines());
        assertTrue(event.total().isSameAs(Sample.SUBTOTAL));
    }

    @Test
    void an_order_without_items_is_rejected_and_nothing_is_recorded() {
        // A validator is a Spring bean and scenarios do not start Spring: add it explicitly.
        var configured = new CommandScenario<>(module, PlaceOrder.class)
            .addValidator(new io.cratis.arc.java.BlockingCommandValidatorAdapter<>(new PlaceOrderValidator()));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new PlaceOrder(Sample.ORDER_ID, Sample.CUSTOMER_ID, List.of())).shouldBeAuthorized()
                .shouldHaveValidation("lines", "An order needs at least one item.", null);
        }
        ChronicleCommandScenarios.chronicle(configured).shouldHaveNoAppendedEvents();
    }
}
