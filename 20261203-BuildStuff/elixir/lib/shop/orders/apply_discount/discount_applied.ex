defmodule Shop.Orders.ApplyDiscount.DiscountApplied do
  @moduledoc "The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it."

  use Cratis.Chronicle.Events.EventType, id: "discount-applied"

  alias Shop.Orders.Money

  schema do
    field(:percentage, :float)
    field(:amount, Money)
  end
end
