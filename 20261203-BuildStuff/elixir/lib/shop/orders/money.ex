defmodule Shop.Orders.Money do
  @moduledoc """
  An amount of money. One currency; the demo does not need more.
  Every operation rounds to cents, so 0.1 + 0.2 is 0.30 and equality can be trusted.
  """

  use Cratis.Chronicle.Concept, type: :float

  @doc "An amount rounded to whole cents."
  def of(amount), do: %__MODULE__{value: Float.round(amount * 1.0, 2)}

  @doc "The sum of two amounts."
  def plus(%__MODULE__{value: a}, %__MODULE__{value: b}), do: of(a + b)

  @doc "The difference of two amounts."
  def minus(%__MODULE__{value: a}, %__MODULE__{value: b}), do: of(a - b)

  @doc "A percentage of the amount."
  def percent(%__MODULE__{value: a}, percentage), do: of(a * percentage / 100)

  @doc """
  Two decimals, the way people read money. A whole amount can come back from the kernel as an integer
  (114.0 is stored as 114), so the value is widened to a float first.
  """
  def format(%__MODULE__{value: a}), do: :erlang.float_to_binary(a * 1.0, decimals: 2)
end
