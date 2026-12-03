package shop.orders.applydiscount;

import io.cratis.chronicle.events.EventType;
import java.math.BigDecimal;
import shop.orders.Money;

/** The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it. */
@EventType
public record DiscountApplied(BigDecimal percentage, Money amount) {
}
