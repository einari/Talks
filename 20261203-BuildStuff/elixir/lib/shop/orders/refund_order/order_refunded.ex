defmodule Shop.Orders.RefundOrder.OrderRefunded do
  @moduledoc "The fact: the money paid for an order went back to the customer."

  use Cratis.Chronicle.Events.EventType, id: "order-refunded"

  alias Shop.Orders.Money

  schema do
    field(:amount, Money)
    field(:reason, :string)
  end
end
