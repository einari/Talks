// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using System.Globalization;
using Shop.Orders;
using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;
using Shop.Orders.RefundOrder;
using Shop.Orders.ShipOrder;

namespace Shop.Development;

/// <summary>One fact, and when it happened.</summary>
public record HistoricFact(OrderId OrderId, DateTimeOffset Occurred, object Event);

/// <summary>
/// Thirty days of trading, generated deterministically so every run (and every rerun) tells the same story.
/// Old orders have lived their whole life, recent ones are still in flight, some were abandoned, some were refunded.
/// The facts are the real ones the slices produce — nothing here is written to a read model.
/// </summary>
public static class DemoHistory
{
    /// <summary>The order of the sample data every language shares. It is always the first order, and it lives a full life.</summary>
    public static readonly OrderId AdaOrder = new(Guid.Parse("6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"));

    private const int Days = 30;
    private const int Orders = 36;

    private static readonly (string Id, string Name, decimal Price)[] _catalog =
    [
        ("KB-100", "Mechanical keyboard", 89.00m),
        ("CB-200", "USB-C cable", 12.50m),
        ("MN-400", "4K monitor", 329.00m),
        ("LS-500", "Laptop stand", 45.00m),
        ("WC-600", "Webcam", 59.90m),
        ("DM-700", "Desk mat", 24.00m),
        ("HP-800", "Noise-cancelling headphones", 199.00m),
        ("ST-300", "Sticker pack", 4.00m),
        ("MS-900", "Ergonomic mouse", 69.00m),
        ("DK-950", "Docking station", 149.00m),
    ];

    private static readonly CustomerId _ada = new(Guid.Parse("0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001"));

    /// <summary>Create the whole history, oldest fact first, ending no later than <paramref name="now"/>.</summary>
    public static IReadOnlyList<HistoricFact> Create(DateTimeOffset now)
    {
        var random = new Random(2026);
        var facts = new List<HistoricFact>();
        var start = now.AddDays(-Days);

        for (var index = 0; index < Orders; index++)
        {
            var orderId = index == 0 ? AdaOrder : new OrderId(DeterministicGuid(index));
            var customer = index == 0 ? _ada : new CustomerId(DeterministicGuid(1000 + random.Next(8)));
            var lines = index == 0
                ? [Line(0, 1), Line(1, 2)]
                : Enumerable.Range(0, random.Next(1, 4)).Select(_ => Line(random.Next(_catalog.Length), random.Next(1, 4))).DistinctBy(l => l.ProductId).ToArray();

            var placedAt = start.AddHours(((double)index * Days * 24 / Orders) + random.Next(0, 10));
            var placed = new OrderPlaced(customer, lines, new Money(lines.Sum(l => l.LineTotal.Value)));
            facts.Add(new(orderId, placedAt, placed));

            // What happens next is decided by the shape of the order and by how long ago it was placed.
            var abandoned = index % 8 == 5;
            var refundBeforeShipping = index % 9 == 4;
            var refundAfterShipping = index % 6 == 3;
            var wantsDiscount = index == 0 || index % 3 != 1;

            var at = placedAt;
            var due = placed.Total;

            if (wantsDiscount && placed.Total.Value >= DiscountPolicy.EligibleFrom && Next(ref at, random.Next(1, 90), TimeSpan.FromMinutes(1), now))
            {
                var discount = new DiscountApplied(DiscountPolicy.Percentage, DiscountPolicy.AmountFor(placed.Total));
                facts.Add(new(orderId, at, discount));
                due = new Money(due.Value - discount.Amount.Value);
            }

            if (abandoned || !Next(ref at, random.Next(30, 60 * 24 * 3), TimeSpan.FromMinutes(1), now))
            {
                continue;
            }

            facts.Add(new(orderId, at, new PaymentReceived(due)));

            if (refundBeforeShipping && Next(ref at, random.Next(60, 60 * 48), TimeSpan.FromMinutes(1), now))
            {
                facts.Add(new(orderId, at, new OrderRefunded(due, "Changed my mind")));
                continue;
            }

            if (!Next(ref at, random.Next(60 * 12, 60 * 24 * 4), TimeSpan.FromMinutes(1), now))
            {
                continue;
            }

            facts.Add(new(orderId, at, new OrderShipped(string.Create(CultureInfo.InvariantCulture, $"TRK-{index + 1:0000}"))));

            if (refundAfterShipping && Next(ref at, random.Next(60 * 24, 60 * 24 * 5), TimeSpan.FromMinutes(1), now))
            {
                facts.Add(new(orderId, at, new OrderRefunded(due, index % 12 == 3 ? "Arrived damaged" : "Not as described")));
            }
        }

        return [.. facts.OrderBy(fact => fact.Occurred)];
    }

    private static OrderLine Line(int product, int quantity)
    {
        var (id, name, price) = _catalog[product];
        return new OrderLine(id, name, quantity, price);
    }

    /// <summary>Move time forward by some minutes, but only if the fact would already have happened.</summary>
    private static bool Next(ref DateTimeOffset at, int minutes, TimeSpan margin, DateTimeOffset now)
    {
        var candidate = at.AddMinutes(minutes);
        if (candidate > now - margin)
        {
            return false;
        }

        at = candidate;
        return true;
    }

    private static Guid DeterministicGuid(int seed)
    {
        var bytes = new byte[16];
        new Random(seed).NextBytes(bytes);
        return new Guid(bytes);
    }
}
