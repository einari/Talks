defmodule Shop.Orders.ProductId do
  @moduledoc "The stock keeping unit of a product."

  use Cratis.Chronicle.Concept, type: :string
end
