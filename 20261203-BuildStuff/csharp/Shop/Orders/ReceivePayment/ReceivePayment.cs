// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using System.Globalization;

namespace Shop.Orders.ReceivePayment;

/// <summary>The fact: money arrived for an order.</summary>
[EventType]
public record PaymentReceived(Money Amount);

/// <summary>The intent: the customer paid. The demo only accepts the exact outstanding amount.</summary>
[Command]
public record ReceivePayment(OrderId OrderId, Money Amount)
{
    public Result<PaymentReceived, ValidationResult> Handle(OrderState? order) => order switch
    {
        null or { Status: OrderStatus.NotPlaced } => ValidationResult.Error("The order does not exist.", [nameof(OrderId)]),
        { Status: not OrderStatus.Placed } => ValidationResult.Error("The order has already been paid.", [nameof(OrderId)]),
        _ when Amount != order.AmountDue => ValidationResult.Error(string.Create(CultureInfo.InvariantCulture, $"Payment must be exactly the outstanding amount, {order.AmountDue.Value}."), [nameof(Amount)]),
        _ => new PaymentReceived(Amount),
    };
}
