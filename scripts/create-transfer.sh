#!/usr/bin/env bash
set -euo pipefail

curl --fail-with-body \
  -H 'Content-Type: application/json' \
  -d '{
    "sourceAccountId":"33333333-3333-3333-3333-333333333333",
    "destinationAccountId":"44444444-4444-4444-4444-444444444444",
    "amount":125.50,
    "currency":"USD"
  }' \
  http://localhost:8080/transfers
