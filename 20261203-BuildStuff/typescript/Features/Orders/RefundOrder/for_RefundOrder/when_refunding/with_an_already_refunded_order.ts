import { given } from '@cratis/arc.testing';
import { ChronicleCommandScenario } from '@cratis/arc.chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderState, OrderStateReducer } from '../../../OrderState.js';
import { OrderPlaced } from '../../../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../../../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../../../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../../../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../../../RefundOrder/OrderRefunded.js';
import { RefundOrder } from '../../RefundOrder.js';

class a_scenario_with_an_already_refunded_order {
    scenario = ChronicleCommandScenario.for(RefundOrder, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted, Sample.paid, Sample.refunded);
    }
}

/** An order cannot be refunded twice. */
describe('when refunding — with an already refunded order', given(a_scenario_with_an_already_refunded_order, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, reason: Sample.refundReason });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should be refused and record nothing', () => {
        result.shouldHaveValidationErrorFor('The order has already been refunded.');
        expect(result.appendedEvents).toHaveLength(0);
    });
}));
