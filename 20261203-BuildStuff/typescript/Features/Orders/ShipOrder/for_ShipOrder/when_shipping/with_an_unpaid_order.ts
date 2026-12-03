import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderState, OrderStateReducer } from '../../../OrderState.js';
import { OrderPlaced } from '../../../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../../../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../../../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../../../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../../../RefundOrder/OrderRefunded.js';
import { ShipOrder } from '../../ShipOrder.js';

class a_scenario_with_an_unpaid_order {
    scenario = ChronicleCommandScenario.for(ShipOrder, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed);
    }
}

/** An order that has not been paid cannot ship. */
describe('when shipping — with an unpaid order', given(a_scenario_with_an_unpaid_order, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, trackingNumber: Sample.trackingNumber });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should be refused and record nothing', () => {
        result.shouldHaveValidationErrorFor('An order must be paid before it is shipped.');
        expect(result.appendedEvents).toHaveLength(0);
    });
}));
