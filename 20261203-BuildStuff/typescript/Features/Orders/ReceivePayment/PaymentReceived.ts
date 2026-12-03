import { field } from '@cratis/fundamentals';
import { eventType } from '@cratis/chronicle/events';
import { Money } from '../Concepts.js';

/** The fact: money arrived for an order. */
@eventType()
export class PaymentReceived {
    @field(Money) amount: Money;
    constructor(amount = Money.zero) { this.amount = amount; }
}
