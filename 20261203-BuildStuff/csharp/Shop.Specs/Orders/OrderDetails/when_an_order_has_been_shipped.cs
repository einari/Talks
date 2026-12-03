// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>Scenario D (read side): the shipment is reflected.</summary>
public class when_an_order_has_been_shipped : Specification
{
    ReadModelScenario<OrderReadModel> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderReadModel>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Shipped);
    }

    void Destroy() => _scenario.Dispose();

    OrderReadModel Order => _scenario.InstanceForEventSourceId(Sample.OrderId)!;

    [Fact] void should_have_the_status_shipped() => Order.Status.ShouldEqual(OrderStatus.Shipped);

    [Fact] void should_have_the_tracking_number() => Order.TrackingNumber.ShouldEqual(Sample.TrackingNumber);
}
