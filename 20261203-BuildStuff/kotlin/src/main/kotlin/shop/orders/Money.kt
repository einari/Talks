package shop.orders

import io.cratis.fundamentals.concepts.ConceptAs
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * An amount of money. One currency; the demo does not need more.
 * `BigDecimal` equality cares about scale (102.6 is not 102.60), so compare with [isSameAs].
 */
data class Money(val amount: BigDecimal = BigDecimal.ZERO) : ConceptAs<BigDecimal> {
    override fun value(): BigDecimal = amount

    operator fun plus(other: Money): Money = Money(amount.add(other.amount))
    operator fun minus(other: Money): Money = Money(amount.subtract(other.amount))
    operator fun times(quantity: Quantity): Money = Money(amount.multiply(BigDecimal(quantity.units)))

    /** Compare by value, not by scale. */
    fun isSameAs(other: Money): Boolean = amount.compareTo(other.amount) == 0

    fun isBelow(limit: BigDecimal): Boolean = amount.compareTo(limit) < 0

    /** Two decimals, the way people read money. */
    override fun toString(): String = amount.setScale(2, RoundingMode.HALF_UP).toPlainString()

    companion object {
        val ZERO = Money(BigDecimal.ZERO)

        fun of(value: String): Money = Money(BigDecimal(value))
    }
}
