// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Cratis.Chronicle.Keys;
using Shop.CartsFinished.AddItemToCart;
using Shop.CartsFinished.ChangeItemQuantity;
using Shop.CartsFinished.RemoveItemFromCart;
using Shop.Orders;

namespace Shop.CartsFinished.CartView;

[ReadModel]
[FromEvent<ItemAddedToCart>]
public record Cart(
    CartId Id,
    [ChildrenFrom<ItemAddedToCart>(key: nameof(ItemAddedToCart.Sku))]
    [RemovedWith<ItemRemovedFromCart>(key: nameof(ItemRemovedFromCart.Sku))]
    IEnumerable<CartItem> Items)
{
    public static async Task<Cart?> CartById(CartId id, IReadModels readModels) =>
        await readModels.GetInstanceById<Cart>(id.Value).ConfigureAwait(false);
}

[FromEvent<ItemQuantityChanged>(key: nameof(ItemQuantityChanged.Sku))]
public record CartItem([Key] Sku Sku, Quantity Quantity);
