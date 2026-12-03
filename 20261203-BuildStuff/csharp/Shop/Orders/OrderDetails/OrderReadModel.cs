// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;
using Shop.Orders.RefundOrder;
using Shop.Orders.ShipOrder;

namespace Shop.Orders.OrderDetails;

/// <summary>
/// The read model: a derived view of an order, rebuilt from its facts whenever the projection changes.
/// Each <c>[FromEvent]</c> says which facts feed it, and same-named properties are mapped by themselves; the few
/// property attributes left are the ones that calculate. Nothing here decides anything.
/// </summary>
[ReadModel]
[FromEvent<OrderPlaced>]
[FromEvent<DiscountApplied>]
[FromEvent<PaymentReceived>]
[FromEvent<OrderShipped>]
[FromEvent<OrderRefunded>]
#pragma warning disable CHR0025 // Total starts from OrderPlaced.Total by name, then DiscountApplied subtracts: intended.
public record OrderReadModel(
    OrderId Id,
    CustomerId CustomerId,
    IEnumerable<OrderLine> Lines,
    [SetFrom<OrderPlaced>(nameof(OrderPlaced.Total))] Money Subtotal,
    [SetFrom<DiscountApplied>(nameof(DiscountApplied.Amount))] Money Discount,
    [SubtractFrom<DiscountApplied>(nameof(DiscountApplied.Amount))] Money Total,
    [AddFrom<PaymentReceived>(nameof(PaymentReceived.Amount))] Money AmountPaid,
    [AddFrom<OrderRefunded>(nameof(OrderRefunded.Amount))] Money AmountRefunded,
    [SetValue<OrderPlaced>(OrderStatus.Placed)]
    [SetValue<PaymentReceived>(OrderStatus.Paid)]
    [SetValue<OrderShipped>(OrderStatus.Shipped)]
    [SetValue<OrderRefunded>(OrderStatus.Refunded)] OrderStatus Status,
    [SetValue<OrderPlaced>(FinancialStatus.Unpaid)]
    [SetValue<PaymentReceived>(FinancialStatus.Paid)]
    [SetValue<OrderRefunded>(FinancialStatus.Refunded)] FinancialStatus FinancialStatus,
    [SetFromContext<OrderPlaced>(nameof(EventContext.Occurred))] DateTimeOffset PlacedAt,
    string? TrackingNumber,
    [SetFromContext<OrderShipped>(nameof(EventContext.Occurred))] DateTimeOffset? ShippedAt)
{
    /// <summary>The query: one order by its id.</summary>
    public static async Task<OrderReadModel?> OrderById(OrderId id, IReadModels readModels) =>
        await readModels.GetInstanceById<OrderReadModel>(id.Value).ConfigureAwait(false);

    /// <summary>The query: every order.</summary>
    public static async Task<IEnumerable<OrderReadModel>> AllOrders(IReadModels readModels) =>
        await readModels.GetInstances<OrderReadModel>().ConfigureAwait(false);
}
#pragma warning restore CHR0025
