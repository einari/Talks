package shop.orders.applydiscount;

import io.cratis.arc.artifacts.Command;
import io.cratis.arc.artifacts.CommandKey;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes;
import java.util.Optional;
import shop.orders.Decision;
import shop.orders.OrderId;
import shop.orders.OrderRefused;
import shop.orders.OrderState;
import shop.orders.OrderStatus;

/** The intent: give this order its discount. */
@Command
@AllowAnonymous
public record ApplyDiscount(@CommandKey OrderId orderId) {
    public EventsWithConcurrencyScopes handle(Optional<OrderState> order) {
        var state = Decision.placed(order);
        if (state.status() != OrderStatus.PLACED) {
            throw new OrderRefused("Only an order that has not been paid can be discounted.");
        }
        if (state.hasDiscount()) {
            throw new OrderRefused("The order already has a discount.");
        }
        if (state.subtotal().isBelow(DiscountPolicy.ELIGIBLE_FROM)) {
            throw new OrderRefused("Orders below " + DiscountPolicy.ELIGIBLE_FROM + " are not eligible for a discount.");
        }
        return Decision.record(state, new DiscountApplied(DiscountPolicy.PERCENTAGE, DiscountPolicy.amountFor(state.subtotal())));
    }
}
