defmodule Shop.Orders.CustomerId do
  @moduledoc "The customer who placed the order."

  use Cratis.Chronicle.Concept, type: :uuid
end
