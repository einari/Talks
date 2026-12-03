import { field } from '@cratis/fundamentals';
import { command, commandReadModel, CommandValidator, inject, key, validator, type Outcome } from '@cratis/arc.core';
import { OrderShipped } from './OrderShipped.js';
import { OrderId } from '../Concepts.js';
import { exists, refuse } from '../Decision.js';
import { OrderState } from '../OrderState.js';

/** The intent: ship a paid order. */
@command()
export class ShipOrder {
    @key() @field(OrderId) orderId!: OrderId;
    @field(String) trackingNumber!: string;

    @inject(commandReadModel(OrderState, { optional: true }))
    handle(order: OrderState | null): OrderShipped | Outcome<never> {
        if (!exists(order)) return refuse('The order does not exist.');
        switch (order.status) {
            case 'Placed': return refuse('An order must be paid before it is shipped.');
            case 'Shipped': return refuse('The order has already been shipped.');
            case 'Refunded': return refuse('A refunded order cannot be shipped.');
        }
        return new OrderShipped(this.trackingNumber);
    }
}

/** A tracking number is required. */
@validator(ShipOrder)
export class ShipOrderValidator extends CommandValidator<ShipOrder> {
    constructor() {
        super();
        this.ruleFor(command => command.trackingNumber).notEmpty().withMessage('A tracking number is required.');
    }
}
