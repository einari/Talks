package shop.orders.shiporder

import io.cratis.chronicle.events.EventType

/** The fact: the order left the warehouse. */
@EventType
data class OrderShipped(val trackingNumber: String = "")
