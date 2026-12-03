package shop.orders.refundorder

import io.cratis.chronicle.events.EventType
import shop.orders.Money

/** The fact: the money paid for an order went back to the customer. */
@EventType
data class OrderRefunded(val amount: Money = Money.ZERO, val reason: String = "")
