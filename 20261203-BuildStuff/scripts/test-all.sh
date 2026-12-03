#!/usr/bin/env bash
# Runs every implementation's Given/When/Then suite, one after another (never in parallel: the machine is shared).
#
#   scripts/test-all.sh              specs that need no Chronicle kernel
#   scripts/test-all.sh --kernel     also the specs that project with a real kernel (needs docker compose up)
#
# The kernel is expected at CHRONICLE_PORT (default 35100).
set -uo pipefail
cd "$(dirname "$0")/.."

KERNEL=false; [[ "${1:-}" == "--kernel" ]] && KERNEL=true
PORT="${CHRONICLE_PORT:-35100}"
CONNECTION="chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:${PORT}"
RESULTS=()
run() { # name, directory, command...
  local name="$1" dir="$2"; shift 2
  echo; echo "=== $name"
  if (cd "$dir" && nice -n 10 "$@"); then RESULTS+=("PASS  $name"); else RESULTS+=("FAIL  $name"); fi
}

run "C#"            csharp        dotnet test Shop.Specs/Shop.Specs.csproj -m:2
run "Kotlin"        kotlin        ./gradlew --no-daemon test
run "Java"          java          ./gradlew --no-daemon test
run "TypeScript"    typescript    npm test --silent
run "Go"            go            go test ./...
run "Elixir"        elixir        mix test
run "Screenplay"    screenplay    screenplay test shop.play

if $KERNEL; then
  export CHRONICLE_CONNECTION_STRING="$CONNECTION" CHRONICLE_INTEGRATION_CONNECTION_STRING="$CONNECTION"
  run "TypeScript (kernel)" typescript npm run test:kernel --silent
  run "Go (kernel)"         go         go test -count=1 ./orders/orderdetails
  run "Elixir (kernel)"     elixir     mix test --only integration
fi

echo; echo "=== Summary"; printf '%s\n' "${RESULTS[@]}"
[[ " ${RESULTS[*]} " != *FAIL* ]]
