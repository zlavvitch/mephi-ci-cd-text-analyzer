#!/usr/bin/env bash
set -Eeuo pipefail

IMAGE="${1:-text-analyzer:final-local}"
CONTAINER="text-analyzer-e2e-$$"
REPORT="target/e2e/result.txt"

mkdir -p target/e2e
: > "$REPORT"

log() {
  echo "$1" | tee -a "$REPORT"
}

cleanup() {
  docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
}

trap cleanup EXIT

log "Starting E2E tests for $IMAGE"

docker run -d --rm \
  --name "$CONTAINER" \
  -p 127.0.0.1::8080 \
  "$IMAGE" > /dev/null

MAPPING=$(docker port "$CONTAINER" 8080/tcp)
PORT="${MAPPING##*:}"
BASE_URL="http://127.0.0.1:$PORT"

READY=false

for i in {1..30}; do
  if curl -fsS "$BASE_URL/health" >/dev/null 2>&1; then
    READY=true
    break
  fi
  sleep 1
done

if [ "$READY" != "true" ]; then
  log "FAIL: Service did not start"
  exit 1
fi

# Test 1: Health check
RESULT=$(curl -fsS "$BASE_URL/health")
[ "$RESULT" = '{"status":"ok"}' ] || {
  log "FAIL: Health check"
  exit 1
}
log "PASS: Health check"

# Test 2: Analyze text
RESULT=$(curl -fsSG \
  --data-urlencode "text=Hello world" \
  "$BASE_URL/analyze")

[ "$RESULT" = '{"characters":11,"words":2,"lines":1}' ] || {
  log "FAIL: Text analysis"
  exit 1
}
log "PASS: Text analysis"

# Test 3: Multiline text
RESULT=$(curl -fsSG \
  --data-urlencode "text=one
two" \
  "$BASE_URL/analyze")

[ "$RESULT" = '{"characters":7,"words":2,"lines":2}' ] || {
  log "FAIL: Multiline analysis"
  exit 1
}
log "PASS: Multiline analysis"

# Test 4: Missing parameter
STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
  "$BASE_URL/analyze")

[ "$STATUS" = "400" ] || {
  log "FAIL: Expected HTTP 400"
  exit 1
}
log "PASS: Missing parameter validation"

log "ALL E2E TESTS PASSED"
