import { ReadModelScenario } from '@cratis/chronicle/testing';
import { Sample } from '../../../Sample.js';
import { OrderTimeline } from '../../OrderTimeline.js';

/** The reducer folds the whole history into a story, in the order things happened. */
describe('when an order has lived its life', () => {
    it('should tell five chapters in order', async () => {
        const scenario = new ReadModelScenario(OrderTimeline);
        scenario.given.forEventSource(Sample.orderId.toString())
            .events(Sample.placed, Sample.discounted, Sample.paid, Sample.shipped, Sample.refunded);
        const timeline = (await scenario.instanceForEventSourceId(Sample.orderId.toString()))!;

        expect(timeline.entries.map(entry => entry.what)).toEqual(['Placed', 'Discounted', 'Paid', 'Shipped', 'Refunded']);
        expect(timeline.entries[1].detail).toBe('10% off, saving 11.40');
        expect(timeline.entries[4].detail).toBe('102.60 — Arrived damaged');
    });
});
