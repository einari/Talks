import Config

config :shop,
  chronicle_connection_string:
    System.get_env("CHRONICLE_CONNECTION_STRING") ||
      "chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100",
  port: String.to_integer(System.get_env("PORT") || "5600"),
  seed_history: System.get_env("DEMO_SEED_HISTORY") != "false"
