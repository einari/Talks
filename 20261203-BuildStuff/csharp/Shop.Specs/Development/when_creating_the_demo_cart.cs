// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.CartsFinished.AddItemToCart;
using Shop.CartsFinished.RemoveItemFromCart;

namespace Shop.Development.for_DemoCart;

public class when_creating_the_demo_cart : Specification
{
    static readonly DateTimeOffset _now = new(2026, 12, 3, 9, 0, 0, TimeSpan.Zero);
    IReadOnlyList<CartFact> _facts = null!;

    void Because() => _facts = DemoCart.Create(_now);

    [Fact] void should_tell_the_story_in_six_facts() => _facts.Count.ShouldEqual(6);

    [Fact] void should_be_in_the_order_it_happened() => _facts.Select(f => f.Occurred).ShouldEqual(_facts.Select(f => f.Occurred).Order());

    [Fact] void should_give_every_fact_its_own_correlation_id() => _facts.Select(f => f.CorrelationId).Distinct().Count().ShouldEqual(6);

    [Fact] void should_be_spread_over_more_than_a_day() => (_facts[^1].Occurred - _facts[0].Occurred).TotalHours.ShouldBeGreaterThan(24d);

    [Fact] void should_start_with_the_organic_milk() => ((ItemAddedToCart)_facts[0].Event).Sku.Value.ShouldEqual("Organic Milk");

    [Fact] void should_end_by_removing_the_premium_coffee() => ((ItemRemovedFromCart)_facts[^1].Event).Sku.Value.ShouldEqual("Premium Coffee");
}
