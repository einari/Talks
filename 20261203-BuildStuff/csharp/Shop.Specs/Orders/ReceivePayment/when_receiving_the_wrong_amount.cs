// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Orders.ReceivePayment.for_ReceivePayment;

/// <summary>The discount is part of the history, so paying the undiscounted total is refused.</summary>
public class when_receiving_the_wrong_amount : Specification
{
    Slice<ReceivePayment> _slice = null!;

    void Establish() => _slice = new Slice<ReceivePayment>(new ReceivePayment(Sample.OrderId, Sample.Subtotal)).GivenEvents(Sample.Placed, Sample.Discounted);

    async Task Because() => await _slice.Run();

    async Task Destroy() => await _slice.DisposeAsync();

    [Fact] void should_be_rejected() => _slice.Then.ShouldBeRejected("Payment must be exactly the outstanding amount, 102.60.");

    [Fact] Task should_not_record_anything() => _slice.Then.ShouldNotHaveAppendedEvents(Sample.OrderId);
}
