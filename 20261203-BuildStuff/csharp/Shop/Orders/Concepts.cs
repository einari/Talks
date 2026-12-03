// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders;

public enum OrderStatus
{
    NotPlaced = 0,
    Placed,
    Paid,
    Shipped,
    Refunded,
}

public enum FinancialStatus
{
    Unpaid = 0,
    Paid,
    Refunded,
}

public record OrderId(Guid Value) : EventSourceId<Guid>(Value)
{
    public static implicit operator OrderId(Guid value) => new(value);

    public static OrderId New() => new(Guid.NewGuid());
}

public record CustomerId(Guid Value) : ConceptAs<Guid>(Value)
{
    public static implicit operator CustomerId(Guid value) => new(value);
}

public record ProductId(string Value) : ConceptAs<string>(Value)
{
    public static implicit operator ProductId(string value) => new(value);
}

public record Quantity(int Value) : ConceptAs<int>(Value)
{
    public static implicit operator Quantity(int value) => new(value);
}

public record Money(decimal Value) : ConceptAs<decimal>(Value)
{
    public static readonly Money Zero = new(0m);

    public static implicit operator Money(decimal value) => new(value);

    public static Money operator +(Money left, Money right) => new(left.Value + right.Value);

    public static Money operator *(Money amount, Quantity quantity) => new(amount.Value * quantity.Value);
}

public record OrderLine(ProductId ProductId, string ProductName, Quantity Quantity, Money UnitPrice)
{
    public Money LineTotal => UnitPrice * Quantity;
}
