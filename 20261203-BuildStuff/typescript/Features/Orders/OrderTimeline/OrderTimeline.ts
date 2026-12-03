import { field } from '@cratis/fundamentals';
import { argument, query, readModel, service } from '@cratis/arc.core';
import { ChronicleReadModels } from '@cratis/arc.chronicle';
import { handles, reducer } from '@cratis/chronicle/reducers';
import type { EventContext } from '@cratis/chronicle/events';
import { OrderPlaced } from '../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../RefundOrder/OrderRefunded.js';
import { OrderId } from '../Concepts.js';

/** One thing that happened to an order, and when. */
export class TimelineEntry {
    @field(String) what = '';
    @field(Date) at = new Date(0);
    @field(String) detail = '';
}

/** An order told as a story: an ordered history built by a reducer. */
@readModel()
export class OrderTimeline {
    @field(OrderId) id!: OrderId;
    @field(Array, { genericArguments: [TimelineEntry] }) entries!: TimelineEntry[];

    /** The query: the story of one order. */
    @query(argument('id', OrderId), service(ChronicleReadModels))
    static async timelineForOrder(id: OrderId, models: ChronicleReadModels): Promise<OrderTimeline | null> {
        return models.findInstanceById(OrderTimeline, id.toString());
    }
}

/**
 * A projection maps properties; a reducer folds: each event is a function from the story so far to the next story.
 * That makes it the right tool when the answer is an ordered history. The fold is pure — the order and the time
 * come from the event's context, never from the machine.
 */
@reducer('order-timeline', undefined, OrderTimeline)
export class OrderTimelineReducer {
    @handles(OrderPlaced)
    placed(event: OrderPlaced, current: OrderTimeline | undefined, context: EventContext): OrderTimeline {
        const items = event.lines.reduce((sum, line) => sum + Number(line.quantity), 0);
        return add(current, context, 'Placed', `${items} items, ${money(event.total)}`);
    }

    @handles(DiscountApplied)
    discounted(event: DiscountApplied, current: OrderTimeline | undefined, context: EventContext): OrderTimeline {
        return add(current, context, 'Discounted', `${event.percentage}% off, saving ${money(event.amount)}`);
    }

    @handles(PaymentReceived)
    paid(event: PaymentReceived, current: OrderTimeline | undefined, context: EventContext): OrderTimeline {
        return add(current, context, 'Paid', money(event.amount));
    }

    @handles(OrderShipped)
    shipped(event: OrderShipped, current: OrderTimeline | undefined, context: EventContext): OrderTimeline {
        return add(current, context, 'Shipped', `tracking ${event.trackingNumber}`);
    }

    @handles(OrderRefunded)
    refunded(event: OrderRefunded, current: OrderTimeline | undefined, context: EventContext): OrderTimeline {
        return add(current, context, 'Refunded', `${money(event.amount)} — ${event.reason}`);
    }
}

// Events arrive as parsed JSON: a concept is its bare value on the wire.
const money = (amount: unknown): string => Number(amount).toFixed(2);

function add(current: OrderTimeline | undefined, context: EventContext, what: string, detail: string): OrderTimeline {
    const entry = Object.assign(new TimelineEntry(), { what, at: context.occurred, detail });
    return Object.assign(new OrderTimeline(), { id: context.eventSourceId, entries: [...(current?.entries ?? []), entry] });
}
