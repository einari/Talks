package shop.orders.shiporder;

import io.cratis.chronicle.events.EventType;

/** The fact: the order left the warehouse. */
@EventType
public record OrderShipped(String trackingNumber) {
}
