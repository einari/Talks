// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using System.Globalization;
using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;
using Shop.Orders.RefundOrder;
using Shop.Orders.ShipOrder;

namespace Shop.Orders.OrderTimeline;

public record TimelineEntry(string What, DateTimeOffset At, string Detail);

[ReadModel]
public record OrderTimeline(OrderId Id, IReadOnlyList<TimelineEntry> Entries)
{
    public static async Task<OrderTimeline?> TimelineForOrder(OrderId id, IReadModels readModels) =>
        await readModels.GetInstanceById<OrderTimeline>(id.Value).ConfigureAwait(false);

    public static OrderTimeline Reduce(OrderPlaced placed, OrderTimeline? current, EventContext context) =>
        Fold.Add(current, context, "Placed", string.Create(CultureInfo.InvariantCulture, $"{placed.Lines.Sum(line => line.Quantity.Value)} items, {placed.Total.Value:0.00}"));

    public static OrderTimeline Reduce(DiscountApplied discount, OrderTimeline? current, EventContext context) =>
        Fold.Add(current, context, "Discounted", $"{discount.Percentage:0.##}% off, saving {discount.Amount.Value:0.00}");

    public static OrderTimeline Reduce(PaymentReceived payment, OrderTimeline? current, EventContext context) =>
        Fold.Add(current, context, "Paid", $"{payment.Amount.Value:0.00}");

    public static OrderTimeline Reduce(OrderShipped shipped, OrderTimeline? current, EventContext context) =>
        Fold.Add(current, context, "Shipped", $"tracking {shipped.TrackingNumber}");

    public static OrderTimeline Reduce(OrderRefunded refunded, OrderTimeline? current, EventContext context) =>
        Fold.Add(current, context, "Refunded", $"{refunded.Amount.Value:0.00} — {refunded.Reason}");
}

internal static class Fold
{
    public static OrderTimeline Add(OrderTimeline? current, EventContext context, string what, string detail) =>
        new(
            new OrderId(Guid.Parse(context.EventSourceId.Value)),
            [.. current?.Entries ?? [], new TimelineEntry(what, context.Occurred, detail)]);
}
