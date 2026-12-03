// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.RefundOrder;

[EventType]
public record OrderRefunded(Money Amount, string Reason);

[Command]
public record RefundOrder(OrderId OrderId, string Reason)
{
    public Result<OrderRefunded, ValidationResult> Handle(OrderState? order) => order switch
    {
        null or { Status: OrderStatus.NotPlaced } => ValidationResult.Error("The order does not exist.", [nameof(OrderId)]),
        { Status: OrderStatus.Placed } => ValidationResult.Error("An order that has not been paid cannot be refunded.", [nameof(OrderId)]),
        { Status: OrderStatus.Refunded } => ValidationResult.Error("The order has already been refunded.", [nameof(OrderId)]),
        _ => new OrderRefunded(order.AmountDue, Reason),
    };
}

public class RefundOrderValidator : CommandValidator<RefundOrder>
{
    public RefundOrderValidator() =>
        RuleFor(command => command.Reason).NotEmpty().WithMessage("A reason is required.");
}
