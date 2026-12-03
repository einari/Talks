// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using System.Globalization;

namespace Shop.Orders.ApplyDiscount;

/// <summary>The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it.</summary>
[EventType]
public record DiscountApplied(decimal Percentage, Money Amount);

/// <summary>
/// The business rule that changes over time. Today: 10% for orders of 100 or more.
/// Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
/// </summary>
public static class DiscountPolicy
{
    public const decimal EligibleFrom = 100m;
    public const decimal Percentage = 10m;

    public static Money AmountFor(Money subtotal) => new(Math.Round(subtotal.Value * Percentage / 100m, 2, MidpointRounding.ToEven));
}

/// <summary>The intent: give this order its discount.</summary>
[Command]
public record ApplyDiscount(OrderId OrderId)
{
    public Result<DiscountApplied, ValidationResult> Handle(OrderState? order) => order switch
    {
        null or { Status: OrderStatus.NotPlaced } => ValidationResult.Error("The order does not exist.", [nameof(OrderId)]),
        { Status: not OrderStatus.Placed } => ValidationResult.Error("Only an order that has not been paid can be discounted.", [nameof(OrderId)]),
        { HasDiscount: true } => ValidationResult.Error("The order already has a discount.", [nameof(OrderId)]),
        { Subtotal.Value: < DiscountPolicy.EligibleFrom } => ValidationResult.Error(string.Create(CultureInfo.InvariantCulture, $"Orders below {DiscountPolicy.EligibleFrom} are not eligible for a discount."), [nameof(OrderId)]),
        _ => new DiscountApplied(DiscountPolicy.Percentage, DiscountPolicy.AmountFor(order.Subtotal)),
    };
}
