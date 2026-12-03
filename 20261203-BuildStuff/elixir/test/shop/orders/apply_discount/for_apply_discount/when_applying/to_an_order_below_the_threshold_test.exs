defmodule Shop.Orders.ApplyDiscount.ForApplyDiscount.WhenApplying.ToAnOrderBelowTheThreshold do
  @moduledoc "An order below the threshold is refused."

  use Shop.DecisionCase

  alias Shop.Orders.ApplyDiscount.ApplyDiscount

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed_below_threshold()])
    %{decision: decide(struct!(ApplyDiscount, id: Sample.order_id()), order)}
  end

  test "should be refused with a reason", %{decision: decision} do
    assert message(decision) == "Orders below 100 are not eligible for a discount."
  end
end
