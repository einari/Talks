// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders;

namespace Shop.CartsFinished.AddItemToCart;

[EventType]
public record ItemAddedToCart(Sku Sku, Quantity Quantity);

[Command]
public record AddItemToCart(CartId CartId, Sku Sku, Quantity Quantity)
{
    public ItemAddedToCart Handle() => new(Sku, Quantity);
}

public class AddItemToCartValidator : CommandValidator<AddItemToCart>
{
    public AddItemToCartValidator()
    {
        RuleFor(command => command.Sku).NotEmpty().WithMessage("A SKU is required.");
        RuleFor(command => command.Quantity).GreaterThan(0).WithMessage("Quantity must be at least one.");
    }
}
