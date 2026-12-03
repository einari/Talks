#!/usr/bin/env bash
# Source this to point every sample at the kernel from the root docker-compose.yml (default localhost:35100):
#
#   docker compose up -d
#   source scripts/parallel-kernel-env.sh
#   dotnet run --project csharp/Shop        # or any other language; scripts/test-all.sh --kernel works too
#
# CHRONICLE_PORT=35200 source scripts/parallel-kernel-env.sh  uses another port (start the compose file with the same one).

export CHRONICLE_PORT="${CHRONICLE_PORT:-35100}"
connection="chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:${CHRONICLE_PORT}"

export Cratis__Chronicle__ConnectionString="$connection"        # C#
export CRATIS_CHRONICLE_CONNECTION_STRING="$connection"         # Kotlin and Java
export CHRONICLE_CONNECTION_STRING="$connection"                # TypeScript, Go and Elixir
export CHRONICLE_INTEGRATION_CONNECTION_STRING="$connection"    # the kernel-backed specs

echo "Samples now use the kernel on localhost:${CHRONICLE_PORT} (Workbench https://localhost:${CHRONICLE_PORT})."
unset connection
