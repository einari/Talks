package shop.orders.receivepayment

import io.cratis.arc.chronicle.chronicle
import io.cratis.arc.generated.ShopArcModuleArcArtifactModule
import io.cratis.arc.testing.CommandScenario
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import shop.Sample
import shop.orders.OrderState

class ReceivePaymentTests {
    private val module = ShopArcModuleArcArtifactModule()

    private fun scenarioFor(state: OrderState) = CommandScenario(module, ReceivePayment::class.java)
        .withReadModelForKey(OrderState::class.java, Sample.orderId.value, state)

    /**
     * Scenario C (command side).
     * Given an order has been placed with an outstanding amount (after its discount), when payment is received,
     * then a PaymentReceived event is recorded.
     */
    @Test
    fun `paying the outstanding amount records PaymentReceived`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted))

        scenario.execute(ReceivePayment(Sample.orderId, Sample.amountDue)).shouldSucceed()

        val event = scenario.chronicle().shouldHaveAppendedEvent(Sample.orderId.value, PaymentReceived::class.java)
        assertTrue(event.amount.isSameAs(Sample.amountDue))
    }

    @Test
    fun `the discount is part of the history so paying the undiscounted total is refused`(): Unit = runBlocking {
        val scenario = scenarioFor(Sample.stateAfter(Sample.placed, Sample.discounted))

        scenario.execute(ReceivePayment(Sample.orderId, Sample.subtotal))
            .shouldBeAuthorized()
            .shouldHaveValidation(member = "amount", message = "Payment must be exactly the outstanding amount, 102.60.")

        scenario.chronicle().shouldHaveNoAppendedEvents()
    }
}
