defmodule Shop.Orders.RefundOrder.ForRefundOrder.WhenRefunding.AnAlreadyRefundedOrder do
  @moduledoc "An order cannot be refunded twice."

  use Shop.DecisionCase

  alias Shop.Orders.RefundOrder.RefundOrder

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted(), Sample.paid(), Sample.refunded()])
    %{decision: decide(struct!(RefundOrder, id: Sample.order_id(), reason: Sample.refund_reason()), order)}
  end

  test "should be refused with a reason", %{decision: decision} do
    assert message(decision) == "The order has already been refunded."
  end
end
