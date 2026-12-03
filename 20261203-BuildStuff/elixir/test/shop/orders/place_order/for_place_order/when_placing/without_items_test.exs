defmodule Shop.Orders.PlaceOrder.ForPlaceOrder.WhenPlacing.WithoutItems do
  @moduledoc "Validation refuses an order with nothing in it, and nothing is recorded."

  use Cratis.Arc.Test.CommandScenario,
    application: Shop.Arc,
    event_types: Shop.Sample.event_types()

  alias Shop.Orders.PlaceOrder.PlaceOrder
  alias Shop.Sample

  setup_all %{scenario: scenario} do
    scenario =
      scenario
      |> execute({PlaceOrder, %{"id" => Sample.order_id(), "customerId" => Sample.customer_id(), "lines" => []}})

    %{scenario: scenario}
  end

  test "should be refused with a reason", %{scenario: scenario} do
    should_have_validation_errors(scenario, "An order needs at least one item.")
  end

  test("should record nothing", %{scenario: scenario}, do: should_not_have_appended_any_events(scenario))
end
