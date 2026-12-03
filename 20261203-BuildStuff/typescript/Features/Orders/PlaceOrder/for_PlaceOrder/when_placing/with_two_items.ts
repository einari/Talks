import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderPlaced } from '../../OrderPlaced.js';
import { PlaceOrder } from '../../PlaceOrder.js';

class a_customer_with_two_items {
    scenario = ChronicleCommandScenario.for(PlaceOrder, OrderPlaced);
}

/**
 * Scenario A (command side).
 * Given a customer who selected two items with valid prices, when the customer places the order,
 * then an OrderPlaced event is recorded with the order's details.
 */
describe('when placing an order with two items', given(a_customer_with_two_items, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        result = await context.scenario.execute({ orderId: Sample.orderId, customerId: Sample.customerId, lines: Sample.lines });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should record OrderPlaced with the details of the order', () => {
        result.shouldBeSuccessful();
        result.shouldHaveAppendedEvent(OrderPlaced, Sample.orderId.toString(), event =>
            event.customerId.toString() === Sample.customerId.toString()
            && event.lines.length === 2
            && Number(event.total) === 114);
    });
}));
