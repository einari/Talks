// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders;

namespace Shop.CartsFinished.ChangeItemQuantity;

[EventType]
public record ItemQuantityChanged(Sku Sku, Quantity Quantity);

[Command]
public record ChangeItemQuantity(CartId CartId, Sku Sku, Quantity Quantity)
{
    public ItemQuantityChanged Handle() => new(Sku, Quantity);
}

public class ChangeItemQuantityValidator : CommandValidator<ChangeItemQuantity>
{
    public ChangeItemQuantityValidator() =>
        RuleFor(command => command.Quantity).GreaterThan(0).WithMessage("Quantity must be at least one.");
}
