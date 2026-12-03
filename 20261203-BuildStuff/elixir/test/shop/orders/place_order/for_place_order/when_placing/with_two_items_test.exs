defmodule Shop.Orders.PlaceOrder.ForPlaceOrder.WhenPlacing.WithTwoItems do
  @moduledoc "Scenario A (command side): given a customer who selected two items with valid prices, when the customer places the order, then OrderPlaced is recorded with the order's details."

  use Cratis.Arc.Test.CommandScenario,
    application: Shop.Arc,
    event_types: Shop.Sample.event_types()

  alias Shop.Orders.PlaceOrder.PlaceOrder
  alias Shop.Sample

  setup_all %{scenario: scenario} do
    scenario =
      scenario
      |> execute(
        {PlaceOrder, %{"id" => Sample.order_id(), "customerId" => Sample.customer_id(), "lines" => Sample.wire_lines()}}
      )

    %{scenario: scenario}
  end

  test("should be successful", %{scenario: scenario}, do: should_be_successful(scenario))

  test "should record OrderPlaced with the details of the order", %{scenario: scenario} do
    should_have_appended(scenario, Sample.placed(), event_source_id: Sample.order_id())
  end
end
