import { field } from '@cratis/fundamentals';
import { query, readModel, service } from '@cratis/arc.core';
import { ChronicleReadModels } from '@cratis/arc.chronicle';
import { type IProjectionBuilderFor, type IProjectionFor, projection } from '@cratis/chronicle/projections';
import { OrderPlaced } from '../PlaceOrder/OrderPlaced.js';
import { CustomerId, Money } from '../Concepts.js';

/** A different view of the same facts: one row per customer instead of one per order. */
@readModel()
export class CustomerActivity {
    @field(CustomerId) id!: CustomerId;
    @field(Number) ordersPlaced!: number;
    @field(Money) totalOrdered!: Money;
    @field(Date) lastOrderAt!: Date;

    /** The query: every customer, biggest spenders first. */
    @query(service(ChronicleReadModels))
    static async allCustomers(models: ChronicleReadModels): Promise<CustomerActivity[]> {
        return (await models.getAll(CustomerActivity)).sort((a, b) => b.totalOrdered.value - a.totalOrdered.value);
    }
}

/**
 * The same declaration as the decorators on `OrderReadModel`, written with the fluent builder.
 * Reach for it when the mapping needs more than a decorator can say — here, a key taken from the event payload.
 * OrderPlaced is keyed by the order; this projection re-keys it by the customer.
 */
@projection('customer-activity', CustomerActivity)
export class CustomerActivityProjection implements IProjectionFor<CustomerActivity> {
    define(builder: IProjectionBuilderFor<CustomerActivity>): void {
        builder.from(OrderPlaced, from => from
            .usingKey(placed => placed.customerId)
            .increment(activity => activity.ordersPlaced)
            .add(activity => activity.totalOrdered).with(placed => placed.total)
            .set(activity => activity.lastOrderAt).toEventContextProperty('occurred'));
    }
}
