// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ShipOrder;

/// <summary>The fact: the order left the warehouse.</summary>
[EventType]
public record OrderShipped(string TrackingNumber);

/// <summary>The intent: ship a paid order.</summary>
[Command]
public record ShipOrder(OrderId OrderId, string TrackingNumber)
{
    public Result<OrderShipped, ValidationResult> Handle(OrderState? order) => order switch
    {
        null or { Status: OrderStatus.NotPlaced } => ValidationResult.Error("The order does not exist.", [nameof(OrderId)]),
        { Status: OrderStatus.Placed } => ValidationResult.Error("An order must be paid before it is shipped.", [nameof(OrderId)]),
        { Status: OrderStatus.Shipped } => ValidationResult.Error("The order has already been shipped.", [nameof(OrderId)]),
        { Status: OrderStatus.Refunded } => ValidationResult.Error("A refunded order cannot be shipped.", [nameof(OrderId)]),
        _ => new OrderShipped(TrackingNumber),
    };
}

/// <summary>A tracking number is required.</summary>
public class ShipOrderValidator : CommandValidator<ShipOrder>
{
    public ShipOrderValidator() =>
        RuleFor(command => command.TrackingNumber).NotEmpty().WithMessage("A tracking number is required.");
}
