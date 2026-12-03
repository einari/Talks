package shop.orders

import io.cratis.fundamentals.concepts.ConceptAs

/** How many units of a product are ordered. */
data class Quantity(val units: Int = 0) : ConceptAs<Int> {
    override fun value(): Int = units
}
