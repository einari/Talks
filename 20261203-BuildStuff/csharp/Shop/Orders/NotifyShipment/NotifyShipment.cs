// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.OrderDetails;
using Shop.Orders.ShipOrder;

namespace Shop.Orders.NotifyShipment;

public interface IShipmentNotices
{
    Task Send(CustomerId customer, OrderId order, string trackingNumber);
}

public partial class LoggedShipmentNotices(ILogger<LoggedShipmentNotices> logger) : IShipmentNotices
{
    public Task Send(CustomerId customer, OrderId order, string trackingNumber)
    {
        LogNotice(logger, customer.Value, order.Value, trackingNumber);
        return Task.CompletedTask;
    }

    [LoggerMessage(Level = LogLevel.Information, Message = "Shipment notice to customer {Customer}: order {Order} is on its way, tracking {Tracking}")]
    private static partial void LogNotice(ILogger logger, Guid customer, Guid order, string tracking);
}

[Reactor("shipment-notice")]
[OnceOnly]
public class ShipmentNotice(IShipmentNotices notices) : IReactor
{
    public Task Shipped(OrderShipped shipped, OrderReadModel order) =>
        notices.Send(order.CustomerId, order.Id, shipped.TrackingNumber);
}
