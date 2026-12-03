// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ShipOrder.for_ShipOrder;

/// <summary>An order that has not been paid cannot ship.</summary>
public class when_shipping_an_unpaid_order : Specification
{
    Slice<ShipOrder> _slice = null!;

    void Establish() => _slice = new Slice<ShipOrder>(new ShipOrder(Sample.OrderId, Sample.TrackingNumber)).GivenEvents(Sample.Placed);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected("An order must be paid before it is shipped.");

    [Fact] Task should_not_record_anything() => _slice.Then.ShouldNotHaveAppendedEvents(Sample.OrderId);
}
