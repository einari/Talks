// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders;

/// <summary>Where an order is in its lifecycle.</summary>
public enum OrderStatus
{
    NotPlaced = 0,
    Placed,
    Paid,
    Shipped,
    Refunded,
}

/// <summary>The money side of an order, kept apart from where it is in fulfilment.</summary>
public enum FinancialStatus
{
    Unpaid = 0,
    Paid,
    Refunded,
}

/// <summary>
/// The identity of an order. It is also the event source id: every fact about one order lives on its own timeline.
/// </summary>
public record OrderId(Guid Value) : EventSourceId<Guid>(Value)
{
    public static implicit operator OrderId(Guid value) => new(value);

    public static OrderId New() => new(Guid.NewGuid());
}

/// <summary>The customer who placed the order.</summary>
public record CustomerId(Guid Value) : ConceptAs<Guid>(Value)
{
    public static implicit operator CustomerId(Guid value) => new(value);
}

/// <summary>The stock keeping unit of a product.</summary>
public record ProductId(string Value) : ConceptAs<string>(Value)
{
    public static implicit operator ProductId(string value) => new(value);
}

/// <summary>How many units of a product are ordered.</summary>
public record Quantity(int Value) : ConceptAs<int>(Value)
{
    public static implicit operator Quantity(int value) => new(value);
}

/// <summary>An amount of money. One currency; the demo does not need more.</summary>
public record Money(decimal Value) : ConceptAs<decimal>(Value)
{
    public static readonly Money Zero = new(0m);

    public static implicit operator Money(decimal value) => new(value);

    public static Money operator +(Money left, Money right) => new(left.Value + right.Value);

    public static Money operator *(Money amount, Quantity quantity) => new(amount.Value * quantity.Value);
}

/// <summary>One line of an order: a product, how many, and the unit price at the time of ordering.</summary>
public record OrderLine(ProductId ProductId, string ProductName, Quantity Quantity, Money UnitPrice)
{
    public Money LineTotal => UnitPrice * Quantity;
}
