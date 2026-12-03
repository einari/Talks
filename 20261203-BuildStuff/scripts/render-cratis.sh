#!/usr/bin/env bash
# Renders the Screenplay model in screenplay/ to a Cratis (C#, Arc + Chronicle) application with `cratis render`.
#
#   scripts/render-cratis.sh            renders into screenplay/Generated/Cratis
#   scripts/render-cratis.sh --check    only checks what a render would change; writes nothing
#
# Any other `cratis render` option is passed through. The Generated folder is git-ignored: render again to recreate it.
# Needs the Cratis CLI: https://www.cratis.io/cli/getting-started/
set -euo pipefail
cd "$(dirname "$0")/../screenplay"

if ! command -v cratis >/dev/null 2>&1; then
  echo "The Cratis CLI is not installed: https://www.cratis.io/cli/getting-started/" >&2
  exit 1
fi

cratis render . --target cratis --name Shop --destination ./Generated/Cratis "$@"
