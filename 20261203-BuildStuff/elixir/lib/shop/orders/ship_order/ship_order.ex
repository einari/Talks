defmodule Shop.Orders.ShipOrder.ShipOrder do
  @moduledoc "The intent: ship a paid order."

  use Cratis.Arc.Command

  alias Shop.Orders.OrderState.{Decision, OrderState}
  alias Shop.Orders.OrderId
  alias Shop.Orders.ShipOrder.OrderShipped

  allow_anonymous()

  schema do
    field(:id, OrderId, key: true, required: true)
    field(:tracking_number, :string, required: true)
  end

  @doc "Loads the order's history once, after authorization and validation."
  def provide(command, ctx), do: Decision.provide_order(command, ctx)

  @doc "The handler: decide against the order's history."
  def handle(%__MODULE__{tracking_number: tracking}, %{provided: %{order: order}}) do
    case OrderState.status(order) do
      :not_placed -> Decision.refuse("The order does not exist.")
      :placed -> Decision.refuse("An order must be paid before it is shipped.")
      :shipped -> Decision.refuse("The order has already been shipped.")
      :refunded -> Decision.refuse("A refunded order cannot be shipped.")
      :paid -> {:append, %OrderShipped{tracking_number: tracking}}
    end
  end
end
