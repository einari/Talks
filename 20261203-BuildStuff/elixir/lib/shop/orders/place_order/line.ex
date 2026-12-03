defmodule Shop.Orders.PlaceOrder.Line do
  @moduledoc """
  One line of the PlaceOrder command: what the caller sends. Arc binds and validates it; the handler turns it into the
  `Shop.Orders.OrderLine` the fact records. (A module uses either the Arc schema or the Chronicle schema, not both.)
  """

  use Cratis.Arc.Schema

  alias Shop.Orders.{Money, OrderLine, ProductId, Quantity}

  schema do
    field(:product_id, ProductId, required: true)
    field(:product_name, :string, required: true)
    field(:quantity, Quantity, required: true)
    field(:unit_price, Money, required: true)
  end

  @doc "The line as the fact records it."
  def to_fact(%__MODULE__{} = line) do
    %OrderLine{
      product_id: line.product_id,
      product_name: line.product_name,
      quantity: line.quantity,
      unit_price: line.unit_price
    }
  end
end
