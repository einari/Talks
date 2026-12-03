#!/usr/bin/env bash
# Renders the Screenplay model in screenplay/ to an Axon (Java) application with `cratis render --target axon`.
# The Axon target is experimental.
#
#   scripts/render-axon.sh              renders into screenplay/Generated/Axon
#   scripts/render-axon.sh --check      only checks what a render would change; writes nothing
#
# Any other `cratis render` option is passed through. The Generated folder is git-ignored: render again to recreate it.
# Needs the Cratis CLI: https://www.cratis.io/cli/getting-started/
set -euo pipefail
cd "$(dirname "$0")/../screenplay"

if ! command -v cratis >/dev/null 2>&1; then
  echo "The Cratis CLI is not installed: https://www.cratis.io/cli/getting-started/" >&2
  exit 1
fi

cratis render . --target axon --name Shop --destination ./Generated/Axon "$@"
