// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;
using Shop.Orders.RefundOrder;
using Shop.Orders.ShipOrder;

namespace Shop.Orders;

[Passive]
[ReadModel]
public record OrderState(
    OrderId Id,
    [SetValue<OrderPlaced>(OrderStatus.Placed)]
    [SetValue<PaymentReceived>(OrderStatus.Paid)]
    [SetValue<OrderShipped>(OrderStatus.Shipped)]
    [SetValue<OrderRefunded>(OrderStatus.Refunded)] OrderStatus Status,
    [SetFrom<OrderPlaced>(nameof(OrderPlaced.Total))] Money Subtotal,
    [SetValue<DiscountApplied>(true)] bool HasDiscount,
    [SetFrom<OrderPlaced>(nameof(OrderPlaced.Total))]
    [SubtractFrom<DiscountApplied>(nameof(DiscountApplied.Amount))] Money AmountDue);
