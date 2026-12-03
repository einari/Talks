package shop.orders.receivepayment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cratis.arc.chronicle.ChronicleCommandScenarios;
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule;
import io.cratis.arc.testing.CommandScenario;
import io.cratis.arc.testing.java.BlockingCommandScenario;
import org.junit.jupiter.api.Test;
import shop.Sample;
import shop.orders.OrderState;

class ReceivePaymentTests {
    private final ShopArcModuleArcArtifactModule module = new ShopArcModuleArcArtifactModule();

    private CommandScenario<ReceivePayment> scenarioFor(OrderState state) {
        return new CommandScenario<>(module, ReceivePayment.class).withReadModelForKey(OrderState.class, Sample.ORDER_ID.value(), state);
    }

    /**
     * Scenario C (command side).
     * Given an order has been placed with an outstanding amount (after its discount), when payment is received,
     * then a PaymentReceived event is recorded.
     */
    @Test
    void paying_the_outstanding_amount_records_payment_received() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ReceivePayment(Sample.ORDER_ID, Sample.AMOUNT_DUE)).shouldSucceed();
        }
        var event = ChronicleCommandScenarios.chronicle(configured).shouldHaveAppendedEvent(Sample.ORDER_ID.value(), PaymentReceived.class);
        assertTrue(event.amount().isSameAs(Sample.AMOUNT_DUE));
    }

    @Test
    void the_discount_is_part_of_the_history_so_paying_the_undiscounted_total_is_refused() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ReceivePayment(Sample.ORDER_ID, Sample.SUBTOTAL)).shouldBeAuthorized()
                .shouldHaveValidation("amount", "Payment must be exactly the outstanding amount, 102.60.", null);
        }
        ChronicleCommandScenarios.chronicle(configured).shouldHaveNoAppendedEvents();
    }
}
