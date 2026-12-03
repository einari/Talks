package shop.orders.ordertimeline

import io.cratis.arc.artifacts.FromServices
import io.cratis.arc.authorization.AllowAnonymous
import io.cratis.arc.queries.Path
import io.cratis.chronicle.IEventStore
import io.cratis.arc.artifacts.ReadModel as ArcReadModel
import io.cratis.chronicle.readModels.ReadModel as ChronicleReadModel

/** An order told as a story: an ordered history built by a reducer. */
@ArcReadModel
@ChronicleReadModel
@AllowAnonymous
data class OrderTimeline(val id: String = "", val entries: List<TimelineEntry> = emptyList()) {
    companion object {
        /** The query: the story of one order. */
        @JvmStatic
        @Path("/api/timelines/by-id")
        suspend fun byId(id: String, @FromServices store: IEventStore): OrderTimeline? =
            store.readModels.getInstanceByKey(OrderTimeline::class, id)
    }
}
