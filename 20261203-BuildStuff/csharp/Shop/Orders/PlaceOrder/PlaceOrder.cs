// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.PlaceOrder;

[EventType]
public record OrderPlaced(CustomerId CustomerId, IEnumerable<OrderLine> Lines, Money Total);

[Command]
public record PlaceOrder(OrderId OrderId, CustomerId CustomerId, IEnumerable<OrderLine> Lines)
{
    public OrderPlaced Handle() => new(CustomerId, Lines, Lines.Aggregate(Money.Zero, (total, line) => total + line.LineTotal));
}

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
