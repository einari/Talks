defmodule Shop.Orders.CustomerActivity.CustomerActivity do
  @moduledoc """
  A different view of the same facts: one row per customer instead of one per order.
  OrderPlaced is keyed by the order; this projection re-keys it by the customer.
  Reach for the key option when the mapping needs more than "the event source is the key".
  """

  use Cratis.Chronicle.ReadModels.ReadModel, id: "customer-activity"

  alias Shop.Orders.{CustomerId, Money}
  alias Shop.Orders.PlaceOrder.OrderPlaced

  schema do
    field(:id, CustomerId)
    field(:orders_placed, :integer)
    field(:total_ordered, Money)
    field(:last_order_at, :datetime)
  end

  @impl true
  def define(projection) do
    projection
    |> from(OrderPlaced,
      key: :customer_id,
      set: [id: :customer_id, last_order_at: :occurred],
      count: :orders_placed,
      add: [total_ordered: :total]
    )
  end
end
