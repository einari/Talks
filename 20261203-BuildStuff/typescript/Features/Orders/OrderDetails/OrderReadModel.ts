import { field } from '@cratis/fundamentals';
import { query, readModel, service, argument } from '@cratis/arc.core';
import { ChronicleReadModels } from '@cratis/arc.chronicle';
import { addFrom, fromEvent, setFrom, setValue, subtractFrom } from '@cratis/chronicle/projections';
import { OrderPlaced } from '../PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from '../ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from '../ReceivePayment/PaymentReceived.js';
import { OrderShipped } from '../ShipOrder/OrderShipped.js';
import { OrderRefunded } from '../RefundOrder/OrderRefunded.js';
import { CustomerId, Money, OrderId, OrderLine } from '../Concepts.js';

/**
 * The read model: a derived view of an order, rebuilt from its facts whenever the projection changes.
 * Each @fromEvent says which facts feed it, and same-named fields map by themselves; the decorators left are the
 * ones that calculate. Nothing here decides anything.
 */
@readModel()
@fromEvent(OrderPlaced)
@fromEvent(DiscountApplied)
@fromEvent(PaymentReceived)
@fromEvent(OrderShipped)
@fromEvent(OrderRefunded)
export class OrderReadModel {
    @field(OrderId) id!: OrderId;
    @field(CustomerId) customerId!: CustomerId;
    @field(Array, { genericArguments: [OrderLine] }) lines!: OrderLine[];

    @setFrom(OrderPlaced, 'total')
    @field(Money) subtotal!: Money;

    @setFrom(DiscountApplied, 'amount')
    @field(Money) discount!: Money;

    @subtractFrom(DiscountApplied, 'amount')
    @field(Money) total!: Money;

    @addFrom(PaymentReceived, 'amount')
    @field(Money) amountPaid!: Money;

    @addFrom(OrderRefunded, 'amount')
    @field(Money) amountRefunded!: Money;

    @setValue(OrderPlaced, 'Placed')
    @setValue(PaymentReceived, 'Paid')
    @setValue(OrderShipped, 'Shipped')
    @setValue(OrderRefunded, 'Refunded')
    @field(String) status!: string;

    @setValue(OrderPlaced, 'Unpaid')
    @setValue(PaymentReceived, 'Paid')
    @setValue(OrderRefunded, 'Refunded')
    @field(String) financialStatus!: string;

    @field(String) trackingNumber!: string;

    /** The query: one order by its id. */
    @query(argument('id', OrderId), service(ChronicleReadModels))
    static async orderById(id: OrderId, models: ChronicleReadModels): Promise<OrderReadModel | null> {
        return models.findInstanceById(OrderReadModel, id.toString());
    }

    /** The query: every order. */
    @query(service(ChronicleReadModels))
    static async allOrders(models: ChronicleReadModels): Promise<OrderReadModel[]> {
        return models.getAll(OrderReadModel);
    }
}
