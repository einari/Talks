defmodule Shop.Orders.PlaceOrder.OrderPlaced do
  @moduledoc "The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time."

  use Cratis.Chronicle.Events.EventType, id: "order-placed"

  alias Shop.Orders.{CustomerId, Money, OrderLine}

  schema do
    field(:customer_id, CustomerId)
    field(:lines, {:list, OrderLine})
    field(:total, Money)
  end
end
