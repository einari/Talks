// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Development;

public partial class DemoHistorySeeder(IServiceScopeFactory scopeFactory, IConfiguration configuration, TimeProvider clock, ILogger<DemoHistorySeeder> logger) : BackgroundService
{
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        // IEventLog is scoped, so it cannot be injected into this singleton hosted service. Yield first so the host
        // finishes starting (and the Chronicle client connects and registers its event types) before the seeding begins.
        await Task.Yield();
        using var scope = scopeFactory.CreateScope();
        var eventLog = scope.ServiceProvider.GetRequiredService<IEventLog>();

        if (!configuration.GetValue("Demo:SeedHistory", defaultValue: true))
        {
            return;
        }

        if (await eventLog.HasEventsFor(DemoHistory.AdaOrder).ConfigureAwait(false))
        {
            LogAlreadySeeded(logger);
            return;
        }

        var facts = DemoHistory.Create(clock.GetUtcNow());
        var orders = facts.Select(f => f.OrderId).Distinct().Count();
        LogAppending(logger, facts.Count, orders);

        foreach (var fact in facts)
        {
            var result = await eventLog.Append(fact.OrderId, fact.Event, correlationId: fact.CorrelationId, occurred: fact.Occurred).ConfigureAwait(false);
            if (!result.IsSuccess)
            {
                LogCouldNotAppend(logger, fact.Event.GetType().Name, fact.OrderId.Value, string.Join("; ", result.Errors));
                return;
            }
        }

        LogAppended(logger);
    }

    [LoggerMessage(Level = LogLevel.Information, Message = "Demo history is already in the event log; leaving it alone")]
    private static partial void LogAlreadySeeded(ILogger logger);

    [LoggerMessage(Level = LogLevel.Information, Message = "Appending {Count} facts of demo history for {Orders} orders")]
    private static partial void LogAppending(ILogger logger, int count, int orders);

    [LoggerMessage(Level = LogLevel.Error, Message = "Could not append {Event} for {Order}: {Errors}")]
    private static partial void LogCouldNotAppend(ILogger logger, string @event, Guid order, string errors);

    [LoggerMessage(Level = LogLevel.Information, Message = "Demo history appended")]
    private static partial void LogAppended(ILogger logger);
}
