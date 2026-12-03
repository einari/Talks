package shop.orders;

import io.cratis.fundamentals.concepts.ConceptAs;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * An amount of money. One currency; the demo does not need more.
 * BigDecimal equality cares about scale (102.6 is not 102.60), so compare with {@link #isSameAs}.
 */
public record Money(BigDecimal value) implements ConceptAs<BigDecimal> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public static Money of(String value) {
        return new Money(new BigDecimal(value));
    }

    public Money plus(Money other) {
        return new Money(value.add(other.value));
    }

    public Money minus(Money other) {
        return new Money(value.subtract(other.value));
    }

    public Money times(Quantity quantity) {
        return new Money(value.multiply(BigDecimal.valueOf(quantity.value())));
    }

    /** Compare by value, not by scale. */
    public boolean isSameAs(Money other) {
        return value.compareTo(other.value) == 0;
    }

    public boolean isBelow(BigDecimal limit) {
        return value.compareTo(limit) < 0;
    }

    /** Two decimals, the way people read money. */
    @Override
    public String toString() {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
