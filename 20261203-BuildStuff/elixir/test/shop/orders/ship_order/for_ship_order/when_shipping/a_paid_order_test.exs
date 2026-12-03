defmodule Shop.Orders.ShipOrder.ForShipOrder.WhenShipping.APaidOrder do
  @moduledoc "Scenario D (command side): given an order has been paid, when the order is shipped, then OrderShipped is recorded."

  use Shop.DecisionCase

  alias Shop.Orders.ShipOrder.ShipOrder

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted(), Sample.paid()])
    %{decision: decide(struct!(ShipOrder, id: Sample.order_id(), tracking_number: Sample.tracking_number()), order)}
  end

  test "should record the fact", %{decision: decision} do
    assert decision == {:append, Sample.shipped()}
  end
end
