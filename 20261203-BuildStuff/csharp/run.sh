#!/usr/bin/env bash
# Runs the Shop host in the Development environment on http://localhost:5100.
#
#   ./run.sh                  starts Shop
#   ./run.sh --urls http://localhost:5200     any extra argument is passed through to the app
#
# Needs the Chronicle kernel: `docker compose up -d` from the repo root.
set -euo pipefail
cd "$(dirname "$0")"

export ASPNETCORE_ENVIRONMENT=Development
exec dotnet run --project Shop "$@"
