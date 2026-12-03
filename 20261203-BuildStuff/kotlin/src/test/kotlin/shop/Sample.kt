package shop

import io.cratis.chronicle.testing.ReadModelScenario
import java.math.BigDecimal
import kotlinx.coroutines.runBlocking
import shop.orders.CustomerId
import shop.orders.Money
import shop.orders.OrderId
import shop.orders.OrderLine
import shop.orders.OrderState
import shop.orders.OrderStateReducer
import shop.orders.ProductId
import shop.orders.Quantity
import shop.orders.applydiscount.DiscountApplied
import shop.orders.placeorder.OrderPlaced
import shop.orders.receivepayment.PaymentReceived
import shop.orders.refundorder.OrderRefunded
import shop.orders.shiporder.OrderShipped

/**
 * The sample data every language implementation shares (see /shared/sample-data.json).
 * Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
 */
object Sample {
    val orderId = OrderId("6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101")
    val customerId = CustomerId("0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001")

    val keyboard = OrderLine(ProductId("KB-100"), "Mechanical keyboard", Quantity(1), Money.of("89.00"))
    val cable = OrderLine(ProductId("CB-200"), "USB-C cable", Quantity(2), Money.of("12.50"))
    val sticker = OrderLine(ProductId("ST-300"), "Sticker", Quantity(1), Money.of("4.00"))
    val lines = listOf(keyboard, cable)

    val subtotal = Money.of("114.00")
    val discount = Money.of("11.40")
    val amountDue = Money.of("102.60")
    const val trackingNumber = "TRK-0001"
    const val refundReason = "Arrived damaged"

    val placed = OrderPlaced(customerId, lines, subtotal)
    val placedBelowThreshold = OrderPlaced(customerId, listOf(sticker), Money.of("4.00"))
    val discounted = DiscountApplied(BigDecimal("10"), discount)
    val paid = PaymentReceived(amountDue)
    val shipped = OrderShipped(trackingNumber)
    val refunded = OrderRefunded(amountDue, refundReason)

    /** The decision model after some history, folded by the real reducer. */
    fun stateAfter(vararg events: Any): OrderState = runBlocking {
        ReadModelScenario<OrderState>(OrderStateReducer()).fold(orderId.value, *events)
    }!!
}
