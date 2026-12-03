defmodule Shop.DecisionCase do
  @moduledoc """
  Given/When/Then for the slices that decide against an order's history.

  The kernel that specs run against is in memory: it folds reducers but cannot serve a decision read, which is what
  `provide/2` asks Chronicle for. So the spec does the two halves itself, with the real parts of each:
  the facts are folded by the real `OrderStateReducer`, and the result is handed to the real `handle/2`.
  The refusal and the event it decides are exactly what the pipeline would return.
  """

  defmacro __using__(_opts) do
    quote do
      use Cratis.Chronicle.Testing.ReadModelScenario,
        event_types: Shop.Sample.event_types(),
        reducers: [Shop.Orders.OrderState.OrderStateReducer]

      alias Shop.Sample
      import Shop.DecisionCase
    end
  end

  @doc "The decision model after `events`, folded by the real reducer."
  def order_after(scenario, events) do
    scenario = Cratis.Chronicle.Testing.ReadModelScenario.given_events(scenario, Shop.Sample.order_id(), events)

    Cratis.Chronicle.Testing.ReadModelScenario.read_model(
      scenario,
      Shop.Orders.OrderState.OrderStateReducer,
      Shop.Sample.order_id()
    )
  end

  @doc "The handler's answer: `{:append, event}` or `{:error, refusal}`."
  def decide(command, order), do: command.__struct__.handle(command, %{provided: %{order: order}})

  @doc "The message of a refusal."
  def message({:error, refusal}), do: refusal.message
end
