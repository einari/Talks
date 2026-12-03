package shop.orders.refundorder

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

/** The intent: refund a paid order, once. What was paid — after any discount — is what is returned. */
@Command
@AllowAnonymous
data class RefundOrder(@CommandKey val orderId: OrderId, val reason: String) {
    fun handle(order: OrderState?): EventsWithConcurrencyScopes {
        val state = order.placed()
        if (reason.isBlank()) throw OrderRefused("A reason is required.", "reason")
        when (state.status) {
            OrderStatus.PLACED -> throw OrderRefused("An order that has not been paid cannot be refunded.")
            OrderStatus.REFUNDED -> throw OrderRefused("The order has already been refunded.")
            else -> Unit
        }
        return state.record(OrderRefunded(state.amountDue, reason))
    }
}
