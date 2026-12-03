package shop.orders.notifyshipment

import io.cratis.chronicle.events.EventContext
import io.cratis.chronicle.observation.OnceOnly
import io.cratis.chronicle.observation.Reactor
import shop.orders.CustomerId
import shop.orders.OrderId
import shop.orders.orderdetails.OrderReadModel
import shop.orders.shiporder.OrderShipped

/**
 * An effect that follows a fact. Projections fold and can be rebuilt as often as we like, so they must not send email;
 * a reactor acts, and `@OnceOnly` keeps a replay of history from telling the customer twice.
 */
@Reactor("shipment-notice")
@OnceOnly
class ShipmentNotice(private val notices: ShipmentNotices) {
    /** React to OrderShipped. [order] is the order read model, loaded by the event's source id, so we know who to tell. */
    fun shipped(event: OrderShipped, order: OrderReadModel, context: EventContext) {
        notices.send(order.customerId, OrderId(context.eventSourceId), event.trackingNumber)
    }
}
