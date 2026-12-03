defmodule Shop.Orders.PlaceOrder.PlaceOrder do
  @moduledoc "The intent: a customer wants to place an order."

  use Cratis.Arc.Command

  alias Shop.Orders.{CustomerId, Money, OrderId, OrderLine}
  alias Shop.Orders.PlaceOrder.{Line, OrderPlaced}

  allow_anonymous()

  schema do
    field(:id, OrderId, key: true, required: true)
    field(:customer_id, CustomerId, required: true)
    field(:lines, {:list, Line}, required: true)
  end

  @doc "Validation that runs before the handler does."
  def validate(%__MODULE__{lines: lines}, _ctx) do
    cond do
      lines == [] ->
        {:error, Cratis.Arc.Validation.error("An order needs at least one item.", [:lines])}

      Enum.any?(lines, &(&1.quantity.value < 1)) ->
        {:error, Cratis.Arc.Validation.error("Quantity must be at least one.", [:lines])}

      Enum.any?(lines, &(&1.unit_price.value <= 0)) ->
        {:error, Cratis.Arc.Validation.error("Unit price must be greater than zero.", [:lines])}

      true ->
        :ok
    end
  end

  @doc "The handler: decide what happened. Returning the event is all it takes to record it."
  def handle(%__MODULE__{customer_id: customer, lines: lines}, _ctx) do
    lines = Enum.map(lines, &Line.to_fact/1)
    total = Enum.reduce(lines, Money.of(0), &Money.plus(&2, OrderLine.total(&1)))
    {:append, %OrderPlaced{customer_id: customer, lines: lines, total: total}}
  end
end
