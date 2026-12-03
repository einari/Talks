// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.CartsFinished;
using Shop.CartsFinished.AddItemToCart;
using Shop.CartsFinished.ChangeItemQuantity;
using Shop.CartsFinished.RemoveItemFromCart;

namespace Shop.Development;

public record CartFact(CartId CartId, DateTimeOffset Occurred, object Event, Guid CorrelationId = default);

public static class DemoCart
{
    public static readonly CartId CartId = new(Guid.Parse("c0a7f3e1-0000-4000-8000-000000000001"));

    // One cart, told in six facts over two days, each as its own piece of work (its own correlation id).
    // It ends with a single item: 2 x Value Coffee.
    public static IReadOnlyList<CartFact> Create(DateTimeOffset now)
    {
        CartFact[] facts =
        [
            new(CartId, now.AddHours(-52), new ItemAddedToCart("Organic Milk", 1)),
            new(CartId, now.AddHours(-51).AddMinutes(-40), new ItemAddedToCart("Premium Coffee", 1)),
            new(CartId, now.AddHours(-30), new ItemQuantityChanged("Premium Coffee", 2)),
            new(CartId, now.AddHours(-26), new ItemRemovedFromCart("Organic Milk")),
            new(CartId, now.AddHours(-9), new ItemAddedToCart("Value Coffee", 2)),
            new(CartId, now.AddHours(-2), new ItemRemovedFromCart("Premium Coffee")),
        ];

        return [.. facts.Select((fact, index) => fact with { CorrelationId = DemoHistory.DeterministicGuid(8_000_000 + index) })];
    }
}
