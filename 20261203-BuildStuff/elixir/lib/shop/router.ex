defmodule Shop.Router do
  @moduledoc "A plain Plug pipeline: no Phoenix. Arc answers its own routes and passes everything else on."

  use Plug.Router

  plug(Cratis.Arc.Plug, application: Shop.Arc)
  plug(:match)
  plug(:dispatch)

  get("/health", do: send_resp(conn, 200, "ok"))
  match(_, do: send_resp(conn, 404, "not found"))
end
