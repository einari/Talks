// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.CartsFinished.RemoveItemFromCart;

[EventType]
public record ItemRemovedFromCart(Sku Sku);

[Command]
public record RemoveItemFromCart(CartId CartId, Sku Sku)
{
    public ItemRemovedFromCart Handle() => new(Sku);
}
