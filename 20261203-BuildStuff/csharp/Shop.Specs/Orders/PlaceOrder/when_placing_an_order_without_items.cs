// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.PlaceOrder.for_PlaceOrder;

/// <summary>Validation refuses an order with nothing in it, and nothing is recorded.</summary>
public class when_placing_an_order_without_items : Specification
{
    Slice<PlaceOrder> _slice = null!;

    void Establish() => _slice = new Slice<PlaceOrder>(new PlaceOrder(Sample.OrderId, Sample.CustomerId, []));

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected("An order needs at least one item.");

    [Fact] Task should_not_record_anything() => _slice.Then.ShouldNotHaveAppendedEvents();
}
