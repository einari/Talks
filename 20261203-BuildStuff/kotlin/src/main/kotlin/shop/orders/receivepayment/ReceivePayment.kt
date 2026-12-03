package shop.orders.receivepayment

import io.cratis.arc.artifacts.Command
import io.cratis.arc.artifacts.CommandKey
import io.cratis.arc.authorization.AllowAnonymous
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes
import shop.orders.Money
import shop.orders.OrderId
import shop.orders.OrderRefused
import shop.orders.OrderState
import shop.orders.OrderStatus
import shop.orders.placed
import shop.orders.record

/** The intent: the customer paid. The demo only accepts the exact outstanding amount. */
@Command
@AllowAnonymous
data class ReceivePayment(@CommandKey val orderId: OrderId, val amount: Money) {
    fun handle(order: OrderState?): EventsWithConcurrencyScopes {
        val state = order.placed()
        if (state.status != OrderStatus.PLACED) throw OrderRefused("The order has already been paid.")
        if (!amount.isSameAs(state.amountDue)) {
            throw OrderRefused("Payment must be exactly the outstanding amount, ${state.amountDue}.", "amount")
        }
        return state.record(PaymentReceived(amount))
    }
}
