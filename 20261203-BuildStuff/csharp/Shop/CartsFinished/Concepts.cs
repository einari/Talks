// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.CartsFinished;

public record CartId(Guid Value) : EventSourceId<Guid>(Value)
{
    public static implicit operator CartId(Guid value) => new(value);

    public static CartId New() => new(Guid.NewGuid());
}

public record Sku(string Value) : ConceptAs<string>(Value)
{
    public static implicit operator Sku(string value) => new(value);
}
