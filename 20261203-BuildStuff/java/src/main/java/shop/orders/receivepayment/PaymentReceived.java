package shop.orders.receivepayment;

import io.cratis.chronicle.events.EventType;
import shop.orders.Money;

/** The fact: money arrived for an order. */
@EventType
public record PaymentReceived(Money amount) {
}
