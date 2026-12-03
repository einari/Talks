package shop.orders.shiporder

import io.cratis.arc.chronicle.chronicle
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule
import io.cratis.arc.testing.CommandScenario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import shop.Sample
import shop.orders.OrderState

class ShipOrderTests {
    private val module = ShopArcModuleArcArtifactModule()

    private fun scenarioFor(state: OrderState) = CommandScenario(module, ShipOrder::class.java)
        .withReadModelForKey(OrderState::class.java, Sample.orderId.value, state)

    /**
     * Scenario D (command side).
     * Given an order has been paid, when the order is shipped, then an OrderShipped event is recorded.
     */
    @Test
    fun `shipping a paid order records OrderShipped`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted, Sample.paid))

        scenario.execute(ShipOrder(Sample.orderId, Sample.trackingNumber)).shouldSucceed()

        val event = scenario.chronicle().shouldHaveAppendedEvent(Sample.orderId.value, OrderShipped::class.java)
        assertEquals(Sample.trackingNumber, event.trackingNumber)
    }

    @Test
    fun `an order that has not been paid cannot ship`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed))

        scenario.execute(ShipOrder(Sample.orderId, Sample.trackingNumber))
            .shouldBeAuthorized()
            .shouldHaveValidation(message = "An order must be paid before it is shipped.")

        scenario.chronicle().shouldHaveNoAppendedEvents()
    }
}
