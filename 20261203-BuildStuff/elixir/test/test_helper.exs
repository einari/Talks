# The kernel-backed specs (projections run by the real Chronicle kernel) need
#   CHRONICLE_INTEGRATION_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100
# Without it they are skipped, so `mix test` stays green on a machine with no Docker.
exclude = if System.get_env("CHRONICLE_INTEGRATION_CONNECTION_STRING"), do: [], else: [integration: true]
ExUnit.start(exclude: exclude)
