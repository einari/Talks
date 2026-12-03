import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderState, OrderStateReducer } from '../../../OrderState.js';
import { OrderPlaced } from '../../../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../../../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../../../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../../../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../../../RefundOrder/OrderRefunded.js';
import { ReceivePayment } from '../../ReceivePayment.js';

class a_scenario_with_the_undiscounted_total {
    scenario = ChronicleCommandScenario.for(ReceivePayment, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted);
    }
}

/** The discount is part of the history, so paying the undiscounted total is refused. */
describe('when receiving payment — with the undiscounted total', given(a_scenario_with_the_undiscounted_total, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, amount: Sample.subtotal });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should be refused and record nothing', () => {
        result.shouldHaveValidationErrorFor('Payment must be exactly the outstanding amount, 102.60.');
        expect(result.appendedEvents).toHaveLength(0);
    });
}));
