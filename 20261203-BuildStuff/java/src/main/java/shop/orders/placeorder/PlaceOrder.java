package shop.orders.placeorder;

import io.cratis.arc.artifacts.Command;
import io.cratis.arc.artifacts.CommandKey;
import io.cratis.arc.authorization.AllowAnonymous;
import java.util.List;
import shop.orders.CustomerId;
import shop.orders.Money;
import shop.orders.OrderId;
import shop.orders.OrderLine;

/** The intent: a customer wants to place an order. */
@Command
@AllowAnonymous
public record PlaceOrder(@CommandKey OrderId orderId, CustomerId customerId, List<OrderLine> lines) {
    /** The handler: decide what happened. Returning the event is all it takes to record it. */
    public OrderPlaced handle() {
        var total = lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::plus);
        return new OrderPlaced(customerId, lines, total);
    }
}
