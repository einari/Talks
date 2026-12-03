package shop.orders.orderdetails;

/** Small presentation fix-ups for the order read model, kept off the model so Arc does not mistake them for queries. */
final class OrderTidy {
    private OrderTidy() {
    }

    /** An order that has not shipped has no shipping time; the store reads that back as the default date. */
    static OrderReadModel tidy(OrderReadModel order) {
        return order.trackingNumber() == null
                ? new OrderReadModel(order.id(), order.customerId(), order.lines(), order.subtotal(), order.discount(), order.total(),
                        order.amountPaid(), order.amountRefunded(), order.status(), order.financialStatus(), order.placedAt(), null, null)
                : order;
    }
}
