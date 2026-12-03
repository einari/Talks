// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.PlaceOrder;

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>
/// Scenario A (read side).
/// Given OrderPlaced, the projection creates the order read model with the status Placed.
/// </summary>
public class when_an_order_has_been_placed : Specification
{
    ReadModelScenario<OrderReadModel> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderReadModel>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed);
    }

    void Destroy() => _scenario.Dispose();

    OrderReadModel Order => _scenario.InstanceForEventSourceId(Sample.OrderId)!;

    [Fact] void should_create_the_read_model() => Order.CustomerId.ShouldEqual(Sample.CustomerId);
    [Fact] void should_create_the_read_model_subtotal() => Order.Subtotal.ShouldEqual(Sample.Subtotal);

    [Fact] void should_have_the_status_placed() => Order.Status.ShouldEqual(OrderStatus.Placed);
    [Fact] void should_have_the_status_placed_financialstatus() => Order.FinancialStatus.ShouldEqual(FinancialStatus.Unpaid);

    [Fact] void should_owe_the_full_total() => Order.Total.ShouldEqual(Sample.Subtotal);
}
