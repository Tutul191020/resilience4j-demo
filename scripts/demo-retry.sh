#!/usr/bin/env bash
set -euo pipefail

PAYMENT_URL="${PAYMENT_URL:-http://localhost:8081}"
ORDER_URL="${ORDER_URL:-http://localhost:8080}"

echo "=== Resilience4j Retry Demo ==="
echo

echo "1. Resetting payment-service to HEALTHY..."
curl -sf -X POST "$PAYMENT_URL/admin/mode" \
  -H "Content-Type: application/json" \
  -d '{"mode":"HEALTHY"}' > /dev/null
echo

echo "2. Fetching user (first 2 calls fail transiently, retry succeeds on 3rd attempt)..."
RESPONSE=$(curl -sf "$ORDER_URL/api/users/42")
echo "   Response: $RESPONSE"
echo

echo "3. Fetching user again (counter reset, will retry again)..."
RESPONSE=$(curl -sf "$ORDER_URL/api/users/99")
echo "   Response: $RESPONSE"
echo

echo "4. Rate limiter demo - sending 7 rapid search requests (limit is 5 per 10s)..."
for i in $(seq 1 7); do
  RESPONSE=$(curl -s "$ORDER_URL/api/search?q=item$i")
  echo "   Request $i: $RESPONSE" &
done
wait
echo
echo "=== Demo complete ==="
