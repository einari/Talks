// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Cratis.Chronicle.Testing.Reactors;
using Microsoft.Extensions.DependencyInjection;
using Shop.Orders.OrderDetails;
using Shop.Orders.PlaceOrder;

namespace Shop.Orders.NotifyShipment.for_ShipmentNotice;

/// <summary>When OrderShipped is recorded, the customer is told once — and a redelivery does not tell them again.</summary>
public class when_an_order_has_been_shipped : Specification
{
    sealed class RecordingNotices : IShipmentNotices
    {
        public List<(CustomerId Customer, OrderId Order, string Tracking)> Sent { get; } = [];

        public Task Send(CustomerId customer, OrderId order, string trackingNumber)
        {
            Sent.Add((customer, order, trackingNumber));
            return Task.CompletedTask;
        }
    }

    readonly RecordingNotices _notices = new();
    ReactorScenario<ShipmentNotice> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReactorScenario<ShipmentNotice>(services => services.AddSingleton<IShipmentNotices>(_notices));
        var order = new OrderReadModel(Sample.OrderId, Sample.CustomerId, Sample.Lines, Sample.Subtotal, Sample.Discount, Sample.AmountDue, Sample.AmountDue, 0m, OrderStatus.Shipped, FinancialStatus.Paid, DateTimeOffset.UnixEpoch, Sample.TrackingNumber, DateTimeOffset.UnixEpoch);
        _scenario.Given.ForEventSource(Sample.OrderId).ReadModel(order);
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Shipped);
    }

    void Destroy() => _scenario.Dispose();

    [Fact] void should_send_one_notice() => _notices.Sent.Count.ShouldEqual(1);

    [Fact] void should_tell_the_right_customer() => _notices.Sent[0].Customer.ShouldEqual(Sample.CustomerId);

    [Fact] void should_include_the_tracking_number() => _notices.Sent[0].Tracking.ShouldEqual(Sample.TrackingNumber);
}
