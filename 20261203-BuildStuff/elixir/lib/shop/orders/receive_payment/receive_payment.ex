defmodule Shop.Orders.ReceivePayment.ReceivePayment do
  @moduledoc "The intent: the customer paid. The demo only accepts the exact outstanding amount."

  use Cratis.Arc.Command

  alias Shop.Orders.OrderState.{Decision, OrderState}
  alias Shop.Orders.{Money, OrderId}
  alias Shop.Orders.ReceivePayment.PaymentReceived

  allow_anonymous()

  schema do
    field(:id, OrderId, key: true, required: true)
    field(:amount, Money, required: true)
  end

  @doc "Loads the order's history once, after authorization and validation."
  def provide(command, ctx), do: Decision.provide_order(command, ctx)

  @doc "The handler: decide against the order's history."
  def handle(%__MODULE__{amount: amount}, %{provided: %{order: order}}) do
    case OrderState.status(order) do
      :not_placed ->
        Decision.refuse("The order does not exist.")

      :placed when amount.value == order.amount_due.value ->
        {:append, %PaymentReceived{amount: amount}}

      :placed ->
        Decision.refuse("Payment must be exactly the outstanding amount, #{Money.format(order.amount_due)}.", :amount)

      _ ->
        Decision.refuse("The order has already been paid.")
    end
  end
end
