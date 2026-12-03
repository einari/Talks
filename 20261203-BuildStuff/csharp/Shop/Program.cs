// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

using Scalar.AspNetCore;
using Shop;
using AspNetCoreArcBuilderExtensions = Microsoft.AspNetCore.Builder.ArcBuilderExtensions;

// Arc turns the [Command] and [ReadModel] types into HTTP endpoints.
// Chronicle is the event store: commands append facts, projections turn them into read models.
// Event, read model and property names are stored in camelCase, the same as Direct and Studio.
var builder = WebApplication.CreateBuilder(args)
    .AddCratisArc(configureBuilder: arc => AspNetCoreArcBuilderExtensions.WithChronicle(arc, configureChronicleBuilder: chronicle => chronicle.WithCamelCaseNamingPolicy()))
    .AddCratisChronicle(options => options.EventStore = ShopEventStore.Name, configure: chronicle => chronicle.WithCamelCaseNamingPolicy());

builder.Services.AddControllers();
builder.Services.AddOpenApi();
builder.Services.AddSingleton<Shop.Orders.NotifyShipment.IShipmentNotices, Shop.Orders.NotifyShipment.LoggedShipmentNotices>();

// Development only: gives the event log a month of history to explore. See Demo:SeedHistory in appsettings.json.
builder.Services.AddHostedService<Shop.Development.DemoHistorySeeder>();
builder.Services.AddHostedService<Shop.Development.DemoCartSeeder>();

var app = builder.Build();
app.UseRouting();

// OpenAPI document at /openapi/v1.json, browsable with Scalar at /scalar (same setup as Stage).
app.MapOpenApi();
app.MapScalarApiReference(options => options.WithDynamicBaseServerUrl());

app.MapControllers();
app.UseCratisArc();
app.UseCratisChronicle();

// Read-only event model explorer at /.cratis/event-model, built from the source of this project.
// This is a demo host that is not necessarily started in the Development environment, so a setting (Demo:EventModel) controls it instead.
if (app.Configuration.GetValue("Demo:EventModel", defaultValue: true))
{
    app.MapCratisEventModel();
}

await app.RunAsync().ConfigureAwait(false);
