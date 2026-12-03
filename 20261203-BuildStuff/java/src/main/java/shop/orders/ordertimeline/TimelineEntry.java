package shop.orders.ordertimeline;

import java.time.Instant;

/** One thing that happened to an order, and when. */
public record TimelineEntry(String what, Instant at, String detail) {
}
