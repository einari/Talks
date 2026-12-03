import { ConceptAs, Guid, field } from '@cratis/fundamentals';

/** The identity of an order. It is also the event source id: every fact about one order lives on its own timeline. */
export class OrderId extends ConceptAs<Guid> {
    static readonly valueType = Guid;
    static create(): OrderId { return new OrderId(Guid.create()); }
}

/** The customer who placed the order. */
export class CustomerId extends ConceptAs<Guid> { static readonly valueType = Guid; }

/** The stock keeping unit of a product. */
export class ProductId extends ConceptAs<string> { static readonly valueType = String; }

/** How many units of a product are ordered. */
export class Quantity extends ConceptAs<number> { static readonly valueType = Number; }

/** An amount of money. One currency; the demo does not need more. Always rounded to cents, so 0.1 + 0.2 is 0.30. */
export class Money extends ConceptAs<number> {
    static readonly valueType = Number;
    static readonly zero = new Money(0);

    static of(amount: number): Money { return new Money(Math.round(amount * 100) / 100); }
    plus(other: Money): Money { return Money.of(this.value + other.value); }
    minus(other: Money): Money { return Money.of(this.value - other.value); }
}

/** One line of an order: a product, how many, and the unit price at the time of ordering. */
export class OrderLine {
    @field(ProductId) productId: ProductId;
    @field(String) productName: string;
    @field(Quantity) quantity: Quantity;
    @field(Money) unitPrice: Money;

    constructor(productId = new ProductId(''), productName = '', quantity = new Quantity(0), unitPrice = Money.zero) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /** What this line costs. */
    get lineTotal(): Money { return Money.of(this.unitPrice.value * this.quantity.value); }
}

/** Where an order is in its lifecycle. */
export type OrderStatus = 'NotPlaced' | 'Placed' | 'Paid' | 'Shipped' | 'Refunded';
