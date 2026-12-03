package shop.orders

import io.cratis.fundamentals.concepts.ConceptAs

/** The stock keeping unit of a product. */
data class ProductId(val value: String = "") : ConceptAs<String> {
    override fun value(): String = value
}
