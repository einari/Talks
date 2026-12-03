// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>Scenario B (read side): the discount is reflected and the total is reduced by it.</summary>
public class when_a_discount_has_been_applied : Specification
{
    ReadModelScenario<OrderReadModel> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderReadModel>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted);
    }

    void Destroy() => _scenario.Dispose();

    OrderReadModel Order => _scenario.InstanceForEventSourceId(Sample.OrderId)!;

    [Fact] void should_reflect_the_discount() => Order.Discount.ShouldEqual(Sample.Discount);

    [Fact] void should_reduce_the_total() => Order.Subtotal.ShouldEqual(Sample.Subtotal);
    [Fact] void should_reduce_the_total_total() => Order.Total.ShouldEqual(Sample.AmountDue);
}
