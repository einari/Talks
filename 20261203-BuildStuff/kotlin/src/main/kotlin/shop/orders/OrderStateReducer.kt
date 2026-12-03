package shop.orders

import io.cratis.chronicle.events.EventContext
import io.cratis.chronicle.observation.Reducer
import shop.orders.applydiscount.DiscountApplied
import shop.orders.placeorder.OrderPlaced
import shop.orders.receivepayment.PaymentReceived
import shop.orders.refundorder.OrderRefunded
import shop.orders.shiporder.OrderShipped

/** Folds an order's facts into the [OrderState] that commands decide on. */
@Reducer
class OrderStateReducer {
    fun placed(event: OrderPlaced, state: OrderState?, context: EventContext): OrderState =
        OrderState(context.eventSourceId, OrderStatus.PLACED, event.total, false, event.total, context.sequenceNumber)

    fun discounted(event: DiscountApplied, state: OrderState?, context: EventContext): OrderState =
        (state ?: OrderState(id = context.eventSourceId)).let {
            it.copy(hasDiscount = true, amountDue = it.amountDue - event.amount, lastSequenceNumber = context.sequenceNumber)
        }

    fun paid(event: PaymentReceived, state: OrderState?, context: EventContext): OrderState =
        (state ?: OrderState(id = context.eventSourceId)).copy(status = OrderStatus.PAID, lastSequenceNumber = context.sequenceNumber)

    fun shipped(event: OrderShipped, state: OrderState?, context: EventContext): OrderState =
        (state ?: OrderState(id = context.eventSourceId)).copy(status = OrderStatus.SHIPPED, lastSequenceNumber = context.sequenceNumber)

    fun refunded(event: OrderRefunded, state: OrderState?, context: EventContext): OrderState =
        (state ?: OrderState(id = context.eventSourceId)).copy(status = OrderStatus.REFUNDED, lastSequenceNumber = context.sequenceNumber)
}
