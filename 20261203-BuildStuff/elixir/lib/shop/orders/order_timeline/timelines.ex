defmodule Shop.Orders.OrderTimeline.Timelines do
  @moduledoc "The query over timelines: `GET /api/orders/order-timeline/timeline-for-order?id=…`."

  use Cratis.Arc.ReadModel, model: Shop.Orders.OrderTimeline.OrderTimeline

  alias Shop.Orders.OrderTimeline.OrderTimeline

  query :timeline_for_order, params: [id: :uuid], many: false do
    Cratis.Chronicle.read_model(OrderTimeline, id, ctx.chronicle)
  end
end
