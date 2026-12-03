defmodule Shop.Orders.Quantity do
  @moduledoc "How many units of a product are ordered."

  use Cratis.Chronicle.Concept, type: :integer
end
