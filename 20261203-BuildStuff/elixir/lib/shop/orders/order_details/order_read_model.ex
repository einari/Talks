defmodule Shop.Orders.OrderDetails.OrderReadModel do
  @moduledoc """
  The read model: a derived view of an order, rebuilt from its facts whenever the projection changes.
  The mapping is declarative: each `from` says which fact feeds it; same-named fields are mapped by themselves, so only the
  ones that calculate or differ in name are listed. Nothing here decides anything.
  """

  use Cratis.Chronicle.ReadModels.ReadModel, id: "order-details"

  alias Shop.Orders.{CustomerId, Money, OrderId, OrderLine}
  alias Shop.Orders.ApplyDiscount.DiscountApplied
  alias Shop.Orders.PlaceOrder.OrderPlaced
  alias Shop.Orders.ReceivePayment.PaymentReceived
  alias Shop.Orders.RefundOrder.OrderRefunded
  alias Shop.Orders.ShipOrder.OrderShipped

  schema do
    field(:id, OrderId)
    field(:customer_id, CustomerId)
    field(:lines, {:list, OrderLine})
    field(:subtotal, Money)
    field(:discount, Money)
    field(:total, Money)
    field(:amount_paid, Money)
    field(:amount_refunded, Money)
    field(:status, :string)
    field(:financial_status, :string)
    field(:placed_at, :datetime)
    field(:tracking_number, :string)
    field(:shipped_at, :datetime)
  end

  @impl true
  def define(projection) do
    projection
    |> from(OrderPlaced,
      set: [
        id: :event_source_id,
        subtotal: :total,
        status: "$value(Placed)",
        financial_status: "$value(Unpaid)",
        placed_at: :occurred
      ]
    )
    |> from(DiscountApplied, set: [discount: :amount], subtract: [total: :amount])
    |> from(PaymentReceived,
      add: [amount_paid: :amount],
      set: [status: "$value(Paid)", financial_status: "$value(Paid)"]
    )
    |> from(OrderShipped, set: [status: "$value(Shipped)", shipped_at: :occurred])
    |> from(OrderRefunded,
      add: [amount_refunded: :amount],
      set: [status: "$value(Refunded)", financial_status: "$value(Refunded)"]
    )
  end
end
