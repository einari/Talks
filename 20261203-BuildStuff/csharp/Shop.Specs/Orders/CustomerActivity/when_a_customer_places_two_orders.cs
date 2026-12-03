// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.PlaceOrder;

namespace Shop.Orders.CustomerActivity.for_CustomerActivityProjection;

/// <summary>
/// The fluent projection re-keys OrderPlaced by customer: two orders by the same customer become one row,
/// while a third customer's order stays apart.
/// </summary>
public class when_a_customer_places_two_orders : Specification
{
    static readonly CustomerId _other = new(Guid.Parse("0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0002"));
    ReadModelScenario<CustomerActivity> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<CustomerActivity>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed);
        await _scenario.Given.ForEventSource(OrderId.New()).Events(Sample.PlacedBelowThreshold);
        await _scenario.Given.ForEventSource(OrderId.New()).Events(new OrderPlaced(_other, [Sample.Sticker], 4.00m));
    }

    void Destroy() => _scenario.Dispose();

    CustomerActivity Ada => _scenario.InstanceForEventSourceId(Sample.CustomerId.Value.ToString())!;

    [Fact] void should_count_both_orders() => Ada.OrdersPlaced.ShouldEqual(2);

    [Fact] void should_add_up_what_was_ordered() => Ada.TotalOrdered.ShouldEqual(new Money(118.00m));

    [Fact] void should_keep_other_customers_apart() => _scenario.InstanceForEventSourceId(_other.Value.ToString())!.OrdersPlaced.ShouldEqual(1);
}
