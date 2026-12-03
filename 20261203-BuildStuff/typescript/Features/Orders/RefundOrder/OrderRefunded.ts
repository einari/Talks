import { field } from '@cratis/fundamentals';
import { eventType } from '@cratis/chronicle/events';
import { Money } from '../Concepts.js';

/** The fact: the money paid for an order went back to the customer. */
@eventType()
export class OrderRefunded {
    @field(Money) amount: Money;
    @field(String) reason: string;

    constructor(amount = Money.zero, reason = '') {
        this.amount = amount;
        this.reason = reason;
    }
}
