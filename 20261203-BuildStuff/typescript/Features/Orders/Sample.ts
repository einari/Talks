import { Guid } from '@cratis/fundamentals';
import { CustomerId, Money, OrderId, OrderLine, ProductId, Quantity } from './Concepts.js';
import { OrderPlaced } from './PlaceOrder/OrderPlaced.js';
import { DiscountApplied } from './ApplyDiscount/DiscountApplied.js';
import { PaymentReceived } from './ReceivePayment/PaymentReceived.js';
import { OrderShipped } from './ShipOrder/OrderShipped.js';
import { OrderRefunded } from './RefundOrder/OrderRefunded.js';

/**
 * The sample data every language implementation shares (see /shared/sample-data.json).
 * Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
 */
export const Sample = {
    orderId: new OrderId(Guid.parse('6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101')),
    customerId: new CustomerId(Guid.parse('0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001')),
    keyboard: new OrderLine(new ProductId('KB-100'), 'Mechanical keyboard', new Quantity(1), new Money(89)),
    cable: new OrderLine(new ProductId('CB-200'), 'USB-C cable', new Quantity(2), new Money(12.5)),
    sticker: new OrderLine(new ProductId('ST-300'), 'Sticker', new Quantity(1), new Money(4)),
    subtotal: new Money(114),
    discount: new Money(11.4),
    amountDue: new Money(102.6),
    trackingNumber: 'TRK-0001',
    refundReason: 'Arrived damaged',

    get lines() { return [this.keyboard, this.cable]; },
    get placed() { return new OrderPlaced(this.customerId, this.lines, this.subtotal); },
    get placedBelowThreshold() { return new OrderPlaced(this.customerId, [this.sticker], new Money(4)); },
    get discounted() { return new DiscountApplied(10, this.discount); },
    get paid() { return new PaymentReceived(this.amountDue); },
    get shipped() { return new OrderShipped(this.trackingNumber); },
    get refunded() { return new OrderRefunded(this.amountDue, this.refundReason); }
};
