defmodule Shop.Orders.RefundOrder.ForRefundOrder.WhenRefunding.APaidOrder do
  @moduledoc "Scenario E (command side): given an order has been paid and not refunded, when a refund is issued, then OrderRefunded is recorded for the amount that was paid."

  use Shop.DecisionCase

  alias Shop.Orders.RefundOrder.RefundOrder

  setup_all %{scenario: scenario} do
    order = order_after(scenario, [Sample.placed(), Sample.discounted(), Sample.paid()])
    %{decision: decide(struct!(RefundOrder, id: Sample.order_id(), reason: Sample.refund_reason()), order)}
  end

  test "should record the fact", %{decision: decision} do
    assert decision == {:append, Sample.refunded()}
  end
end
