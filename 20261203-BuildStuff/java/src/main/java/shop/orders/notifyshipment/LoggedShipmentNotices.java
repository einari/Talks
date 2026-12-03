package shop.orders.notifyshipment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import shop.orders.CustomerId;
import shop.orders.OrderId;

/** Writes the notice to the log instead of sending it. */
@Component
public class LoggedShipmentNotices implements ShipmentNotices {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoggedShipmentNotices.class);

    @Override
    public void send(CustomerId customer, OrderId order, String trackingNumber) {
        LOGGER.info("Shipment notice to customer {}: order {} is on its way, tracking {}", customer.value(), order.value(), trackingNumber);
    }
}
