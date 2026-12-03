import Config

config :shop, Shop.Arc, introspection: :anonymous

import_config "#{config_env()}.exs"
