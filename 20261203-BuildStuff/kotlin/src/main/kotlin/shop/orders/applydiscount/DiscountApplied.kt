package shop.orders.applydiscount

import io.cratis.chronicle.events.EventType
import shop.orders.Money
import java.math.BigDecimal

/** The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it. */
@EventType
data class DiscountApplied(val percentage: BigDecimal = BigDecimal.ZERO, val amount: Money = Money.ZERO)
