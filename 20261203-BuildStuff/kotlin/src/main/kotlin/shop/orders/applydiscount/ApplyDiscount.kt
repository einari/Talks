package shop.orders.applydiscount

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

/** The intent: give this order its discount. */
@Command
@AllowAnonymous
data class ApplyDiscount(@CommandKey val orderId: OrderId) {
    fun handle(order: OrderState?): EventsWithConcurrencyScopes {
        val state = order.placed()
        if (state.status != OrderStatus.PLACED) throw OrderRefused("Only an order that has not been paid can be discounted.")
        if (state.hasDiscount) throw OrderRefused("The order already has a discount.")
        if (state.subtotal.isBelow(DiscountPolicy.eligibleFrom)) {
            throw OrderRefused("Orders below ${DiscountPolicy.eligibleFrom} are not eligible for a discount.")
        }
        return state.record(DiscountApplied(DiscountPolicy.percentage, DiscountPolicy.amountFor(state.subtotal)))
    }
}
