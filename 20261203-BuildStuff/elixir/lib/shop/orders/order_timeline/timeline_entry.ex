defmodule Shop.Orders.OrderTimeline.TimelineEntry do
  @moduledoc "One thing that happened to an order, and when."

  use Cratis.Chronicle.Schema

  schema do
    field(:what, :string)
    field(:at, :datetime)
    field(:detail, :string)
  end
end
