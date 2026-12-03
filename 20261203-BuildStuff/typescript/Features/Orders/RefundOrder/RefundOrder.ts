import { field } from '@cratis/fundamentals';
import { command, commandReadModel, CommandValidator, inject, key, validator, type Outcome } from '@cratis/arc.core';
import { OrderRefunded } from './OrderRefunded.js';
import { OrderId } from '../Concepts.js';
import { exists, refuse } from '../Decision.js';
import { OrderState } from '../OrderState.js';

/** The intent: refund a paid order, once. What was paid — after any discount — is what is returned. */
@command()
export class RefundOrder {
    @key() @field(OrderId) orderId!: OrderId;
    @field(String) reason!: string;

    @inject(commandReadModel(OrderState, { optional: true }))
    handle(order: OrderState | null): OrderRefunded | Outcome<never> {
        if (!exists(order)) return refuse('The order does not exist.');
        switch (order.status) {
            case 'Placed': return refuse('An order that has not been paid cannot be refunded.');
            case 'Refunded': return refuse('The order has already been refunded.');
        }
        return new OrderRefunded(order.amountDue, this.reason);
    }
}

/** A reason is required. */
@validator(RefundOrder)
export class RefundOrderValidator extends CommandValidator<RefundOrder> {
    constructor() {
        super();
        this.ruleFor(command => command.reason).notEmpty().withMessage('A reason is required.');
    }
}
