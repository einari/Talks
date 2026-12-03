import { field, Guid } from '@cratis/fundamentals';
import { eventType } from '@cratis/chronicle/events';
import { Money, CustomerId, OrderLine } from '../Concepts.js';

/** The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time. */
@eventType()
export class OrderPlaced {
    @field(CustomerId) customerId: CustomerId;
    @field(Array, { genericArguments: [OrderLine] }) lines: OrderLine[];
    @field(Money) total: Money;

    constructor(customerId = new CustomerId(Guid.empty), lines: OrderLine[] = [], total = Money.zero) {
        this.customerId = customerId;
        this.lines = lines;
        this.total = total;
    }
}
