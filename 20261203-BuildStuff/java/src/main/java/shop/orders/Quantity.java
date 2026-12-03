package shop.orders;

import io.cratis.fundamentals.concepts.ConceptAs;

/** How many units of a product are ordered. */
public record Quantity(Integer value) implements ConceptAs<Integer> {
}
