package shop.orders.applydiscount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cratis.arc.chronicle.ChronicleCommandScenarios;
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule;
import io.cratis.arc.testing.CommandScenario;
import io.cratis.arc.testing.java.BlockingCommandScenario;
import org.junit.jupiter.api.Test;
import shop.Sample;
import shop.orders.OrderState;

class ApplyDiscountTests {
    private final ShopArcModuleArcArtifactModule module = new ShopArcModuleArcArtifactModule();

    private CommandScenario<ApplyDiscount> scenarioFor(OrderState state) {
        return new CommandScenario<>(module, ApplyDiscount.class).withReadModelForKey(OrderState.class, Sample.ORDER_ID.value(), state);
    }

    /**
     * Scenario B (command side).
     * Given an order has been placed and is eligible, when a discount is applied,
     * then a DiscountApplied event is recorded with the percentage and the amount.
     */
    @Test
    void an_eligible_order_gets_its_discount_recorded() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ApplyDiscount(Sample.ORDER_ID)).shouldSucceed();
        }
        var event = ChronicleCommandScenarios.chronicle(configured).shouldHaveAppendedEvent(Sample.ORDER_ID.value(), DiscountApplied.class);
        assertEquals(0, event.percentage().compareTo(new java.math.BigDecimal("10")));
        assertTrue(event.amount().isSameAs(Sample.DISCOUNT));
    }

    @Test
    void an_order_below_the_threshold_is_refused() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED_BELOW_THRESHOLD));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ApplyDiscount(Sample.ORDER_ID)).shouldBeAuthorized()
                .shouldHaveValidation(null, "are not eligible for a discount", null);
        }
        ChronicleCommandScenarios.chronicle(configured).shouldHaveNoAppendedEvents();
    }

    @Test
    void history_decides_an_order_that_already_has_a_discount_is_refused() {
        var configured = scenarioFor(Sample.stateAfter(Sample.PLACED, Sample.DISCOUNTED));
        try (var scenario = new BlockingCommandScenario<>(configured)) {
            scenario.execute(new ApplyDiscount(Sample.ORDER_ID)).shouldBeAuthorized()
                .shouldHaveValidation(null, "The order already has a discount.", null);
        }
    }
}
