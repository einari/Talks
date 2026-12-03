// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.OrderDetails;
using Shop.Orders.ShipOrder;

namespace Shop.Orders.NotifyShipment;

/// <summary>The outside world the reactor talks to. The demo only logs; a real one would send an email.</summary>
public interface IShipmentNotices
{
    /// <summary>Tell a customer their order is on its way.</summary>
    Task Send(CustomerId customer, OrderId order, string trackingNumber);
}

/// <summary>Writes the notice to the log instead of sending it.</summary>
public partial class LoggedShipmentNotices(ILogger<LoggedShipmentNotices> logger) : IShipmentNotices
{
    /// <inheritdoc/>
    public Task Send(CustomerId customer, OrderId order, string trackingNumber)
    {
        LogNotice(logger, customer.Value, order.Value, trackingNumber);
        return Task.CompletedTask;
    }

    [LoggerMessage(Level = LogLevel.Information, Message = "Shipment notice to customer {Customer}: order {Order} is on its way, tracking {Tracking}")]
    private static partial void LogNotice(ILogger logger, Guid customer, Guid order, string tracking);
}

/// <summary>
/// An effect that follows a fact. Projections fold and can be rebuilt as often as we like, so they must not send email;
/// a reactor acts, and <c>[OnceOnly]</c> keeps a replay of history from telling the customer twice.
/// </summary>
[Reactor("shipment-notice")]
[OnceOnly]
public class ShipmentNotice(IShipmentNotices notices) : IReactor
{
    /// <summary>React to OrderShipped. The order read model is loaded by the event's source id, so we know who to tell.</summary>
    public Task Shipped(OrderShipped shipped, OrderReadModel order) =>
        notices.Send(order.CustomerId, order.Id, shipped.TrackingNumber);
}
