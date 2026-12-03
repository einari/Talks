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

class a_scenario_with_a_paid_order {
    scenario = ChronicleCommandScenario.for(ShipOrder, OrderState, OrderStateReducer, OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded);
    async establish() {
        await this.scenario.given.forEventSource(Sample.orderId.toString()).events(Sample.placed, Sample.discounted, Sample.paid);
    }
}

/** Scenario D (command side): shipping a paid order records the shipment. */
describe('when shipping — with a paid order', given(a_scenario_with_a_paid_order, context => {
    let result: Awaited<ReturnType<typeof context.scenario.execute>>;
    beforeAll(async () => {
        await context.establish();
        result = await context.scenario.execute({ orderId: Sample.orderId, trackingNumber: Sample.trackingNumber });
    });
    afterAll(async () => { await context.scenario.dispose(); });
    it('should record the event', () => {
        result.shouldBeSuccessful();
        result.shouldHaveAppendedEvent(OrderShipped, Sample.orderId.toString(), event => event.trackingNumber === Sample.trackingNumber);
    });
}));
