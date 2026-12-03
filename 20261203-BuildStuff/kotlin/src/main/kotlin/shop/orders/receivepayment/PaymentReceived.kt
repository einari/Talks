package shop.orders.receivepayment

import io.cratis.chronicle.events.EventType
import shop.orders.Money

/** The fact: money arrived for an order. */
@EventType
data class PaymentReceived(val amount: Money = Money.ZERO)
