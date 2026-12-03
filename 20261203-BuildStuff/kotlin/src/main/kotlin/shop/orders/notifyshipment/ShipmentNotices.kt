package shop.orders.notifyshipment

import shop.orders.CustomerId
import shop.orders.OrderId

/** The outside world the reactor talks to. The demo only logs; a real one would send an email. */
interface ShipmentNotices {
    /** Tell a customer their order is on its way. */
    fun send(customer: CustomerId, order: OrderId, trackingNumber: String)
}
