package shop.orders;

import io.cratis.fundamentals.concepts.ConceptAs;

/** The stock keeping unit of a product. */
public record ProductId(String value) implements ConceptAs<String> {
}
