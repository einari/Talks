package shop.orders.customeractivity;

import io.cratis.chronicle.projections.IProjectionBuilderFor;
import io.cratis.chronicle.projections.IProjectionFor;
import shop.orders.placeorder.OrderPlaced;

/**
 * The same declaration as the annotations on {@code OrderReadModel}, written with the fluent builder.
 * Reach for it when the mapping needs more than an annotation can say — here, a key taken from the event payload.
 * OrderPlaced is keyed by the order; this projection re-keys it by the customer.
 */
public class CustomerActivityProjection implements IProjectionFor<CustomerActivity> {
    @Override
    public void define(IProjectionBuilderFor<CustomerActivity> builder) {
        builder.from(OrderPlaced.class, from -> {
            from.usingKey("customerId");
            from.increment("ordersPlaced");
            from.add("totalOrdered").with("total");
            from.set("lastOrderAt").toEventContextProperty("occurred");
        });
    }
}
