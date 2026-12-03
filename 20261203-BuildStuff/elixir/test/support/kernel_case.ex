defmodule Shop.KernelCase do
  @moduledoc """
  Given/When/Then against a real Chronicle kernel, for what the in-memory kernel does not model: the projection engine.
  Each spec gets its own event store, so nothing is shared. `given/3` appends the facts of one order;
  `read_when/4` then waits until the projection has caught up with them and returns what it produced.
  """

  alias Cratis.Chronicle.EventSequences.EventLog
  alias Cratis.Chronicle.Testing.Integration

  @timeout 30_000

  defmacro __using__(opts) do
    read_models = Keyword.fetch!(opts, :read_models)

    quote do
      use ExUnit.Case, async: false
      @moduletag :integration
      import Shop.KernelCase

      setup do
        {:ok, client} =
          Integration.setup_isolated_client(
            event_types: Shop.Sample.event_types(),
            read_models: unquote(read_models)
          )

        %{chronicle: client}
      end
    end
  end

  @doc "Append `events` for the event source, in order."
  def given(client, event_source_id, events) do
    for event <- events, do: {:ok, _} = EventLog.append_with_result(event_source_id, event, client: client)
    client
  end

  @doc """
  The read model the projection produced for `key`, once `caught_up?` says it reflects the facts that were given.
  Projections run asynchronously in the kernel, so this polls; it returns the last instance if the time runs out,
  and the assertion that follows reports what was actually there.
  """
  def read_when(client, model, key, caught_up?) do
    deadline = System.monotonic_time(:millisecond) + @timeout
    poll(client, model, key, caught_up?, deadline)
  end

  defp poll(client, model, key, caught_up?, deadline) do
    {:ok, instance} = Cratis.Chronicle.ReadModels.get(model, key, client: client)

    cond do
      instance != nil and caught_up?.(instance) -> instance
      System.monotonic_time(:millisecond) > deadline -> instance
      true -> Process.sleep(200) && poll(client, model, key, caught_up?, deadline)
    end
  end
end
