#!/usr/bin/env bash
# Starts the application under test, runs the automation suite, then stops the application.
#
# Usage:
#   ./scripts/run-tests.sh                      # chrome, all scenarios
#   ./scripts/run-tests.sh -Dbrowser=firefox    # another browser
#   ./scripts/run-tests.sh -Dtags=@smoke        # tagged subset
#
# Environment:
#   APP_DIR  path of the UniConnect application repository (default: ../UniComnect_test)
set -u
APP_DIR="${APP_DIR:-../UniComnect_test}"
HEALTH_URL="http://127.0.0.1:3000/api/health"

cleanup() {
  pkill -f manage.mjs 2>/dev/null || true
  pkill -f vite 2>/dev/null || true
}
trap cleanup EXIT

echo "== Starting the application from $APP_DIR"
( cd "$APP_DIR" && npm run dev:qa > qa.log 2>&1 & )

for i in $(seq 1 90); do
  if curl -s "$HEALTH_URL" | grep -q ok; then
    echo "== Application is up after ${i}s"
    break
  fi
  sleep 1
done

echo "== Running the test suite"
mvn -B test "$@"
