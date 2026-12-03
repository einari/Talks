// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Cratis.Chronicle.Testing.EventSequences;

namespace Shop.Orders.OrderDetails.for_OrderReadModel;

/// <summary>
/// Scenario F: rebuilding history.
/// Given an order with a complete event history and a read model built from it,
/// when the projection is rebuilt from the events,
/// then the read model matches the expected state and no event was modified.
/// </summary>
public class when_the_projection_is_rebuilt : Specification
{
    EventScenario _history = null!;
    ReadModelScenario<OrderReadModel> _before = null!;
    ReadModelScenario<OrderReadModel> _rebuilt = null!;
    IReadOnlyList<object> _eventsBefore = null!;
    IReadOnlyList<object> _eventsAfter = null!;

    async Task Establish()
    {
        _history = new EventScenario();
        await _history.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Shipped, Sample.Refunded);
        _eventsBefore = await ReadHistory();

        // The existing read model, built from the history as it happened.
        _before = new ReadModelScenario<OrderReadModel>();
        await _before.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Shipped, Sample.Refunded);
    }

    async Task Because()
    {
        // A rebuild is a fold of the stored facts into a fresh read model. Nothing is read from the old one.
        _rebuilt = new ReadModelScenario<OrderReadModel>();
        await _rebuilt.Given.ForEventSource(Sample.OrderId).Events([.. _eventsBefore]);
        _eventsAfter = await ReadHistory();
    }

    void Destroy()
    {
        _before.Dispose();
        _rebuilt.Dispose();
        _history.Dispose();
    }

    [Fact] void should_match_the_expected_state() => Order.Status.ShouldEqual(OrderStatus.Refunded);
    [Fact] void should_match_the_expected_state_financialstatus() => Order.FinancialStatus.ShouldEqual(FinancialStatus.Refunded);
    [Fact] void should_match_the_expected_state_subtotal() => Order.Subtotal.ShouldEqual(Sample.Subtotal);
    [Fact] void should_match_the_expected_state_discount() => Order.Discount.ShouldEqual(Sample.Discount);
    [Fact] void should_match_the_expected_state_total() => Order.Total.ShouldEqual(Sample.AmountDue);
    [Fact] void should_match_the_expected_state_amountpaid() => Order.AmountPaid.ShouldEqual(Sample.AmountDue);
    [Fact] void should_match_the_expected_state_amountrefunded() => Order.AmountRefunded.ShouldEqual(Sample.AmountDue);
    [Fact] void should_match_the_expected_state_trackingnumber() => Order.TrackingNumber.ShouldEqual(Sample.TrackingNumber);

    [Fact] void should_match_the_read_model_it_replaces() =>
        Describe(_rebuilt.InstanceForEventSourceId(Sample.OrderId)!).ShouldEqual(Describe(_before.InstanceForEventSourceId(Sample.OrderId)!));

    [Fact] void should_not_modify_any_historical_event() => _eventsAfter.Select(Describe).ShouldEqual(_eventsBefore.Select(Describe));

    [Fact] Task should_still_have_five_events() => _history.EventLog.ShouldHaveTailSequenceNumber(4UL);

    // Records holding collections compare by reference, so compare what they say instead.
    static string Describe(object value) => System.Text.Json.JsonSerializer.Serialize(value, value.GetType());

    OrderReadModel Order => _rebuilt.InstanceForEventSourceId(Sample.OrderId)!;

    async Task<IReadOnlyList<object>> ReadHistory() =>
        [.. (await _history.EventLog.GetFromSequenceNumber(EventSequenceNumber.First)).Select(e => e.Content)];
}
