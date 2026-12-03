defmodule Shop.Orders.OrderTimeline.OrderTimelineReducer do
  @moduledoc """
  A projection maps properties; a reducer folds: each event is a function from the story so far to the next story.
  That makes it the right tool when the answer is an ordered history. The fold is pure — the order and the time
  come from the event's context, never from the machine.
  """

  use Cratis.Chronicle.Reducers.Reducer, model: Shop.Orders.OrderTimeline.OrderTimeline, id: "order-timeline"

  alias Shop.Orders.{Money, OrderId}
  alias Shop.Orders.ApplyDiscount.DiscountApplied
  alias Shop.Orders.OrderTimeline.{OrderTimeline, TimelineEntry}
  alias Shop.Orders.PlaceOrder.OrderPlaced
  alias Shop.Orders.ReceivePayment.PaymentReceived
  alias Shop.Orders.RefundOrder.OrderRefunded
  alias Shop.Orders.ShipOrder.OrderShipped

  # The events a reducer handles are read from the pattern of each reduce/3 clause.
  @impl true
  def reduce(%OrderPlaced{lines: lines, total: total}, current, ctx) do
    items = lines |> Enum.map(& &1.quantity.value) |> Enum.sum()
    add(current, ctx, "Placed", "#{items} items, #{Money.format(total)}")
  end

  def reduce(%DiscountApplied{percentage: percentage, amount: amount}, current, ctx),
    do: add(current, ctx, "Discounted", "#{trim(percentage)}% off, saving #{Money.format(amount)}")

  def reduce(%PaymentReceived{amount: amount}, current, ctx), do: add(current, ctx, "Paid", Money.format(amount))

  def reduce(%OrderShipped{tracking_number: tracking}, current, ctx),
    do: add(current, ctx, "Shipped", "tracking #{tracking}")

  def reduce(%OrderRefunded{amount: amount, reason: reason}, current, ctx),
    do: add(current, ctx, "Refunded", "#{Money.format(amount)} — #{reason}")

  defp add(current, ctx, what, detail) do
    entry = %TimelineEntry{what: what, at: ctx.occurred, detail: detail}
    entries = if current, do: current.entries ++ [entry], else: [entry]
    %OrderTimeline{id: %OrderId{value: ctx.event_source_id}, entries: entries}
  end

  defp trim(number) when is_integer(number), do: Integer.to_string(number)
  defp trim(number), do: :erlang.float_to_binary(number * 1.0, [:short]) |> String.replace_suffix(".0", "")
end
