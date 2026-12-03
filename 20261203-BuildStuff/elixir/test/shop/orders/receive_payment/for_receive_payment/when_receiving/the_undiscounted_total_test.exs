defmodule Shop.Orders.ReceivePayment.ForReceivePayment.WhenReceiving.TheUndiscountedTotal do
  @moduledoc "The discount is part of the history, so paying the undiscounted total is refused."

  use Shop.DecisionCase

  alias Shop.Orders.ReceivePayment.ReceivePayment

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted()])
    %{decision: decide(struct!(ReceivePayment, id: Sample.order_id(), amount: Sample.subtotal()), order)}
  end

  test "should be refused with a reason", %{decision: decision} do
    assert message(decision) == "Payment must be exactly the outstanding amount, 102.60."
  end
end
