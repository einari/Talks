package shop.orders;

import io.cratis.fundamentals.concepts.ConceptAs;

/** The identity of an order. It is also the event source id: every fact about one order lives on its own timeline. */
public record OrderId(String value) implements ConceptAs<String> {
}
