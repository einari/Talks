package shop.orders.placeorder

import io.cratis.chronicle.events.EventType
import shop.orders.CustomerId
import shop.orders.Money
import shop.orders.OrderLine

/** The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time. */
@EventType
data class OrderPlaced(
    val customerId: CustomerId = CustomerId(),
    val lines: List<OrderLine> = emptyList(),
    val total: Money = Money.ZERO
)
