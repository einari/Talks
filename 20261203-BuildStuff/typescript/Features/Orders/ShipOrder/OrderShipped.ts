import { field } from '@cratis/fundamentals';
import { eventType } from '@cratis/chronicle/events';

/** The fact: the order left the warehouse. */
@eventType()
export class OrderShipped {
    @field(String) trackingNumber: string;
    constructor(trackingNumber = '') { this.trackingNumber = trackingNumber; }
}
