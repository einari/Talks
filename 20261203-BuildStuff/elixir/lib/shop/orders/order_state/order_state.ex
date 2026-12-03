defmodule Shop.Orders.OrderState.OrderState do
  @moduledoc """
  The decision model: what the state-changing slices need to know to accept or refuse a command.
  It is built by a passive reducer (next to it): nothing is stored, and Chronicle folds the order's own history each
  time a command reads it, guarding the append so a competing write cannot slip in between the read and the decision.
  """

  use Cratis.Chronicle.ReadModels.ReadModel, id: "order-state"

  alias Shop.Orders.{Money, OrderId}

  schema do
    field(:id, OrderId)
    field(:status, :string)
    field(:subtotal, Money)
    field(:has_discount, :boolean)
    field(:amount_due, Money)
  end

  @doc "Where the order is in its lifecycle: nothing, placed, paid, shipped or refunded."
  def status(nil), do: :not_placed
  def status(%__MODULE__{status: status}), do: String.to_existing_atom(status)
end
