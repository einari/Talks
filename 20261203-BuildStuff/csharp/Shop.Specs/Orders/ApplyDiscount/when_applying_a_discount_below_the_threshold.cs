// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ApplyDiscount.for_ApplyDiscount;

/// <summary>An order that is not eligible is refused, and no fact is recorded.</summary>
public class when_applying_a_discount_below_the_threshold : Specification
{
    Slice<ApplyDiscount> _slice = null!;

    void Establish() => _slice = new Slice<ApplyDiscount>(new ApplyDiscount(Sample.OrderId)).GivenEvents(Sample.PlacedBelowThreshold);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected($"Orders below {DiscountPolicy.EligibleFrom} are not eligible for a discount.");

    [Fact] Task should_not_record_anything() => _slice.Then.ShouldNotHaveAppendedEvents(Sample.OrderId);
}
