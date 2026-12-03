// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Cratis.Chronicle.Testing.EventSequences;

namespace Shop.Orders.OrderTimeline.for_OrderTimeline;

/// <summary>The reducer folds the whole history into a story, in the order things happened.</summary>
public class when_an_order_has_lived_its_life : Specification
{
    ReadModelScenario<OrderTimeline> _scenario = null!;

    async Task Establish()
    {
        _scenario = new ReadModelScenario<OrderTimeline>();
        await _scenario.Given.ForEventSource(Sample.OrderId).Events(Sample.Placed, Sample.Discounted, Sample.Paid, Sample.Shipped, Sample.Refunded);
    }

    void Destroy() => _scenario.Dispose();

    IReadOnlyList<TimelineEntry> Entries => _scenario.InstanceForEventSourceId(Sample.OrderId)!.Entries;

    [Fact] void should_tell_five_chapters() => Entries.Count.ShouldEqual(5);

    [Fact] void should_tell_them_in_order() => Entries.Select(e => e.What).ShouldEqual(["Placed", "Discounted", "Paid", "Shipped", "Refunded"]);

    [Fact] void should_say_what_was_saved() => Entries[1].Detail.ShouldEqual("10% off, saving 11.40");

    [Fact] void should_say_why_it_was_refunded() => Entries[4].Detail.ShouldContain("Arrived damaged");
}
