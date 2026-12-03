// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.RefundOrder.for_RefundOrder;

/// <summary>An order that has already been refunded cannot be refunded again.</summary>
public class when_refunding_an_order_twice : Specification
{
    Slice<RefundOrder> _slice = null!;

    void Establish() => _slice = new Slice<RefundOrder>(new RefundOrder(Sample.OrderId, Sample.RefundReason)).GivenEvents(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Refunded);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected("The order has already been refunded.");

    [Fact] Task should_not_record_anything() => _slice.Then.ShouldNotHaveAppendedEvents(Sample.OrderId);
}
