defmodule Shop.Sample do
  @moduledoc """
  The sample data every language implementation shares (see /shared/sample-data.json).
  Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
  """

  alias Shop.Orders.{CustomerId, Money, OrderLine, ProductId, Quantity}
  alias Shop.Orders.ApplyDiscount.DiscountApplied
  alias Shop.Orders.PlaceOrder.OrderPlaced
  alias Shop.Orders.ReceivePayment.PaymentReceived
  alias Shop.Orders.RefundOrder.OrderRefunded
  alias Shop.Orders.ShipOrder.OrderShipped

  @order_id "6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"
  @customer_id "0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001"

  def order_id, do: @order_id
  def customer_id, do: @customer_id
  def tracking_number, do: "TRK-0001"
  def refund_reason, do: "Arrived damaged"

  def keyboard, do: line("KB-100", "Mechanical keyboard", 1, 89.0)
  def cable, do: line("CB-200", "USB-C cable", 2, 12.5)
  def sticker, do: line("ST-300", "Sticker", 1, 4.0)
  def lines, do: [keyboard(), cable()]

  def subtotal, do: Money.of(114.0)
  def discount, do: Money.of(11.4)
  def amount_due, do: Money.of(102.6)

  def placed, do: %OrderPlaced{customer_id: %CustomerId{value: @customer_id}, lines: lines(), total: subtotal()}

  def placed_below_threshold,
    do: %OrderPlaced{customer_id: %CustomerId{value: @customer_id}, lines: [sticker()], total: Money.of(4.0)}

  def discounted, do: %DiscountApplied{percentage: 10.0, amount: discount()}
  def paid, do: %PaymentReceived{amount: amount_due()}
  def shipped, do: %OrderShipped{tracking_number: tracking_number()}
  def refunded, do: %OrderRefunded{amount: amount_due(), reason: refund_reason()}

  def event_types, do: [OrderPlaced, DiscountApplied, PaymentReceived, OrderShipped, OrderRefunded]

  defp line(product, name, quantity, price) do
    %OrderLine{
      product_id: %ProductId{value: product},
      product_name: name,
      quantity: %Quantity{value: quantity},
      unit_price: Money.of(price)
    }
  end

  @doc "The wire form of a command's lines, as a client would post them."
  def wire_lines(lines \\ lines()) do
    for line <- lines do
      %{
        "productId" => line.product_id.value,
        "productName" => line.product_name,
        "quantity" => line.quantity.value,
        "unitPrice" => line.unit_price.value
      }
    end
  end
end
