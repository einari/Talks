defmodule Shop.Orders.OrderTimeline.OrderTimeline do
  @moduledoc "An order told as a story: an ordered history built by a reducer."

  use Cratis.Chronicle.ReadModels.ReadModel, id: "order-timeline"

  alias Shop.Orders.OrderId
  alias Shop.Orders.OrderTimeline.TimelineEntry

  schema do
    field(:id, OrderId)
    field(:entries, {:list, TimelineEntry})
  end
end
