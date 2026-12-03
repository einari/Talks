defmodule Shop.Orders.ReceivePayment.ForReceivePayment.WhenReceiving.TheOutstandingAmount do
  @moduledoc "Scenario C (command side): given an order with an outstanding amount (after its discount), when payment is received, then PaymentReceived is recorded."

  use Shop.DecisionCase

  alias Shop.Orders.ReceivePayment.ReceivePayment

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted()])
    %{decision: decide(struct!(ReceivePayment, id: Sample.order_id(), amount: Sample.amount_due()), order)}
  end

  test "should record the fact", %{decision: decision} do
    assert decision == {:append, Sample.paid()}
  end
end
