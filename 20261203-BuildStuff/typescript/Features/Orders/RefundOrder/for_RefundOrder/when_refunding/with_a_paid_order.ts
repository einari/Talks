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

class a_scenario_with_a_paid_order {
    scenario = ChronicleCommandScenario.for(RefundOrder, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted, Sample.paid);
    }
}

/** Scenario E (command side): refunding a paid order records the refund of what was paid. */
describe('when refunding — with a paid order', given(a_scenario_with_a_paid_order, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, reason: Sample.refundReason });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should record the event', () => {
        result.shouldBeSuccessful();
        result.shouldHaveAppendedEvent(OrderRefunded, Sample.orderId.toString(), event => Number(event.amount) === 102.6 && event.reason === Sample.refundReason);
    });
}));
