package shop.orders.receivepayment;

import io.cratis.arc.artifacts.Command;
import io.cratis.arc.artifacts.CommandKey;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.chronicle.EventsWithConcurrencyScopes;
import java.util.Optional;
import shop.orders.Decision;
import shop.orders.Money;
import shop.orders.OrderId;
import shop.orders.OrderRefused;
import shop.orders.OrderState;
import shop.orders.OrderStatus;

/** The intent: the customer paid. The demo only accepts the exact outstanding amount. */
@Command
@AllowAnonymous
public record ReceivePayment(@CommandKey OrderId orderId, Money amount) {
    public EventsWithConcurrencyScopes handle(Optional<OrderState> order) {
        var state = Decision.placed(order);
        if (state.status() != OrderStatus.PLACED) {
            throw new OrderRefused("The order has already been paid.");
        }
        if (!amount.isSameAs(state.amountDue())) {
            throw new OrderRefused("Payment must be exactly the outstanding amount, " + state.amountDue() + ".", "amount");
        }
        return Decision.record(state, new PaymentReceived(amount));
    }
}
