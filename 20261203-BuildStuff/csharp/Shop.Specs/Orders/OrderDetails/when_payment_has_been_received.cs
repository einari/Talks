// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>Scenario C (read side): the payment is reflected and the order becomes Paid.</summary>
public class when_payment_has_been_received : Specification
{
    ReadModelScenario<OrderReadModel> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderReadModel>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid);
    }

    void Destroy() => _scenario.Dispose();

    OrderReadModel Order => _scenario.InstanceForEventSourceId(Sample.OrderId)!;

    [Fact] void should_reflect_the_payment() => Order.AmountPaid.ShouldEqual(Sample.AmountDue);

    [Fact] void should_update_the_status() => Order.Status.ShouldEqual(OrderStatus.Paid);
    [Fact] void should_update_the_status_financialstatus() => Order.FinancialStatus.ShouldEqual(FinancialStatus.Paid);
}
