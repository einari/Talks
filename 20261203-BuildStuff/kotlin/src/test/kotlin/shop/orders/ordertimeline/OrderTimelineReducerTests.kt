package shop.orders.ordertimeline

import io.cratis.chronicle.testing.EventScenario
import io.cratis.chronicle.testing.ReadModelScenario
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import shop.Sample

class OrderTimelineReducerTests {
    private val history = arrayOf(Sample.placed, Sample.discounted, Sample.paid, Sample.shipped, Sample.refunded)

    private suspend fun fold(): OrderTimeline =
        ReadModelScenario<OrderTimeline>(OrderTimelineReducer()).fold(Sample.orderId.value, *history)!!

    @Test
    fun `the reducer tells the whole history as a story, in order`(): Unit = runBlocking {
        val timeline = fold()

        assertEquals(listOf("Placed", "Discounted", "Paid", "Shipped", "Refunded"), timeline.entries.map { it.what })
        assertEquals("10% off, saving 11.40", timeline.entries[1].detail)
        assertEquals("102.60 — Arrived damaged", timeline.entries[4].detail)
    }

    /**
     * Scenario F: rebuilding history.
     * Given an order with a complete event history and a read model built from it, when the read model is rebuilt
     * from the events, then it matches the expected state and no event was modified.
     */
    @Test
    fun `rebuilding from the same facts gives the same story and changes no fact`(): Unit = runBlocking {
        val log = EventScenario()
        log.given(Sample.orderId.value, *history)
        val before = log.eventLog.events.map { it.content }

        val existing = fold()
        val rebuilt = fold()

        // Compare the story, not the delivery clock: in-process scenarios stamp events as they are delivered.
        assertEquals(existing.entries.map { it.what to it.detail }, rebuilt.entries.map { it.what to it.detail })
        assertEquals(before, log.eventLog.events.map { it.content })
        assertEquals(5, log.eventLog.count)
    }
}
