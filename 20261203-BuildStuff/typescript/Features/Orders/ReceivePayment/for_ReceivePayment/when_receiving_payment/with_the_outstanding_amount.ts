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

class a_scenario_with_the_outstanding_amount {
    scenario = ChronicleCommandScenario.for(ReceivePayment, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted);
    }
}

/** Scenario C (command side): paying the outstanding amount, after the discount, records the payment. */
describe('when receiving payment — with the outstanding amount', given(a_scenario_with_the_outstanding_amount, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, amount: Sample.amountDue });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should record the event', () => {
        result.shouldBeSuccessful();
        result.shouldHaveAppendedEvent(PaymentReceived, Sample.orderId.toString(), event => Number(event.amount) === 102.6);
    });
}));
