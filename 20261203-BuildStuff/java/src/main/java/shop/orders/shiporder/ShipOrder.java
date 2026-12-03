package shop.orders.shiporder;

import io.cratis.arc.artifacts.Command;
import io.cratis.arc.artifacts.CommandKey;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes;
import java.util.Optional;
import shop.orders.Decision;
import shop.orders.OrderId;
import shop.orders.OrderRefused;
import shop.orders.OrderState;

/** The intent: ship a paid order. */
@Command
@AllowAnonymous
public record ShipOrder(@CommandKey OrderId orderId, String trackingNumber) {
    public EventsWithConcurrencyScopes handle(Optional<OrderState> order) {
        var state = Decision.placed(order);
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new OrderRefused("A tracking number is required.", "trackingNumber");
        }
        switch (state.status()) {
            case PLACED -> throw new OrderRefused("An order must be paid before it is shipped.");
            case SHIPPED -> throw new OrderRefused("The order has already been shipped.");
            case REFUNDED -> throw new OrderRefused("A refunded order cannot be shipped.");
            default -> { }
        }
        return Decision.record(state, new OrderShipped(trackingNumber));
    }
}
