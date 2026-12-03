package shop.orders.customeractivity

import io.cratis.arc.artifacts.FromServices
import io.cratis.arc.authorization.AllowAnonymous
import io.cratis.arc.queries.Path
import io.cratis.chronicle.IEventStore
import java.math.BigDecimal
import java.time.Instant
import io.cratis.arc.artifacts.ReadModel as ArcReadModel
import io.cratis.chronicle.readModels.ReadModel as ChronicleReadModel

/** A different view of the same facts: one row per customer instead of one per order. */
@ArcReadModel
@ChronicleReadModel
@AllowAnonymous
data class CustomerActivity(
    val id: String = "",
    val ordersPlaced: Int = 0,
    val totalOrdered: BigDecimal = BigDecimal.ZERO,
    val lastOrderAt: Instant? = null
) {
    companion object {
        /** The query: how active is this customer? */
        @JvmStatic
        @Path("/api/customers/by-id")
        suspend fun byId(id: String, @FromServices store: IEventStore): CustomerActivity? =
            store.readModels.getInstanceByKey(CustomerActivity::class, id)

        /** The query: every customer, biggest spenders first. */
        @JvmStatic
        @Path("/api/customers")
        suspend fun all(@FromServices store: IEventStore): List<CustomerActivity> =
            store.readModels.getInstances(CustomerActivity::class).sortedByDescending { it.totalOrdered }
    }
}
