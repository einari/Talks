defmodule Shop.Orders.NotifyShipment.ShipmentNotice do
  @moduledoc """
  An effect that follows a fact. Projections fold and can be rebuilt as often as we like, so they must not send email;
  a reactor acts, and `once_only: true` keeps a replay of history from telling the customer twice.
  """

  use Cratis.Chronicle.Reactors.Reactor, id: "shipment-notice", once_only: true

  alias Shop.Orders.OrderDetails.OrderReadModel
  alias Shop.Orders.ShipOrder.OrderShipped

  # The events a reactor handles are read from the pattern of each handle/2 clause.
  # The order read model is loaded by the event's source id, so we know who to tell.
  def handle(%OrderShipped{tracking_number: tracking}, ctx) do
    notices().send_notice(customer_of(ctx.event_source_id), ctx.event_source_id, tracking)
  end

  defp customer_of(order_id) do
    case Application.get_env(:shop, :customer_of) do
      nil ->
        {:ok, order} = Cratis.Chronicle.read_model(OrderReadModel, order_id)
        order.customer_id.value

      lookup ->
        lookup.(order_id)
    end
  end

  defp notices, do: Application.get_env(:shop, :shipment_notices, Shop.Orders.NotifyShipment.LoggedShipmentNotices)
end
