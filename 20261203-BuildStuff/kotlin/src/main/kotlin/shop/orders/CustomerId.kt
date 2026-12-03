package shop.orders

import io.cratis.fundamentals.concepts.ConceptAs

/** The customer who placed the order. */
data class CustomerId(val value: String = "") : ConceptAs<String> {
    override fun value(): String = value
}
