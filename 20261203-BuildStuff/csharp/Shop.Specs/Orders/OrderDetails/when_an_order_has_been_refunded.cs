// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>Scenario E (read side): the refund is reflected and the financial status is Refunded.</summary>
public class when_an_order_has_been_refunded : Specification
{
    ReadModelScenario<OrderReadModel> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderReadModel>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Refunded);
    }

    void Destroy() => _scenario.Dispose();

    OrderReadModel Order => _scenario.InstanceForEventSourceId(Sample.OrderId)!;

    [Fact] void should_reflect_the_refund() => Order.AmountRefunded.ShouldEqual(Sample.AmountDue);

    [Fact] void should_update_the_financial_status() => Order.Status.ShouldEqual(OrderStatus.Refunded);
    [Fact] void should_update_the_financial_status_financialstatus() => Order.FinancialStatus.ShouldEqual(FinancialStatus.Refunded);
}
