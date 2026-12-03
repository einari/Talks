package shop.orders.shiporder

import io.cratis.arc.artifacts.Command
import io.cratis.arc.artifacts.CommandKey
import io.cratis.arc.authorization.AllowAnonymous
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes
import shop.orders.OrderId
import shop.orders.OrderRefused
import shop.orders.OrderState
import shop.orders.OrderStatus
import shop.orders.placed
import shop.orders.record

/** The intent: ship a paid order. */
@Command
@AllowAnonymous
data class ShipOrder(@CommandKey val orderId: OrderId, val trackingNumber: String) {
    fun handle(order: OrderState?): EventsWithConcurrencyScopes {
        val state = order.placed()
        if (trackingNumber.isBlank()) throw OrderRefused("A tracking number is required.", "trackingNumber")
        when (state.status) {
            OrderStatus.PLACED -> throw OrderRefused("An order must be paid before it is shipped.")
            OrderStatus.SHIPPED -> throw OrderRefused("The order has already been shipped.")
            OrderStatus.REFUNDED -> throw OrderRefused("A refunded order cannot be shipped.")
            else -> Unit
        }
        return state.record(OrderShipped(trackingNumber))
    }
}
