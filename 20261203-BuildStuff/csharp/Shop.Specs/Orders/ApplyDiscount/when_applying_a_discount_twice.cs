// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ApplyDiscount.for_ApplyDiscount;

/// <summary>History decides: the order already carries a discount fact, so another one is refused.</summary>
public class when_applying_a_discount_twice : Specification
{
    Slice<ApplyDiscount> _slice = null!;

    void Establish() => _slice = new Slice<ApplyDiscount>(new ApplyDiscount(Sample.OrderId)).GivenEvents(Sample.Placed, Sample.Discounted);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected("The order already has a discount.");
}
