#!/usr/bin/env bash
# One-command local launch: starts the API and client, then opens the browser.
# Usage: scripts/dev.sh [--dry-run]
set -euo pipefail

cd "$(dirname "$0")/.."
DRY_RUN=false
[ "${1:-}" = "--dry-run" ] && DRY_RUN=true

if [ -f .env ]; then
  set -a
  # shellcheck disable=SC1091
  . ./.env
  set +a
fi
PORT="${PORT:-8080}"
URL="http://localhost:${PORT}/"

echo "+ ./gradlew bootRun   (profile: ${SPRING_PROFILES_ACTIVE:-demo})"
echo "+ open ${URL} once the server is listening"
if [ "$DRY_RUN" = true ]; then
  exit 0
fi

./gradlew bootRun &
SERVER=$!
trap 'kill "$SERVER" 2>/dev/null || true' EXIT INT TERM

for _ in $(seq 1 120); do
  if curl -fs -o /dev/null "$URL"; then
    command -v open >/dev/null && open "$URL" || xdg-open "$URL" >/dev/null 2>&1 || true
    break
  fi
  sleep 1
done
wait "$SERVER"
