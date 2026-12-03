package shop.orders.applydiscount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import shop.orders.Money;

/**
 * The business rule that changes over time. Today: 10% for orders of 100 or more.
 * Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
 */
public final class DiscountPolicy {
    public static final BigDecimal ELIGIBLE_FROM = new BigDecimal("100");
    public static final BigDecimal PERCENTAGE = new BigDecimal("10");

    private DiscountPolicy() {
    }

    public static Money amountFor(Money subtotal) {
        return new Money(subtotal.value().multiply(PERCENTAGE).divide(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP));
    }
}
