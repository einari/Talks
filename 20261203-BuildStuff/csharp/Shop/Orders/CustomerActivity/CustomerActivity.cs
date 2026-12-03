// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop.Orders.PlaceOrder;

namespace Shop.Orders.CustomerActivity;

[ReadModel]
public record CustomerActivity(CustomerId Id, int OrdersPlaced, Money TotalOrdered, DateTimeOffset FirstOrderAt, DateTimeOffset LastOrderAt)
{
    public static async Task<CustomerActivity?> ActivityForCustomer(CustomerId id, IReadModels readModels) =>
        await readModels.GetInstanceById<CustomerActivity>(id.Value).ConfigureAwait(false);

    public static async Task<IEnumerable<CustomerActivity>> AllCustomers(IReadModels readModels) =>
        (await readModels.GetInstances<CustomerActivity>().ConfigureAwait(false)).OrderByDescending(customer => customer.TotalOrdered.Value);
}

public class CustomerActivityProjection : IProjectionFor<CustomerActivity>
{
    public void Define(IProjectionBuilderFor<CustomerActivity> builder) => builder
        .From<OrderPlaced>(from => from
            .UsingKey(placed => placed.CustomerId)
            .Increment(activity => activity.OrdersPlaced)
            .Add(activity => activity.TotalOrdered).With(placed => placed.Total)
            .SetOnce(activity => activity.FirstOrderAt).ToEventContextProperty(context => context.Occurred)
            .Set(activity => activity.LastOrderAt).ToEventContextProperty(context => context.Occurred));
}
