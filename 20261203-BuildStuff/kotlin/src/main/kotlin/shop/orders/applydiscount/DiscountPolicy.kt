package shop.orders.applydiscount

import java.math.BigDecimal
import java.math.RoundingMode
import shop.orders.Money

/**
 * The business rule that changes over time. Today: 10% for orders of 100 or more.
 * Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
 */
object DiscountPolicy {
    val eligibleFrom: BigDecimal = BigDecimal("100")
    val percentage: BigDecimal = BigDecimal("10")

    fun amountFor(subtotal: Money): Money =
        Money(subtotal.amount.multiply(percentage).divide(BigDecimal("100")).setScale(2, RoundingMode.HALF_UP))
}
