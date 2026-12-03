package shop.orders.placeorder;

import io.cratis.chronicle.events.EventType;
import java.util.List;
import shop.orders.CustomerId;
import shop.orders.Money;
import shop.orders.OrderLine;

/** The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time. */
@EventType
public record OrderPlaced(CustomerId customerId, List<OrderLine> lines, Money total) {
}
