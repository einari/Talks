package shop.orders;

import io.cratis.fundamentals.concepts.ConceptAs;

/** The customer who placed the order. */
public record CustomerId(String value) implements ConceptAs<String> {
}
