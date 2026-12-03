// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

namespace Shop.Development;

/// <summary>
/// Appends <see cref="DemoHistory"/> to an empty event log, with the time each fact really "happened" in the story.
/// It runs once: when the first order already has events, the history is there and nothing is appended.
/// Turn it off with <c>Demo:SeedHistory=false</c>.
/// </summary>
public partial class DemoHistorySeeder(IEventLog eventLog, IConfiguration configuration, TimeProvider clock, ILogger<DemoHistorySeeder> logger) : BackgroundService
{
    /// <inheritdoc/>
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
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
            var result = await eventLog.Append(fact.OrderId, fact.Event, occurred: fact.Occurred).ConfigureAwait(false);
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
