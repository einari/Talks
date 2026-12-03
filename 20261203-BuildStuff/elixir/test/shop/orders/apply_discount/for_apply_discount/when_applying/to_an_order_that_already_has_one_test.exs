defmodule Shop.Orders.ApplyDiscount.ForApplyDiscount.WhenApplying.ToAnOrderThatAlreadyHasOne do
  @moduledoc "History decides: an order that already has a discount is refused."

  use Shop.DecisionCase

  alias Shop.Orders.ApplyDiscount.ApplyDiscount

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted()])
    %{decision: decide(struct!(ApplyDiscount, id: Sample.order_id()), order)}
  end

  test "should be refused with a reason", %{decision: decision} do
    assert message(decision) == "The order already has a discount."
  end
end
