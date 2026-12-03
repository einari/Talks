defmodule Shop.Orders.ShipOrder.ForShipOrder.WhenShipping.AnUnpaidOrder do
  @moduledoc "An order that has not been paid cannot ship."

  use Shop.DecisionCase

  alias Shop.Orders.ShipOrder.ShipOrder

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed()])
    %{decision: decide(struct!(ShipOrder, id: Sample.order_id(), tracking_number: Sample.tracking_number()), order)}
  end

  test "should be refused with a reason", %{decision: decision} do
    assert message(decision) == "An order must be paid before it is shipped."
  end
end
