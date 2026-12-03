// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Development;

public partial class DemoCartSeeder(IEventLog eventLog, IConfiguration configuration, TimeProvider clock, ILogger<DemoCartSeeder> logger) : BackgroundService
{
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        if (!configuration.GetValue("Demo:SeedHistory", defaultValue: true))
        {
            return;
        }

        if (await eventLog.HasEventsFor(DemoCart.CartId).ConfigureAwait(false))
        {
            LogAlreadySeeded(logger);
            return;
        }

        var facts = DemoCart.Create(clock.GetUtcNow());
        LogAppending(logger, facts.Count);

        foreach (var fact in facts)
        {
            var result = await eventLog.Append(fact.CartId, fact.Event, correlationId: fact.CorrelationId, occurred: fact.Occurred).ConfigureAwait(false);
            if (!result.IsSuccess)
            {
                LogCouldNotAppend(logger, fact.Event.GetType().Name, string.Join("; ", result.Errors));
                return;
            }
        }
    }

    [LoggerMessage(Level = LogLevel.Information, Message = "Demo cart is already in the event log; leaving it alone")]
    private static partial void LogAlreadySeeded(ILogger logger);

    [LoggerMessage(Level = LogLevel.Information, Message = "Appending {Count} facts of demo cart history")]
    private static partial void LogAppending(ILogger logger, int count);

    [LoggerMessage(Level = LogLevel.Error, Message = "Could not append {Event} for the demo cart: {Errors}")]
    private static partial void LogCouldNotAppend(ILogger logger, string @event, string errors);
}
