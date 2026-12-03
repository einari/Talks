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

class a_scenario_with_an_eligible_order {
    scenario = ChronicleCommandScenario.for(ApplyDiscount, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed);
    }
}

/** Scenario B (command side): an order that has been placed and is eligible for a discount gets its discount recorded. */
describe('when applying — with an eligible order', given(a_scenario_with_an_eligible_order, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should record the event', () => {
        result.shouldBeSuccessful();
        result.shouldHaveAppendedEvent(DiscountApplied, Sample.orderId.toString(), event => Number(event.percentage) === 10 && Number(event.amount) === 11.4);
    });
}));
