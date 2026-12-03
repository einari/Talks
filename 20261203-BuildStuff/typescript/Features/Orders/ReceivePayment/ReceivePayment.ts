import { field } from '@cratis/fundamentals';
import { command, commandReadModel, inject, key, type Outcome } from '@cratis/arc.core';
import { PaymentReceived } from './PaymentReceived.js';
import { Money, OrderId } from '../Concepts.js';
import { exists, refuse } from '../Decision.js';
import { OrderState } from '../OrderState.js';

/** The intent: the customer paid. The demo only accepts the exact outstanding amount. */
@command()
export class ReceivePayment {
    @key() @field(OrderId) orderId!: OrderId;
    @field(Money) amount!: Money;

    @inject(commandReadModel(OrderState, { optional: true }))
    handle(order: OrderState | null): PaymentReceived | Outcome<never> {
        if (!exists(order)) return refuse('The order does not exist.');
        if (order.status !== 'Placed') return refuse('The order has already been paid.');
        if (Number(this.amount) !== Number(order.amountDue)) {
            return refuse(`Payment must be exactly the outstanding amount, ${Number(order.amountDue).toFixed(2)}.`, 'amount');
        }
        return new PaymentReceived(this.amount);
    }
}
