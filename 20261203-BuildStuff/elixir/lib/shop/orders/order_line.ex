defmodule Shop.Orders.OrderLine do
  @moduledoc "One line of an order as the facts and read models record it: a product, how many, and the unit price at the time."

  use Cratis.Chronicle.Schema

  alias Shop.Orders.{Money, ProductId, Quantity}

  schema do
    field(:product_id, ProductId)
    field(:product_name, :string)
    field(:quantity, Quantity)
    field(:unit_price, Money)
  end

  @doc "What this line costs."
  def total(%__MODULE__{quantity: %Quantity{value: q}, unit_price: price}), do: Money.of(price.value * q)
end
