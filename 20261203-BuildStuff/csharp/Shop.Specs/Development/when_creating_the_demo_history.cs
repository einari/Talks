// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.ApplyDiscount;
using Shop.Orders.PlaceOrder;
using Shop.Orders.ReceivePayment;

namespace Shop.Development.for_DemoHistory;

public class when_creating_the_demo_history : Specification
{
    static readonly DateTimeOffset _now = new(2026, 12, 3, 9, 0, 0, TimeSpan.Zero);
    IReadOnlyList<HistoricFact> _facts = null!;

    void Because() => _facts = DemoHistory.Create(_now);

    [Fact] void should_tell_the_story_of_many_orders() => _facts.Select(f => f.OrderId).Distinct().Count().ShouldEqual(36);

    [Fact] void should_be_in_the_order_it_happened() => _facts.Select(f => f.Occurred).ShouldEqual(_facts.Select(f => f.Occurred).Order());

    [Fact] void should_not_contain_facts_from_the_future() => _facts.All(f => f.Occurred <= _now).ShouldBeTrue();

    [Fact] void should_start_every_order_with_its_placement() =>
        _facts.GroupBy(f => f.OrderId).All(order => order.First().Event is OrderPlaced).ShouldBeTrue();

    [Fact] void should_only_take_payment_for_what_was_due() =>
        _facts.GroupBy(f => f.OrderId).All(order =>
        {
            var placed = order.Select(f => f.Event).OfType<OrderPlaced>().Single();
            var discount = order.Select(f => f.Event).OfType<DiscountApplied>().SingleOrDefault()?.Amount.Value ?? 0m;
            return order.Select(f => f.Event).OfType<PaymentReceived>().All(p => p.Amount.Value == placed.Total.Value - discount);
        }).ShouldBeTrue();

    [Fact] void should_give_every_fact_its_own_correlation_id() => _facts.Select(f => f.CorrelationId).Distinct().Count().ShouldEqual(_facts.Count);

    [Fact] void should_be_the_same_every_time() => DemoHistory.Create(_now).Count.ShouldEqual(_facts.Count);

    [Fact] void should_leave_some_orders_in_flight() =>
        _facts.GroupBy(f => f.OrderId).Count(order => order.Last().Event is OrderPlaced or PaymentReceived).ShouldBeGreaterThan(3);
}
