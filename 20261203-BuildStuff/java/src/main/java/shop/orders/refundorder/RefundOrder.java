package shop.orders.refundorder;

import io.cratis.arc.artifacts.Command;
import io.cratis.arc.artifacts.CommandKey;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes;
import java.util.Optional;
import shop.orders.Decision;
import shop.orders.OrderId;
import shop.orders.OrderRefused;
import shop.orders.OrderState;

/** The intent: refund a paid order, once. What was paid — after any discount — is what is returned. */
@Command
@AllowAnonymous
public record RefundOrder(@CommandKey OrderId orderId, String reason) {
    public EventsWithConcurrencyScopes handle(Optional<OrderState> order) {
        var state = Decision.placed(order);
        if (reason == null || reason.isBlank()) {
            throw new OrderRefused("A reason is required.", "reason");
        }
        switch (state.status()) {
            case PLACED -> throw new OrderRefused("An order that has not been paid cannot be refunded.");
            case REFUNDED -> throw new OrderRefused("The order has already been refunded.");
            default -> { }
        }
        return Decision.record(state, new OrderRefunded(state.amountDue(), reason));
    }
}
