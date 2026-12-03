// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.CartsFinished;
using Shop.CartsFinished.AddItemToCart;
using Shop.CartsFinished.ChangeItemQuantity;
using Shop.CartsFinished.RemoveItemFromCart;

namespace Shop.Development;

public record CartFact(CartId CartId, DateTimeOffset Occurred, object Event);

public static class DemoCart
{
    public static readonly CartId CartId = new(Guid.Parse("c0a7f3e1-0000-4000-8000-000000000001"));

    // One cart, told in six facts. It ends with a single item: 2 x Value Coffee.
    public static IReadOnlyList<CartFact> Create(DateTimeOffset now) =>
    [
        new(CartId, now.AddMinutes(-30), new ItemAddedToCart("Organic Milk", 1)),
        new(CartId, now.AddMinutes(-25), new ItemAddedToCart("Premium Coffee", 1)),
        new(CartId, now.AddMinutes(-20), new ItemQuantityChanged("Premium Coffee", 2)),
        new(CartId, now.AddMinutes(-15), new ItemRemovedFromCart("Organic Milk")),
        new(CartId, now.AddMinutes(-10), new ItemAddedToCart("Value Coffee", 2)),
        new(CartId, now.AddMinutes(-5), new ItemRemovedFromCart("Premium Coffee")),
    ];
}
