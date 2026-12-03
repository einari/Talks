package shop.orders.ordertimeline

import java.time.Instant

/** One thing that happened to an order, and when. */
data class TimelineEntry(val what: String = "", val at: Instant? = null, val detail: String = "")
