import { field } from '@cratis/fundamentals';
import { command, commandReadModel, inject, key, type Outcome } from '@cratis/arc.core';
import { DiscountApplied } from './DiscountApplied.js';
import { Money, OrderId } from '../Concepts.js';
import { exists, refuse } from '../Decision.js';
import { OrderState } from '../OrderState.js';

/**
 * The business rule that changes over time. Today: 10% for orders of 100 or more.
 * Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
 */
export const DiscountPolicy = {
    eligibleFrom: 100,
    percentage: 10,
    amountFor: (subtotal: Money): Money => Money.of(subtotal.value * DiscountPolicy.percentage / 100)
};

/** The intent: give this order its discount. */
@command()
export class ApplyDiscount {
    @key() @field(OrderId) orderId!: OrderId;

    @inject(commandReadModel(OrderState, { optional: true }))
    handle(order: OrderState | null): DiscountApplied | Outcome<never> {
        if (!exists(order)) return refuse('The order does not exist.');
        if (order.status !== 'Placed') return refuse('Only an order that has not been paid can be discounted.');
        if (order.hasDiscount) return refuse('The order already has a discount.');
        if (order.subtotal.value < DiscountPolicy.eligibleFrom) {
            return refuse(`Orders below ${DiscountPolicy.eligibleFrom} are not eligible for a discount.`);
        }
        return new DiscountApplied(DiscountPolicy.percentage, DiscountPolicy.amountFor(order.subtotal));
    }
}
