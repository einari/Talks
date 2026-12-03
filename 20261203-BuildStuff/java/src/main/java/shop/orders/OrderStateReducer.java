package shop.orders;

import io.cratis.chronicle.events.EventContext;
import io.cratis.chronicle.observation.Reducer;
import shop.orders.applydiscount.DiscountApplied;
import shop.orders.placeorder.OrderPlaced;
import shop.orders.receivepayment.PaymentReceived;
import shop.orders.refundorder.OrderRefunded;
import shop.orders.shiporder.OrderShipped;

/** Folds an order's facts into the {@link OrderState} that commands decide on. */
@Reducer
public final class OrderStateReducer {
    public OrderState placed(OrderPlaced event, OrderState state, EventContext context) {
        return new OrderState(context.getEventSourceId(), OrderStatus.PLACED, event.total(), false, event.total(), context.getSequenceNumber());
    }

    public OrderState discounted(DiscountApplied event, OrderState state, EventContext context) {
        return new OrderState(state.id(), state.status(), state.subtotal(), true, state.amountDue().minus(event.amount()), context.getSequenceNumber());
    }

    public OrderState paid(PaymentReceived event, OrderState state, EventContext context) {
        return moveTo(state, OrderStatus.PAID, context);
    }

    public OrderState shipped(OrderShipped event, OrderState state, EventContext context) {
        return moveTo(state, OrderStatus.SHIPPED, context);
    }

    public OrderState refunded(OrderRefunded event, OrderState state, EventContext context) {
        return moveTo(state, OrderStatus.REFUNDED, context);
    }

    private static OrderState moveTo(OrderState state, OrderStatus status, EventContext context) {
        return new OrderState(state.id(), status, state.subtotal(), state.hasDiscount(), state.amountDue(), context.getSequenceNumber());
    }
}
