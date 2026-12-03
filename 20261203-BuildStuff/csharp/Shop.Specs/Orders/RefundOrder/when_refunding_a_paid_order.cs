// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.RefundOrder.for_RefundOrder;

/// <summary>
/// Scenario E (command side).
/// Given an order has been paid and has not been refunded,
/// when a refund is issued,
/// then an OrderRefunded event is recorded for the amount that was paid.
/// </summary>
public class when_refunding_a_paid_order : Specification
{
    Slice<RefundOrder> _slice = null!;

    void Establish() => _slice = new Slice<RefundOrder>(new RefundOrder(Sample.OrderId, Sample.RefundReason)).GivenEvents(Sample.Placed, Sample.Discounted, Sample.Paid);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_succeed() => _slice.Then.ShouldBeSuccessful();

    [Fact] Task should_record_an_order_refunded_event() => _slice.Then.ShouldHaveAppendedEvent<OrderRefunded>(Sample.OrderId, e => e.Amount == Sample.AmountDue && e.Reason == Sample.RefundReason);
}
