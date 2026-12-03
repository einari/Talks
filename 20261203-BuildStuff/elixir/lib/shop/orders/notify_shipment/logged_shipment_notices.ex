defmodule Shop.Orders.NotifyShipment.LoggedShipmentNotices do
  @moduledoc "Writes the notice to the log instead of sending it."

  @behaviour Shop.Orders.NotifyShipment.ShipmentNotices

  require Logger

  @impl true
  def send_notice(customer, order, tracking_number) do
    Logger.info("Shipment notice to customer #{customer}: order #{order} is on its way, tracking #{tracking_number}")
    :ok
  end
end
