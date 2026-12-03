defmodule Shop.Arc do
  @moduledoc """
  The Arc runtime. It scans this OTP application for commands and read models and serves them over Plug.
  A command in `Shop.Orders.PlaceOrder.PlaceOrder` is served at `POST /api/orders/place-order/place-order`.
  """

  use Cratis.Arc.Application, otp_app: :shop
end
