// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.PlaceOrder;

namespace Shop.Orders.CustomerActivity;

/// <summary>
/// A different view of the same facts: one row per customer instead of one per order.
/// OrderPlaced is keyed by the order, so this projection re-keys it by the customer.
/// </summary>
[ReadModel]
public record CustomerActivity(CustomerId Id, int OrdersPlaced, Money TotalOrdered, DateTimeOffset FirstOrderAt, DateTimeOffset LastOrderAt)
{
    /// <summary>The query: how active is this customer?</summary>
    public static async Task<CustomerActivity?> ActivityForCustomer(CustomerId id, IReadModels readModels) =>
        await readModels.GetInstanceById<CustomerActivity>(id.Value).ConfigureAwait(false);

    /// <summary>The query: every customer, for the leaderboard.</summary>
    public static async Task<IEnumerable<CustomerActivity>> AllCustomers(IReadModels readModels) =>
        (await readModels.GetInstances<CustomerActivity>().ConfigureAwait(false)).OrderByDescending(customer => customer.TotalOrdered.Value);
}

/// <summary>
/// The same declaration as the attributes on <c>OrderReadModel</c>, written with the fluent builder.
/// Reach for it when the mapping needs more than an attribute can say — here, a key taken from the event payload.
/// </summary>
public class CustomerActivityProjection : IProjectionFor<CustomerActivity>
{
    /// <inheritdoc/>
    public void Define(IProjectionBuilderFor<CustomerActivity> builder) => builder
        .From<OrderPlaced>(from => from
            .UsingKey(placed => placed.CustomerId)
            .Increment(activity => activity.OrdersPlaced)
            .Add(activity => activity.TotalOrdered).With(placed => placed.Total)
            .SetOnce(activity => activity.FirstOrderAt).ToEventContextProperty(context => context.Occurred)
            .Set(activity => activity.LastOrderAt).ToEventContextProperty(context => context.Occurred));
}
