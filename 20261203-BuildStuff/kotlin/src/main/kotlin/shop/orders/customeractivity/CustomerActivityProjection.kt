package shop.orders.customeractivity

import io.cratis.chronicle.projections.IProjectionBuilderFor
import io.cratis.chronicle.projections.IProjectionFor
import shop.orders.placeorder.OrderPlaced

/**
 * The same declaration as the annotations on `OrderReadModel`, written with the fluent builder.
 * Reach for it when the mapping needs more than an annotation can say — here, a key taken from the event payload.
 * OrderPlaced is keyed by the order; this projection re-keys it by the customer.
 */
class CustomerActivityProjection : IProjectionFor<CustomerActivity> {
    override fun define(builder: IProjectionBuilderFor<CustomerActivity>) {
        builder.from(OrderPlaced::class) { from ->
            from.usingKey("customerId")
                .increment(CustomerActivity::ordersPlaced)
                .add(CustomerActivity::totalOrdered).with("total")
                .set(CustomerActivity::lastOrderAt).toEventContextProperty("occurred")
        }
    }
}
