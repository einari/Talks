defmodule Shop.Orders.ApplyDiscount.ApplyDiscount do
  @moduledoc "The intent: give this order its discount."

  use Cratis.Arc.Command

  alias Shop.Orders.OrderState.{Decision, OrderState}
  alias Shop.Orders.{Money, OrderId}
  alias Shop.Orders.ApplyDiscount.DiscountApplied

  allow_anonymous()

  schema do
    field(:id, OrderId, key: true, required: true)
  end

  @doc "Loads the order's history once, after authorization and validation."
  def provide(command, ctx), do: Decision.provide_order(command, ctx)

  @doc """
  The business rule that changes over time. Today: 10% for orders of 100 or more.
  Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
  """
  def eligible_from, do: 100.0
  def percentage, do: 10.0

  @doc "The handler: decide against the order's history."
  def handle(%__MODULE__{}, %{provided: %{order: order}}) do
    case {OrderState.status(order), order} do
      {:not_placed, _} ->
        Decision.refuse("The order does not exist.")

      {:placed, %{has_discount: true}} ->
        Decision.refuse("The order already has a discount.")

      {:placed, %{subtotal: %{value: subtotal}}} when subtotal < 100.0 ->
        Decision.refuse("Orders below #{trunc(eligible_from())} are not eligible for a discount.")

      {:placed, %{subtotal: subtotal}} ->
        {:append, %DiscountApplied{percentage: percentage(), amount: Money.percent(subtotal, percentage())}}

      {_, _} ->
        Decision.refuse("Only an order that has not been paid can be discounted.")
    end
  end
end
