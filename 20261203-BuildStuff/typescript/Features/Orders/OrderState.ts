import { field } from '@cratis/fundamentals';
import { readModel } from '@cratis/arc.core';
import { handles, reducer } from '@cratis/chronicle/reducers';
import type { EventContext } from '@cratis/chronicle/events';
import { DiscountApplied } from './ApplyDiscount/DiscountApplied.js';
import { OrderPlaced } from './PlaceOrder/OrderPlaced.js';
import { PaymentReceived } from './ReceivePayment/PaymentReceived.js';
import { OrderRefunded } from './RefundOrder/OrderRefunded.js';
import { OrderShipped } from './ShipOrder/OrderShipped.js';
import { Money, OrderId, type OrderStatus } from './Concepts.js';

/**
 * The decision model: what the state-changing slices need to know to accept or refuse a command.
 * Commands read it through `commandReadModel(OrderState)`; a reducer folds the order's own history into it.
 */
@readModel()
export class OrderState {
    @field(OrderId) id!: OrderId;
    @field(String) status!: OrderStatus;
    @field(Money) subtotal!: Money;
    @field(Boolean) hasDiscount!: boolean;
    @field(Money) amountDue!: Money;
}

/** Folds an order's facts into the [OrderState] that commands decide on. */
@reducer('order-state', undefined, OrderState)
export class OrderStateReducer {
    @handles(OrderPlaced)
    placed(event: OrderPlaced, _current: OrderState | undefined, context: EventContext): OrderState {
        return state(context.eventSourceId, 'Placed', Number(event.total), false, Number(event.total));
    }

    @handles(DiscountApplied)
    discounted(event: DiscountApplied, current: OrderState | undefined, context: EventContext): OrderState {
        return state(context.eventSourceId, current?.status ?? 'Placed', Number(current?.subtotal ?? 0), true,
            Number(current?.amountDue ?? 0) - Number(event.amount));
    }

    @handles(PaymentReceived)
    paid(_event: PaymentReceived, current: OrderState | undefined, context: EventContext): OrderState {
        return moveTo('Paid', current, context);
    }

    @handles(OrderShipped)
    shipped(_event: OrderShipped, current: OrderState | undefined, context: EventContext): OrderState {
        return moveTo('Shipped', current, context);
    }

    @handles(OrderRefunded)
    refunded(_event: OrderRefunded, current: OrderState | undefined, context: EventContext): OrderState {
        return moveTo('Refunded', current, context);
    }
}

// Events and state arrive as parsed JSON: a concept is its bare value on the wire, hence Number(...).
const state = (id: string, status: OrderStatus, subtotal: number, hasDiscount: boolean, amountDue: number): OrderState =>
    Object.assign(new OrderState(), { id, status, subtotal: Money.of(subtotal), hasDiscount, amountDue: Money.of(amountDue) });

const moveTo = (status: OrderStatus, current: OrderState | undefined, context: EventContext): OrderState =>
    state(context.eventSourceId, status, Number(current?.subtotal ?? 0), current?.hasDiscount ?? false, Number(current?.amountDue ?? 0));
