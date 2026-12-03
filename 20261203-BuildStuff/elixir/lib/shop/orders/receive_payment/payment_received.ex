defmodule Shop.Orders.ReceivePayment.PaymentReceived do
  @moduledoc "The fact: money arrived for an order."

  use Cratis.Chronicle.Events.EventType, id: "payment-received"

  alias Shop.Orders.Money

  schema do
    field(:amount, Money)
  end
end
