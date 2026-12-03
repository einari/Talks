defmodule Shop.Orders.OrderState.Decision do
  @moduledoc "What every state-changing slice does first: read the order's history and refuse politely when a rule says no."

  alias Cratis.Arc.Validation
  alias Shop.Orders.OrderState.OrderState

  @doc """
  Load the decision model for the command's order into `ctx.provided.order` (nil when nothing has happened to it).
  The model is a passive reducer, so it is folded fresh from the order's own history on every read.
  """
  def provide_order(%{id: %{value: id}}, ctx) do
    case Cratis.Chronicle.ReadModels.DecisionReads.get_detached(OrderState, id, ctx.chronicle) do
      {:ok, %{instance: order}} -> {:ok, %{order: order}}
      {:error, reason} -> {:error, Validation.error("The order could not be read: #{inspect(reason)}", [:id])}
    end
  end

  @doc "A business rule said no: nothing is recorded and the caller learns why."
  def refuse(message, member \\ :id), do: {:error, Validation.error(message, [member])}
end
