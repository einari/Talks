// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Shop;
using AspNetCoreArcBuilderExtensions = Microsoft.AspNetCore.Builder.ArcBuilderExtensions;

// Arc turns the [Command] and [ReadModel] types into HTTP endpoints.
// Chronicle is the event store: commands append facts, projections turn them into read models.
// Event, read model and property names are stored in camelCase, the same as Direct and Studio.
var builder = WebApplication.CreateBuilder(args)
    .AddCratisArc(configureBuilder: arc => AspNetCoreArcBuilderExtensions.WithChronicle(arc, configureChronicleBuilder: chronicle => chronicle.WithCamelCaseNamingPolicy()))
    .AddCratisChronicle(options => options.EventStore = ShopEventStore.Name, configure: chronicle => chronicle.WithCamelCaseNamingPolicy());

builder.Services.AddControllers();
builder.Services.AddSingleton<Shop.Orders.NotifyShipment.IShipmentNotices, Shop.Orders.NotifyShipment.LoggedShipmentNotices>();

// Development only: gives the event log a month of history to explore. See Demo:SeedHistory in appsettings.json.
builder.Services.AddHostedService<Shop.Development.DemoHistorySeeder>();
builder.Services.AddHostedService<Shop.Development.DemoCartSeeder>();

var app = builder.Build();
app.UseRouting();
app.MapControllers();
app.UseCratisArc();
app.UseCratisChronicle();

await app.RunAsync().ConfigureAwait(false);
