#!/usr/bin/env bash
set -euo pipefail

PAYMENT_URL="${PAYMENT_URL:-http://localhost:8081}"
ORDER_URL="${ORDER_URL:-http://localhost:8080}"

echo "=== Resilience4j Circuit Breaker Demo ==="
echo

echo "1. Checking services..."
curl -sf "$PAYMENT_URL/actuator/health" > /dev/null || { echo "payment-service not running on $PAYMENT_URL"; exit 1; }
curl -sf "$ORDER_URL/actuator/health" > /dev/null || { echo "order-service not running on $ORDER_URL"; exit 1; }
echo "   Both services are up."
echo

echo "2. Resetting payment-service to HEALTHY..."
curl -sf -X POST "$PAYMENT_URL/admin/mode" \
  -H "Content-Type: application/json" \
  -d '{"mode":"HEALTHY"}' | jq .
echo

echo "3. Placing 3 orders (breaker should stay CLOSED)..."
for i in 1 2 3; do
  RESPONSE=$(curl -sf -X POST "$ORDER_URL/api/orders" \
    -H "Content-Type: application/json" \
    -d "{\"orderId\":\"order-$i\",\"amount\":99.99}")
  echo "   Order $i: $RESPONSE"
done
echo

echo "4. Circuit breaker status:"
curl -sf "$ORDER_URL/api/resilience/status" | jq .
echo

echo "5. Setting payment-service to FAIL mode..."
curl -sf -X POST "$PAYMENT_URL/admin/mode" \
  -H "Content-Type: application/json" \
  -d '{"mode":"FAIL"}' | jq .
echo

echo "6. Firing 8 orders to trip the breaker..."
for i in 4 5 6 7 8 9 10 11; do
  RESPONSE=$(curl -s -X POST "$ORDER_URL/api/orders" \
    -H "Content-Type: application/json" \
    -d "{\"orderId\":\"order-$i\",\"amount\":49.99}")
  echo "   Order $i: $RESPONSE"
done
echo

echo "7. Circuit breaker status (expect OPEN):"
curl -sf "$ORDER_URL/api/resilience/status" | jq .
echo

echo "8. Next order should fail fast via fallback (no waiting)..."
START=$(date +%s%3N)
RESPONSE=$(curl -s -X POST "$ORDER_URL/api/orders" \
  -H "Content-Type: application/json" \
  -d '{"orderId":"order-fallback","amount":19.99}')
END=$(date +%s%3N)
ELAPSED=$((END - START))
echo "   Response ($ELAPSED ms): $RESPONSE"
echo

echo "9. Waiting 15s for HALF_OPEN trial window..."
sleep 15
echo

echo "10. Resetting payment-service to HEALTHY..."
curl -sf -X POST "$PAYMENT_URL/admin/mode" \
  -H "Content-Type: application/json" \
  -d '{"mode":"HEALTHY"}' | jq .
echo

echo "11. Placing recovery orders (HALF_OPEN trial calls)..."
for i in 1 2 3; do
  RESPONSE=$(curl -sf -X POST "$ORDER_URL/api/orders" \
    -H "Content-Type: application/json" \
    -d "{\"orderId\":\"order-recovered-$i\",\"amount\":29.99}")
  echo "   $RESPONSE"
done
echo

echo "12. Final circuit breaker status (expect CLOSED):"
curl -sf "$ORDER_URL/api/resilience/status" | jq .
echo
echo "=== Demo complete ==="
