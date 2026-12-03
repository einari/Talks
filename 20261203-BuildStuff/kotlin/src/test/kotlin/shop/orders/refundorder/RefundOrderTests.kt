package shop.orders.refundorder

import io.cratis.arc.chronicle.chronicle
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule
import io.cratis.arc.testing.CommandScenario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import shop.Sample
import shop.orders.OrderState

class RefundOrderTests {
    private val module = ShopArcModuleArcArtifactModule()

    private fun scenarioFor(state: OrderState) = CommandScenario(module, RefundOrder::class.java)
        .withReadModelForKey(OrderState::class.java, Sample.orderId.value, state)

    /**
     * Scenario E (command side).
     * Given an order has been paid and not refunded, when a refund is issued,
     * then an OrderRefunded event is recorded for the amount that was paid.
     */
    @Test
    fun `refunding a paid order records OrderRefunded for what was paid`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted, Sample.paid))

        scenario.execute(RefundOrder(Sample.orderId, Sample.refundReason)).shouldSucceed()

        val event = scenario.chronicle().shouldHaveAppendedEvent(Sample.orderId.value, OrderRefunded::class.java)
        assertTrue(event.amount.isSameAs(Sample.amountDue))
        assertEquals(Sample.refundReason, event.reason)
    }

    @Test
    fun `an order cannot be refunded twice`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted, Sample.paid, Sample.refunded))

        scenario.execute(RefundOrder(Sample.orderId, Sample.refundReason))
            .shouldBeAuthorized()
            .shouldHaveValidation(message = "The order has already been refunded.")

        scenario.chronicle().shouldHaveNoAppendedEvents()
    }
}
