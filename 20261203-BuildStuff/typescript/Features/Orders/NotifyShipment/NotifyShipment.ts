import { onceOnly, reactor, type ReactorServices } from '@cratis/chronicle/reactors';
import type { EventContext } from '@cratis/chronicle/events';
import { OrderReadModel } from '../OrderDetails/OrderReadModel.js';
import { OrderShipped } from '../ShipOrder/OrderShipped.js';

/** The outside world the reactor talks to. The demo only logs; a real one would send an email. */
export interface ShipmentNotices {
    send(customer: string, order: string, trackingNumber: string): void;
}

/** Writes the notice to the log instead of sending it. */
export const loggedShipmentNotices: ShipmentNotices = {
    send: (customer, order, trackingNumber) =>
        console.log(`Shipment notice to customer ${customer}: order ${order} is on its way, tracking ${trackingNumber}`)
};

/** The notices a reactor sends through. Replaceable, so a spec can listen instead of logging. */
export const shipmentNotices = { current: loggedShipmentNotices };

/**
 * An effect that follows a fact. Projections fold and can be rebuilt as often as we like, so they must not send email;
 * a reactor acts, and `onceOnly` keeps a replay of history from telling the customer twice.
 */
@reactor()
export class ShipmentNotice {
    /** React to OrderShipped. The order read model is loaded by the event's source id, so we know who to tell. */
    @onceOnly()
    async orderShipped(event: OrderShipped, context: EventContext, services: ReactorServices): Promise<void> {
        const order = await services.readModels.findInstanceById(OrderReadModel, context.eventSourceId);
        shipmentNotices.current.send(String(order?.customerId), context.eventSourceId, event.trackingNumber);
    }
}
