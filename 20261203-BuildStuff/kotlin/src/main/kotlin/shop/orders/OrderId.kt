package shop.orders

import io.cratis.fundamentals.concepts.ConceptAs

/** The identity of an order. It is also the event source id: every fact about one order lives on its own timeline. */
data class OrderId(val value: String = "") : ConceptAs<String> {
    override fun value(): String = value
}
