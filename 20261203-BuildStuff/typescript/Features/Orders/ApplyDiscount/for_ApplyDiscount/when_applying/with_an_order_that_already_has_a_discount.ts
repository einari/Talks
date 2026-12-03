import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderState, OrderStateReducer } from '../../../OrderState.js';
import { OrderPlaced } from '../../../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../../../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../../../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../../../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../../../RefundOrder/OrderRefunded.js';
import { ApplyDiscount } from '../../ApplyDiscount.js';

class a_scenario_with_an_order_that_already_has_a_discount {
    scenario = ChronicleCommandScenario.for(ApplyDiscount, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted);
    }
}

/** History decides: an order that already has a discount is refused. */
describe('when applying — with an order that already has a discount', given(a_scenario_with_an_order_that_already_has_a_discount, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should be refused and record nothing', () => {
        result.shouldHaveValidationErrorFor('The order already has a discount.');
        expect(result.appendedEvents).toHaveLength(0);
    });
}));
