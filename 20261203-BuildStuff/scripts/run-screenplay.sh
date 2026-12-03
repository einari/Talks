#!/usr/bin/env bash
# Runs the whole Screenplay model in a local Stage sandbox with `cratis run` (needs the Cratis CLI and Docker).
#
#   scripts/run-screenplay.sh                 the model, on http://localhost:9090
#   scripts/run-screenplay.sh --port 9191     any other `cratis run` option is passed through
#
# `cratis run` mounts one folder into the sandbox and nothing outside it, but the model is split on purpose: the
# application and its shared files live in screenplay/, while the Carts slices keep their .play files beside the C#
# they describe (csharp/Shop/CartsFinished) and are imported from screenplay/Shop/Shop.play. So this script copies just the
# .play files of both places into a temporary folder, with the same relative layout, and runs that. Nothing is written back.
# Restart it after changing a .play file.
set -euo pipefail
cd "$(dirname "$0")/.."

if ! command -v cratis >/dev/null 2>&1; then
  echo "The Cratis CLI is not installed: https://www.cratis.io/cli/getting-started/" >&2
  exit 1
fi

STAGE="$(mktemp -d "${TMPDIR:-/tmp}/screenplay-run.XXXXXX")"
trap 'rm -rf "$STAGE"' EXIT

for folder in screenplay csharp/Shop/CartsFinished; do
  rsync -a --include='*/' --include='*.play' --exclude='*' "$folder/" "$STAGE/$folder/"
done

cratis run "$STAGE" "$@"
