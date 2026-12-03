package shop.orders.placeorder

import io.cratis.arc.chronicle.chronicle
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule
import io.cratis.arc.testing.CommandScenario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import shop.Sample

class PlaceOrderTests {
    private val module = ShopArcModuleArcArtifactModule()

    /**
     * Scenario A (command side).
     * Given a customer who selected two items with valid prices, when the customer places the order,
     * then an OrderPlaced event is recorded with the order's details.
     */
    @Test
    fun `placing an order records OrderPlaced with the order's details`(): Unit = runBlocking {
        val scenario = CommandScenario(module, PlaceOrder::class.java)

        scenario.execute(PlaceOrder(Sample.orderId, Sample.customerId, Sample.lines))
            .shouldSucceed()

        val event = scenario.chronicle().shouldHaveAppendedEvent(Sample.orderId.value, OrderPlaced::class.java)
        assertEquals(Sample.customerId, event.customerId)
        assertEquals(Sample.lines, event.lines)
        assertEquals(Sample.subtotal.toString(), event.total.toString())
    }

    @Test
    fun `an order without items is rejected and nothing is recorded`(): Unit = runBlocking {
        // A @Component validator is a Spring bean, and scenarios do not start Spring: add it explicitly.
        val scenario = CommandScenario(module, PlaceOrder::class.java).addValidator(PlaceOrderValidator())

        scenario.execute(PlaceOrder(Sample.orderId, Sample.customerId, emptyList()))
            .shouldBeAuthorized()
            .shouldHaveValidation(member = "lines", message = "An order needs at least one item.")

        scenario.chronicle().shouldHaveNoAppendedEvents()
    }
}
