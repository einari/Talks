package shop.orders.applydiscount

import io.cratis.arc.chronicle.chronicle
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule
import io.cratis.arc.testing.CommandScenario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import shop.Sample
import shop.orders.OrderState

class ApplyDiscountTests {
    private val module = ShopArcModuleArcArtifactModule()

    private fun scenarioFor(state: OrderState) = CommandScenario(module, ApplyDiscount::class.java)
        .withReadModelForKey(OrderState::class.java, Sample.orderId.value, state)

    /**
     * Scenario B (command side).
     * Given an order has been placed and is eligible, when a discount is applied,
     * then a DiscountApplied event is recorded with the percentage and the amount.
     */
    @Test
    fun `an eligible order gets its discount recorded`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed))

        scenario.execute(ApplyDiscount(Sample.orderId)).shouldSucceed()

        val event = scenario.chronicle().shouldHaveAppendedEvent(Sample.orderId.value, DiscountApplied::class.java)
        assertEquals(0, event.percentage.compareTo(java.math.BigDecimal("10")))
        assertTrue(event.amount.isSameAs(Sample.discount))
    }

    @Test
    fun `an order below the threshold is refused`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placedBelowThreshold))

        scenario.execute(ApplyDiscount(Sample.orderId))
            .shouldBeAuthorized()
            .shouldHaveValidation(message = "are not eligible for a discount")

        scenario.chronicle().shouldHaveNoAppendedEvents()
    }

    @Test
    fun `history decides - an order that already has a discount is refused`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted))

        scenario.execute(ApplyDiscount(Sample.orderId))
            .shouldBeAuthorized()
            .shouldHaveValidation(message = "The order already has a discount.")
    }
}
