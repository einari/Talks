// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ApplyDiscount.for_ApplyDiscount;

/// <summary>
/// Scenario B (command side).
/// Given an order has been placed and is eligible for a discount,
/// when a discount is applied,
/// then a DiscountApplied event is recorded with the percentage and the amount.
/// </summary>
public class when_applying_a_discount : Specification
{
    Slice<ApplyDiscount> _slice = null!;

    void Establish() => _slice = new Slice<ApplyDiscount>(new ApplyDiscount(Sample.OrderId)).GivenEvents(Sample.Placed);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_succeed() => _slice.Then.ShouldBeSuccessful();

    [Fact] Task should_record_a_discount_applied_event() => _slice.Then.ShouldHaveAppendedEvent<DiscountApplied>(Sample.OrderId, e => e.Percentage == 10m && e.Amount == Sample.Discount);
}
