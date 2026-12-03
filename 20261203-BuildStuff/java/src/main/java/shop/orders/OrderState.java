package shop.orders;

/**
 * The decision model: what the state-changing slices need to know to accept or refuse a command.
 * It carries the position of the last fact it has seen, so the append can be guarded: if anything was
 * recorded for the order since, the decision was made on stale facts and the append is refused.
 */
@io.cratis.arc.artifacts.ReadModel
@io.cratis.chronicle.readModels.ReadModel
public record OrderState(
        String id,
        OrderStatus status,
        Money subtotal,
        boolean hasDiscount,
        Money amountDue,
        long lastSequenceNumber) {

}
