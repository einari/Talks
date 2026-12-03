defmodule Shop.Orders.ApplyDiscount.ForApplyDiscount.WhenApplying.ToAnEligibleOrder do
  @moduledoc "Scenario B (command side): given an order has been placed and is eligible, when a discount is applied, then DiscountApplied is recorded with the percentage and the amount."

  use Shop.DecisionCase

  alias Shop.Orders.ApplyDiscount.ApplyDiscount

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed()])
    %{decision: decide(struct!(ApplyDiscount, id: Sample.order_id()), order)}
  end

  test "should record the fact", %{decision: decision} do
    assert decision == {:append, Sample.discounted()}
  end
end
