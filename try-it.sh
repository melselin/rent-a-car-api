#!/usr/bin/env bash
# Walks through a booking against a running API (docker compose up). Needs curl and jq.
set -euo pipefail

api="${1:-http://localhost:8081}/api"
from=$(date -d '+10 days' +%F)
to=$(date -d '+12 days' +%F)

call() { # method path [token] [body]
  local options=(-sS -X "$1" "$api$2" -H 'Content-Type: application/json' -w '\n%{http_code}')
  [ -n "${3:-}" ] && options+=(-H "Authorization: Bearer $3")
  [ -n "${4:-}" ] && options+=(-d "$4")
  local answer; answer=$(curl "${options[@]}")
  status=${answer##*$'\n'}
  body=${answer%$'\n'*}
}

expect() {
  echo "== $2: $status"
  [ -n "$body" ] && jq . <<<"$body"
  [ "$status" = "$1" ] || { echo "Expected $1"; exit 1; }
}

call POST /auth/register '' "{\"firstName\":\"Anna\",\"lastName\":\"Weber\",\"birthDate\":\"1995-04-12\",\"email\":\"anna$RANDOM$RANDOM@example.com\",\"password\":\"a-long-password\"}"
token=$(jq -r .token <<<"$body"); body='{"token":"..."}'
expect 201 'Register'

call GET "/cars?from=$from&to=$to"
expect 200 'Cars that are free'
car=$(jq '.items[0].id' <<<"$body")
order="{\"carId\":$car,\"startDate\":\"$from\",\"endDate\":\"$to\"}"

call POST /rentals "$token" "$order"
expect 201 'Book the first one'
rental=$(jq .id <<<"$body")

call POST /rentals "$token" "$order"
expect 409 'Book it again'

call DELETE "/rentals/$rental" "$token"
expect 204 'Cancel'

call POST /rentals '' "$order"
expect 401 'Book without signing in'
