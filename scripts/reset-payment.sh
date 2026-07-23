#!/usr/bin/env bash
set -euo pipefail

PAYMENT_URL="${PAYMENT_URL:-http://localhost:8081}"

echo "Resetting payment-service to HEALTHY mode..."
curl -sf -X POST "$PAYMENT_URL/admin/mode" \
  -H "Content-Type: application/json" \
  -d '{"mode":"HEALTHY"}' | jq .
