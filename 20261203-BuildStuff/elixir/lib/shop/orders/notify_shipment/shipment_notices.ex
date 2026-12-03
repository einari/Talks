defmodule Shop.Orders.NotifyShipment.ShipmentNotices do
  @moduledoc "The outside world the reactor talks to. The demo only logs; a real one would send an email."

  @callback send_notice(customer :: String.t(), order :: String.t(), tracking_number :: String.t()) ::
              :ok | {:error, term()}
end
