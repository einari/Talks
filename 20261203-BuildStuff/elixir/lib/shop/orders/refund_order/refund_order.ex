defmodule Shop.Orders.RefundOrder.RefundOrder do
  @moduledoc "The intent: refund a paid order, once. What was paid — after any discount — is what is returned."

  use Cratis.Arc.Command

  alias Shop.Orders.OrderState.{Decision, OrderState}
  alias Shop.Orders.OrderId
  alias Shop.Orders.RefundOrder.OrderRefunded

  allow_anonymous()

  schema do
    field(:id, OrderId, key: true, required: true)
    field(:reason, :string, required: true)
  end

  @doc "Loads the order's history once, after authorization and validation."
  def provide(command, ctx), do: Decision.provide_order(command, ctx)

  @doc "The handler: decide against the order's history."
  def handle(%__MODULE__{reason: reason}, %{provided: %{order: order}}) do
    case OrderState.status(order) do
      :not_placed -> Decision.refuse("The order does not exist.")
      :placed -> Decision.refuse("An order that has not been paid cannot be refunded.")
      :refunded -> Decision.refuse("The order has already been refunded.")
      status when status in [:paid, :shipped] -> {:append, %OrderRefunded{amount: order.amount_due, reason: reason}}
    end
  end
end
