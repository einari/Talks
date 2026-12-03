// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.PlaceOrder;

/// <summary>The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time.</summary>
[EventType]
public record OrderPlaced(CustomerId CustomerId, IEnumerable<OrderLine> Lines, Money Total);

/// <summary>The intent: a customer wants to place an order.</summary>
[Command]
public record PlaceOrder(OrderId OrderId, CustomerId CustomerId, IEnumerable<OrderLine> Lines)
{
    /// <summary>The handler: decide what happened. Returning the event is all it takes to record it.</summary>
    public OrderPlaced Handle() => new(CustomerId, Lines, Lines.Aggregate(Money.Zero, (total, line) => total + line.LineTotal));
}

/// <summary>The validation that runs before the handler does.</summary>
public class PlaceOrderValidator : CommandValidator<PlaceOrder>
{
    public PlaceOrderValidator()
    {
        RuleFor(command => command.Lines).NotEmpty().WithMessage("An order needs at least one item.");
        RuleForEach(command => command.Lines).ChildRules(line =>
        {
            line.RuleFor(l => l.Quantity).Must(quantity => quantity is { Value: > 0 }).WithMessage("Quantity must be at least one.");
            line.RuleFor(l => l.UnitPrice).Must(price => price is { Value: > 0 }).WithMessage("Unit price must be greater than zero.");
        });
    }
}
