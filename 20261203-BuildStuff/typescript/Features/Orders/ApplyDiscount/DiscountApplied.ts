import { field } from '@cratis/fundamentals';
import { eventType } from '@cratis/chronicle/events';
import { Money } from '../Concepts.js';

/** The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it. */
@eventType()
export class DiscountApplied {
    @field(Number) percentage: number;
    @field(Money) amount: Money;

    constructor(percentage = 0, amount = Money.zero) {
        this.percentage = percentage;
        this.amount = amount;
    }
}
