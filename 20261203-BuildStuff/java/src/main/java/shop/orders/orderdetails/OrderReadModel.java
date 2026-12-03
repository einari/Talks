package shop.orders.orderdetails;

import io.cratis.arc.artifacts.FromServices;
import io.cratis.arc.authorization.AllowAnonymous;
import io.cratis.arc.queries.Path;
import io.cratis.chronicle.spring.Chronicle;
import io.cratis.chronicle.projections.AddFrom;
import io.cratis.chronicle.projections.FromEvent;
import io.cratis.chronicle.projections.SetFrom;
import io.cratis.chronicle.projections.SetFromContext;
import io.cratis.chronicle.projections.SetValue;
import io.cratis.chronicle.projections.SubtractFrom;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import shop.orders.CustomerId;
import shop.orders.OrderLine;
import shop.orders.applydiscount.DiscountApplied;
import shop.orders.placeorder.OrderPlaced;
import shop.orders.receivepayment.PaymentReceived;
import shop.orders.refundorder.OrderRefunded;
import shop.orders.shiporder.OrderShipped;

/**
 * The read model: a derived view of an order, rebuilt from its facts whenever the projection changes.
 * Each @FromEvent says which facts feed it, and same-named components map by themselves; the annotations left are the
 * ones that calculate. Nothing here decides anything.
 */
@io.cratis.arc.artifacts.ReadModel
@io.cratis.chronicle.readModels.ReadModel
@AllowAnonymous
@FromEvent(eventType = OrderPlaced.class)
@FromEvent(eventType = DiscountApplied.class)
@FromEvent(eventType = PaymentReceived.class)
@FromEvent(eventType = OrderShipped.class)
@FromEvent(eventType = OrderRefunded.class)
public record OrderReadModel(
        String id,
        CustomerId customerId,
        List<OrderLine> lines,
        @SetFrom(propertyPath = "total", eventType = OrderPlaced.class) BigDecimal subtotal,
        @SetFrom(propertyPath = "amount", eventType = DiscountApplied.class) BigDecimal discount,
        @SubtractFrom(eventType = DiscountApplied.class, eventPropertyName = "amount") BigDecimal total,
        @AddFrom(eventType = PaymentReceived.class, eventPropertyName = "amount") BigDecimal amountPaid,
        @AddFrom(eventType = OrderRefunded.class, eventPropertyName = "amount") BigDecimal amountRefunded,
        @SetValue(eventType = OrderPlaced.class, value = "Placed")
        @SetValue(eventType = PaymentReceived.class, value = "Paid")
        @SetValue(eventType = OrderShipped.class, value = "Shipped")
        @SetValue(eventType = OrderRefunded.class, value = "Refunded") String status,
        @SetValue(eventType = OrderPlaced.class, value = "Unpaid")
        @SetValue(eventType = PaymentReceived.class, value = "Paid")
        @SetValue(eventType = OrderRefunded.class, value = "Refunded") String financialStatus,
        @SetFromContext(eventType = OrderPlaced.class, contextProperty = "occurred") Instant placedAt,
        String trackingNumber,
        @SetFromContext(eventType = OrderShipped.class, contextProperty = "occurred") Instant shippedAt) {

    /** The query: one order by its id. */
    @Path("/api/orders/by-id")
    public static OrderReadModel byId(String id, @FromServices Chronicle chronicle) {
        var order = chronicle.readModel(OrderReadModel.class, id);
        return order == null ? null : OrderTidy.tidy(order);
    }

    /** The query: every order. */
    @Path("/api/orders")
    public static List<OrderReadModel> all(@FromServices Chronicle chronicle) {
        return chronicle.readModels(OrderReadModel.class).stream().map(OrderTidy::tidy).toList();
    }
}
