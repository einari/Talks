package shop.orders.placeorder

import io.cratis.arc.artifacts.Command
import io.cratis.arc.artifacts.CommandKey
import io.cratis.arc.authorization.AllowAnonymous
import shop.orders.CustomerId
import shop.orders.Money
import shop.orders.OrderId
import shop.orders.OrderLine

/** The intent: a customer wants to place an order. */
@Command
@AllowAnonymous
data class PlaceOrder(
    @CommandKey val orderId: OrderId,
    val customerId: CustomerId,
    val lines: List<OrderLine>
) {
    /** The handler: decide what happened. Returning the event is all it takes to record it. */
    fun handle(): OrderPlaced = OrderPlaced(customerId, lines, lines.fold(Money.ZERO) { total, line -> total + line.lineTotal() })
}
