package shop.orders

import io.cratis.arc.artifacts.ReadModel as ArcReadModel
import io.cratis.chronicle.readModels.ReadModel as ChronicleReadModel

/**
 * The decision model: what the state-changing slices need to know to accept or refuse a command.
 * It carries the position of the last fact it has seen, so the append can be guarded: if anything was
 * recorded for the order since, the decision was made on stale facts and the append is refused.
 */
@ArcReadModel
@ChronicleReadModel
data class OrderState(
    val id: String = "",
    val status: OrderStatus = OrderStatus.NOT_PLACED,
    val subtotal: Money = Money.ZERO,
    val hasDiscount: Boolean = false,
    val amountDue: Money = Money.ZERO,
    val lastSequenceNumber: Long = 0
)
