// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ReceivePayment.for_ReceivePayment;

/// <summary>
/// Scenario C (command side).
/// Given an order has been placed with an outstanding amount (after its discount),
/// when payment is received,
/// then a PaymentReceived event is recorded.
/// </summary>
public class when_receiving_payment : Specification
{
    Slice<ReceivePayment> _slice = null!;

    void Establish() => _slice = new Slice<ReceivePayment>(new ReceivePayment(Sample.OrderId, Sample.AmountDue)).GivenEvents(Sample.Placed, Sample.Discounted);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_succeed() => _slice.Then.ShouldBeSuccessful();

    [Fact] Task should_record_a_payment_received_event() => _slice.Then.ShouldHaveAppendedEvent<PaymentReceived>(Sample.OrderId, e => e.Amount == Sample.AmountDue);
}
