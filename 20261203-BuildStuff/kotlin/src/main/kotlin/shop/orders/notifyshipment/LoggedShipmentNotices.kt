package shop.orders.notifyshipment

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import shop.orders.CustomerId
import shop.orders.OrderId

/** Writes the notice to the log instead of sending it. */
@Component
class LoggedShipmentNotices : ShipmentNotices {
    private val logger = LoggerFactory.getLogger(LoggedShipmentNotices::class.java)

    override fun send(customer: CustomerId, order: OrderId, trackingNumber: String) {
        logger.info("Shipment notice to customer {}: order {} is on its way, tracking {}", customer.value, order.value, trackingNumber)
    }
}
