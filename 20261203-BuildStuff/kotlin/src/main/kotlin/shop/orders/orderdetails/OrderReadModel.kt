package shop.orders.orderdetails

import io.cratis.arc.artifacts.FromServices
import io.cratis.arc.authorization.AllowAnonymous
import io.cratis.arc.queries.Path
import io.cratis.chronicle.IEventStore
import io.cratis.chronicle.projections.AddFrom
import io.cratis.chronicle.projections.FromEvent
import io.cratis.chronicle.projections.SetFrom
import io.cratis.chronicle.projections.SetFromContext
import io.cratis.chronicle.projections.SetValue
import io.cratis.chronicle.projections.SubtractFrom
import java.math.BigDecimal
import java.time.Instant
import shop.orders.CustomerId
import shop.orders.OrderLine
import shop.orders.applydiscount.DiscountApplied
import shop.orders.placeorder.OrderPlaced
import shop.orders.receivepayment.PaymentReceived
import shop.orders.refundorder.OrderRefunded
import shop.orders.shiporder.OrderShipped
import io.cratis.arc.artifacts.ReadModel as ArcReadModel
import io.cratis.chronicle.readModels.ReadModel as ChronicleReadModel

/**
 * The read model: a derived view of an order, rebuilt from its facts whenever the projection changes.
 * Each @FromEvent says which facts feed it, and same-named properties map by themselves; the annotations left are the
 * ones that calculate. Nothing here decides anything.
 */
@ArcReadModel
@ChronicleReadModel
@AllowAnonymous
@FromEvent(OrderPlaced::class)
@FromEvent(DiscountApplied::class)
@FromEvent(PaymentReceived::class)
@FromEvent(OrderShipped::class)
@FromEvent(OrderRefunded::class)
data class OrderReadModel(
    val id: String = "",
    val customerId: CustomerId = CustomerId(),
    val lines: List<OrderLine> = emptyList(),
    @SetFrom("total", OrderPlaced::class) val subtotal: BigDecimal = BigDecimal.ZERO,
    @SetFrom("amount", DiscountApplied::class) val discount: BigDecimal = BigDecimal.ZERO,
    @SubtractFrom(DiscountApplied::class, "amount") val total: BigDecimal = BigDecimal.ZERO,
    @AddFrom(PaymentReceived::class, "amount") val amountPaid: BigDecimal = BigDecimal.ZERO,
    @AddFrom(OrderRefunded::class, "amount") val amountRefunded: BigDecimal = BigDecimal.ZERO,
    @SetValue(OrderPlaced::class, "Placed")
    @SetValue(PaymentReceived::class, "Paid")
    @SetValue(OrderShipped::class, "Shipped")
    @SetValue(OrderRefunded::class, "Refunded") val status: String = "",
    @SetValue(OrderPlaced::class, "Unpaid")
    @SetValue(PaymentReceived::class, "Paid")
    @SetValue(OrderRefunded::class, "Refunded") val financialStatus: String = "",
    @SetFromContext(OrderPlaced::class, "occurred") val placedAt: Instant? = null,
    val trackingNumber: String? = null,
    @SetFromContext(OrderShipped::class, "occurred") val shippedAt: Instant? = null
) {
    companion object {
        /** The query: one order by its id. */
        @JvmStatic
        @Path("/api/orders/by-id")
        suspend fun byId(id: String, @FromServices store: IEventStore): OrderReadModel? =
            store.readModels.getInstanceByKey(OrderReadModel::class, id)?.tidy()

        /** The query: every order. */
        @JvmStatic
        @Path("/api/orders")
        suspend fun all(@FromServices store: IEventStore): List<OrderReadModel> =
            store.readModels.getInstances(OrderReadModel::class).map { it.tidy() }
    }
}

/** An order that has not shipped has no shipping time; the store reads that back as the default date. */
private fun OrderReadModel.tidy(): OrderReadModel =
    if (trackingNumber == null) copy(shippedAt = null) else this
