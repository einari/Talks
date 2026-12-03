defmodule Shop.Application do
  @moduledoc false

  use Application

  @impl true
  def start(_type, _args) do
    children = chronicle() ++ [Shop.Arc] ++ server()
    Supervisor.start_link(children, strategy: :one_for_one, name: Shop.Supervisor)
  end

  # Chronicle is the event store: the client registers every event type, projection, reducer and reactor it discovers.
  defp chronicle do
    if Application.get_env(:shop, :start_chronicle, true) do
      [
        {Cratis.Chronicle.Client,
         connection_string: Application.fetch_env!(:shop, :chronicle_connection_string),
         event_store: "TimelineDemoElixir",
         otp_app: :shop}
      ]
    else
      []
    end
  end

  defp server do
    if Application.get_env(:shop, :start_server, true),
      do: [{Bandit, plug: Shop.Router, port: Application.fetch_env!(:shop, :port)}],
      else: []
  end
end
