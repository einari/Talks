// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ShipOrder.for_ShipOrder;

/// <summary>
/// Scenario D (command side).
/// Given an order has been paid,
/// when the order is shipped,
/// then an OrderShipped event is recorded.
/// </summary>
public class when_shipping_a_paid_order : Specification
{
    Slice<ShipOrder> _slice = null!;

    void Establish() => _slice = new Slice<ShipOrder>(new ShipOrder(Sample.OrderId, Sample.TrackingNumber)).GivenEvents(Sample.Placed, Sample.Discounted, Sample.Paid);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_succeed() => _slice.Then.ShouldBeSuccessful();

    [Fact] Task should_record_an_order_shipped_event() => _slice.Then.ShouldHaveAppendedEvent<OrderShipped>(Sample.OrderId, e => e.TrackingNumber == Sample.TrackingNumber);
}
