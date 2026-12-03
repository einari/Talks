// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders;
using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;
using Shop.Orders.RefundOrder;
using Shop.Orders.ShipOrder;

namespace Shop;

/// <summary>
/// The sample data every language implementation shares (see /shared/sample-data.json).
/// Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
/// </summary>
public static class Sample
{
    public static readonly OrderId OrderId = new(Guid.Parse("6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"));
    public static readonly CustomerId CustomerId = new(Guid.Parse("0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001"));

    public static readonly OrderLine Keyboard = new("KB-100", "Mechanical keyboard", 1, 89.00m);
    public static readonly OrderLine Cable = new("CB-200", "USB-C cable", 2, 12.50m);
    public static readonly OrderLine Sticker = new("ST-300", "Sticker", 1, 4.00m);

    public static IEnumerable<OrderLine> Lines => [Keyboard, Cable];

    public static readonly Money Subtotal = 114.00m;
    public static readonly Money Discount = 11.40m;
    public static readonly Money AmountDue = 102.60m;
    public const string TrackingNumber = "TRK-0001";
    public const string RefundReason = "Arrived damaged";

    public static OrderPlaced Placed => new(CustomerId, Lines, Subtotal);
    public static OrderPlaced PlacedBelowThreshold => new(CustomerId, [Sticker], 4.00m);
    public static DiscountApplied Discounted => new(10m, Discount);
    public static PaymentReceived Paid => new(AmountDue);
    public static OrderShipped Shipped => new(TrackingNumber);
    public static OrderRefunded Refunded => new(AmountDue, RefundReason);
}
