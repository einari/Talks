import { ChronicleKernelScenario } from '@cratis/arc.chronicle/testing';
import { EventSequenceNumber } from '@cratis/chronicle/eventSequences';
import { Sample } from '../../../Sample.js';
import { OrderReadModel } from '../../OrderReadModel.js';
import { PlaceOrder } from '../../../PlaceOrder/PlaceOrder.js';
import { OrderPlaced } from '../../../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../../../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../../../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../../../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../../../RefundOrder/OrderRefunded.js';

/**
 * Read-model scenarios run against a real Chronicle kernel: the in-process harness cannot project an event that
 * carries a list of lines. Each scenario gets its own event store, so nothing is shared between them.
 * Start the kernel first: `docker compose -f ../infrastructure/docker-compose.yml up -d`.
 */
const id = Sample.orderId.toString();
const connectionString = process.env.CHRONICLE_CONNECTION_STRING;

/**
 * Projections run asynchronously in the kernel, and `shouldHaveReadModel` reads once. Retry until the projection has
 * caught up with the facts that were given (or give up and let the last failure say what was missing).
 */
async function eventually<T>(read: () => Promise<T>, timeoutMs = 30_000): Promise<T> {
    const deadline = Date.now() + timeoutMs;
    for (;;) {
        try { return await read(); }
        catch (error) {
            if (Date.now() > deadline) throw error;
            await new Promise(resolve => setTimeout(resolve, 250));
        }
    }
}

/** Append the facts for the sample order to a fresh store and wait for the projected order. */
async function given(events: object[], until: (order: OrderReadModel) => boolean) {
    const scenario = ChronicleKernelScenario.for(PlaceOrder,
        [OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded, OrderReadModel], { connectionString });
    await scenario.given.events(...events.map(event => ({ eventSourceId: id, event })));
    const order = await eventually(() => scenario.shouldHaveReadModel(OrderReadModel, id, until));
    return { scenario, order };
}
const { placed, discounted, paid, shipped, refunded } = Sample;

/** A read model holds concepts ({ value: 114 }); unwrap them to the bare values the wire carries, which is what we compare. */
const plain = (model: object) => JSON.parse(JSON.stringify(model), (_key, value) =>
    value && typeof value === 'object' && !Array.isArray(value) && Object.keys(value).length === 1 && 'value' in value ? value.value : value);

describe('the order read model, projected by Chronicle', () => {
    /** Scenario A (read side): OrderPlaced creates the read model with the status Placed. */
    it('creates the read model with the status Placed when an order has been placed', async () => {
        const { scenario, order } = await given([placed], o => o.status === 'Placed');
        try {
            expect(plain(order)).toMatchObject({ status: 'Placed', financialStatus: 'Unpaid', subtotal: 114, total: 114 });
            expect(order.lines).toHaveLength(2);
            expect(plain(order).customerId).toBe(Sample.customerId.toString());
        } finally { await scenario.dispose(); }
    }, 60_000);

    /** Scenario B (read side): the discount is reflected and the total is reduced by it. */
    it('reflects the discount and reduces the total when a discount has been applied', async () => {
        const { scenario, order } = await given([placed, discounted], o => Number(o.discount) > 0);
        try { expect(plain(order)).toMatchObject({ subtotal: 114, discount: 11.4, total: 102.6 }); } finally { await scenario.dispose(); }
    }, 60_000);

    /** Scenario C (read side): the payment is reflected and the order becomes Paid. */
    it('reflects the payment and updates the status when payment has been received', async () => {
        const { scenario, order } = await given([placed, discounted, paid], o => o.status === 'Paid');
        try { expect(plain(order)).toMatchObject({ amountPaid: 102.6, status: 'Paid', financialStatus: 'Paid' }); } finally { await scenario.dispose(); }
    }, 60_000);

    /** Scenario D (read side): the shipment is reflected. */
    it('reflects the shipment when an order has been shipped', async () => {
        const { scenario, order } = await given([placed, discounted, paid, shipped], o => o.status === 'Shipped');
        try { expect(plain(order)).toMatchObject({ status: 'Shipped', trackingNumber: Sample.trackingNumber }); } finally { await scenario.dispose(); }
    }, 60_000);

    /** Scenario E (read side): the refund is reflected and the financial status is Refunded. */
    it('reflects the refund and updates the financial status when an order has been refunded', async () => {
        const { scenario, order } = await given([placed, discounted, paid, refunded], o => o.status === 'Refunded');
        try { expect(plain(order)).toMatchObject({ amountRefunded: 102.6, status: 'Refunded', financialStatus: 'Refunded' }); } finally { await scenario.dispose(); }
    }, 60_000);

    /**
     * Scenario F: rebuilding history.
     * Given an order with a complete event history and a read model built from it, when the history is read back and
     * the read model is derived again, then it matches the expected state and no event was modified.
     */
    it('matches the expected state after a rebuild, and leaves every event untouched', async () => {
        const { scenario, order } = await given([placed, discounted, paid, shipped, refunded], o => o.status === 'Refunded');
        try {
            const store = await scenario.store();
            const history = async () => JSON.stringify((await store.eventLog.getFromSequenceNumber(EventSequenceNumber.first)).map(e => e.content));
            const eventsBefore = await history();

            const rebuilt = await store.readModels.getInstanceById(OrderReadModel, id);

            expect(plain(rebuilt)).toMatchObject({
                status: 'Refunded', financialStatus: 'Refunded', subtotal: 114, discount: 11.4, total: 102.6,
                amountPaid: 102.6, amountRefunded: 102.6, trackingNumber: Sample.trackingNumber
            });
            expect(JSON.stringify(rebuilt)).toBe(JSON.stringify(order));
            expect(await history()).toBe(eventsBefore);
        } finally { await scenario.dispose(); }
    }, 60_000);
});
