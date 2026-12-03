// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.PlaceOrder.for_PlaceOrder;

/// <summary>
/// Scenario A (command side).
/// Given a customer who selected two items with valid prices,
/// when the customer places the order,
/// then an OrderPlaced event is recorded with the order's details.
/// </summary>
public class when_placing_an_order : Specification
{
    Slice<PlaceOrder> _slice = null!;

    void Establish() => _slice = new Slice<PlaceOrder>(new PlaceOrder(Sample.OrderId, Sample.CustomerId, Sample.Lines));

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_succeed() => _slice.Then.ShouldBeSuccessful();

    [Fact] Task should_record_an_order_placed_event() => _slice.Then.ShouldHaveAppendedEvent<OrderPlaced>(Sample.OrderId);

    [Fact] Task should_record_the_customer() => _slice.Then.ShouldHaveAppendedEvent<OrderPlaced>(Sample.OrderId, e => e.CustomerId == Sample.CustomerId);

    [Fact] Task should_record_both_items() => _slice.Then.ShouldHaveAppendedEvent<OrderPlaced>(Sample.OrderId, e => e.Lines.SequenceEqual(Sample.Lines));

    [Fact] Task should_record_the_total_amount() => _slice.Then.ShouldHaveAppendedEvent<OrderPlaced>(Sample.OrderId, e => e.Total == Sample.Subtotal);
}
