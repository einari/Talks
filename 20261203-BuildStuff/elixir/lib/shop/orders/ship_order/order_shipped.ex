defmodule Shop.Orders.ShipOrder.OrderShipped do
  @moduledoc "The fact: the order left the warehouse."

  use Cratis.Chronicle.Events.EventType, id: "order-shipped"

  schema do
    field(:tracking_number, :string)
  end
end
