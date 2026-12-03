defmodule Shop.Orders.OrderId do
  @moduledoc "The identity of an order. It is also the event source id: every fact about one order lives on its own timeline."

  use Cratis.Chronicle.Concept, type: :uuid, event_source_id: true
end
