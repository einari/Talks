package shop.orders.notifyshipment;

import io.cratis.chronicle.events.EventContext;
import io.cratis.chronicle.observation.OnceOnly;
import io.cratis.chronicle.observation.Reactor;
import shop.orders.OrderId;
import shop.orders.orderdetails.OrderReadModel;
import shop.orders.shiporder.OrderShipped;

/**
 * An effect that follows a fact. Projections fold and can be rebuilt as often as we like, so they must not send email;
 * a reactor acts, and {@code @OnceOnly} keeps a replay of history from telling the customer twice.
 */
@Reactor(id = "shipment-notice")
@OnceOnly
public class ShipmentNotice {
    private final ShipmentNotices notices;

    public ShipmentNotice(ShipmentNotices notices) {
        this.notices = notices;
    }

    /** React to OrderShipped. The order read model is loaded by the event's source id, so we know who to tell. */
    public void shipped(OrderShipped event, OrderReadModel order, EventContext context) {
        notices.send(order.customerId(), new OrderId(context.getEventSourceId()), event.trackingNumber());
    }
}
