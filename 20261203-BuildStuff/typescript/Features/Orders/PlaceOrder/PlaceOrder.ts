import { field } from '@cratis/fundamentals';
import { command, CommandValidator, key, validator } from '@cratis/arc.core';
import { OrderPlaced } from './OrderPlaced.js';
import { CustomerId, Money, OrderId, OrderLine } from '../Concepts.js';

/** The intent: a customer wants to place an order. */
@command()
export class PlaceOrder {
    @key() @field(OrderId) orderId!: OrderId;
    @field(CustomerId) customerId!: CustomerId;
    @field(Array, { genericArguments: [OrderLine] }) lines!: OrderLine[];

    /** The handler: decide what happened. Returning the event is all it takes to record it. */
    handle(): OrderPlaced {
        const lines = this.lines.map(line => Object.assign(new OrderLine(), line));
        const total = lines.reduce((sum, line) => sum.plus(line.lineTotal), Money.zero);
        return new OrderPlaced(this.customerId, lines, total);
    }
}

/** The validation that runs before the handler does. */
@validator(PlaceOrder)
export class PlaceOrderValidator extends CommandValidator<PlaceOrder> {
    constructor() {
        super();
        this.ruleFor(command => command.lines).notEmpty().withMessage('An order needs at least one item.');
    }
}
