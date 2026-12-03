import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderPlaced } from '../../OrderPlaced.js';
import { PlaceOrder, PlaceOrderValidator } from '../../PlaceOrder.js';

class a_customer_with_an_empty_basket {
    scenario = ChronicleCommandScenario.for(PlaceOrder, OrderPlaced, PlaceOrderValidator);
}

/** Validation refuses an order with nothing in it, and nothing is recorded. */
describe('when placing an order without items', given(a_customer_with_an_empty_basket, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        result = await context.scenario.execute({ orderId: Sample.orderId, customerId: Sample.customerId, lines: [] });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should be refused and record nothing', () => {
        result.shouldHaveValidationErrorForMember('lines');
        expect(result.appendedEvents).toHaveLength(0);
    });
}));
