defmodule Shop.Orders.OrderState.OrderStateReducer do
  @moduledoc "Folds an order's facts into the `OrderState` that commands decide on."

  use Cratis.Chronicle.Reducers.Reducer, model: Shop.Orders.OrderState.OrderState, id: "order-state", active: false

  alias Shop.Orders.{Money, OrderId}
  alias Shop.Orders.ApplyDiscount.DiscountApplied
  alias Shop.Orders.OrderState.OrderState
  alias Shop.Orders.PlaceOrder.OrderPlaced
  alias Shop.Orders.ReceivePayment.PaymentReceived
  alias Shop.Orders.RefundOrder.OrderRefunded
  alias Shop.Orders.ShipOrder.OrderShipped

  # The events a reducer handles are read from the pattern of each reduce/3 clause.
  @impl true
  def reduce(%OrderPlaced{total: total}, _current, ctx) do
    %OrderState{
      id: %OrderId{value: ctx.event_source_id},
      status: "placed",
      subtotal: total,
      has_discount: false,
      amount_due: total
    }
  end

  def reduce(%DiscountApplied{amount: amount}, current, _ctx) do
    %{current | has_discount: true, amount_due: Money.minus(current.amount_due, amount)}
  end

  def reduce(%PaymentReceived{}, current, _ctx), do: %{current | status: "paid"}
  def reduce(%OrderShipped{}, current, _ctx), do: %{current | status: "shipped"}
  def reduce(%OrderRefunded{}, current, _ctx), do: %{current | status: "refunded"}
end
