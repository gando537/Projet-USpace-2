#!/usr/bin/env bash
# HTTPie test runner for USpace "Booking Cost" (macOS/Linux)
set -Eeuo pipefail

# ---- Config (override via env) ----
HTTP=${HTTP:-http}
HTTP_TIMEOUT=${HTTP_TIMEOUT:-5}
BASE_URL=${BASE_URL:-http://localhost:8181}
CRUISE_ID=${CRUISE_ID:-JUPITER_MOONS_EXPLORATION_2085}
CABIN_TYPE=${CABIN_TYPE:-DELUXE}

# Référence croisière
CRUISE_DEPART="2085-01-25T12:00"

# Cas
BOOKING_EARLY_ISO=${BOOKING_EARLY_ISO:-"2085-01-17T12:00"}  # >= 7 jours avant
BOOKING_LATE_ISO=${BOOKING_LATE_ISO:-"2085-01-22T12:00"}   # < 7 jours avant

# Attendus DELUXE
EXPECTED_COST_EARLY=${EXPECTED_COST_EARLY:-"2999.98"}
EXPECTED_COST_LATE=${EXPECTED_COST_LATE:-"5999.97"}

# ---- Logs ----
LOG_ROOT=${LOG_ROOT:-logs}
TS=$(date +"%Y%m%d_%H%M%S")
LOG_DIR="$LOG_ROOT/booking_cost_$TS"
DATA_DIR="$LOG_DIR/data"
STEP=0

mkdir -p "$LOG_DIR" "$DATA_DIR"
echo "==> Logs: $LOG_DIR"
echo "==> BASE_URL=$BASE_URL  CRUISE_ID=$CRUISE_ID  CABIN=$CABIN_TYPE"

# ---- Helpers infra ----
have_cmd(){ command -v "$1" >/dev/null 2>&1; }

begin_step(){ # begin_step "label" -> echo dir + bookmark
  local label="$1"
  local dir="$LOG_DIR/$(printf "%02d_%s" "$STEP" "$label")"
  STEP=$((STEP+1))
  mkdir -p "$dir"
  printf "%s" "$dir" > "$LOG_DIR/_last_${label}"
  echo "$dir"
}
dir_of(){ cat "$LOG_DIR/_last_${1}"; }

# extrait le code HTTP depuis -v (qui contient "HTTP/1.1 200 OK")
extract_status(){ sed -n 's/^HTTP\/[0-9.]* \([0-9][0-9][0-9]\).*/\1/p' "$1" | head -n1; }

run_http(){ # run_http "label" METHOD URL [items...]
  local label="$1"; shift
  local method="$1"; shift
  local url="$1"; shift
  local dir; dir=$(begin_step "$label")

  # 1) Raw (req+resp, inclut la ligne de statut)
  "$HTTP" -v --pretty=none --timeout="$HTTP_TIMEOUT" "$method" "$url" "$@" \
    > "$dir/raw.txt" 2>&1 || true
  local st; st=$(extract_status "$dir/raw.txt" || true)
  printf "%s" "${st:-}" > "$dir/status.txt"

  # 2) Body seul (réponse)
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=b "$method" "$url" "$@" \
    > "$dir/body.json" 2> "$dir/body.stderr" || true

  # 3) Headers seuls (*** réponse: 'h' minuscule ***)
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=h "$method" "$url" "$@" \
    > "$dir/headers.txt" 2> "$dir/headers.stderr" || true

  echo "→ [$label] HTTP ${st:-"(no status)"}  (logs: $(basename "$dir"))"
}

# POST JSON (réinjecte le body à chaque appel)
run_http_json_file(){ # run_http_json_file "label" METHOD URL file.json
  local label="$1"; shift
  local method="$1"; shift
  local url="$1"; shift
  local jf="$1"
  local dir; dir=$(begin_step "$label")

  "$HTTP" -v --pretty=none --timeout="$HTTP_TIMEOUT" "$method" "$url" Content-Type:application/json < "$jf" \
    > "$dir/raw.txt" 2>&1 || true
  local st; st=$(extract_status "$dir/raw.txt" || true)
  printf "%s" "${st:-}" > "$dir/status.txt"

  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=b "$method" "$url" Content-Type:application/json < "$jf" \
    > "$dir/body.json" 2> "$dir/body.stderr" || true

  # *** réponse headers: h (minuscule) ***
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=h "$method" "$url" Content-Type:application/json < "$jf" \
    > "$dir/headers.txt" 2> "$dir/headers.stderr" || true

  echo "→ [$label] HTTP ${st:-"(no status)"}  (logs: $(basename "$dir"))"
}

assert_status(){ # assert_status 200 "label"
  local expected="$1" label="$2" dir; dir=$(dir_of "$label")
  local got=""; [ -f "$dir/status.txt" ] && got=$(cat "$dir/status.txt")
  if [ "$got" != "$expected" ]; then
    echo "✖ [$label] attendu $expected, obtenu ${got:-"(vide)"}"
    echo "  Voir: $dir/raw.txt"
    exit 1
  fi
  echo "✔ [$label] $expected"
}

assert_body_contains(){ # assert_body_contains "label" "needle"
  local label="$1" needle="$2" dir; dir=$(dir_of "$label")
  if ! grep -q --fixed-strings "$needle" "$dir/body.json" 2>/dev/null; then
    echo "✖ [$label] body ne contient pas: $needle"
    echo "  Voir: $dir/body.json"
    exit 1
  fi
  echo "✔ [$label] body contient: $needle"
}

assert_jq(){ # assert_jq "label" 'jq_filter' "expected"
  local label="$1" filter="$2" expected="$3" dir; dir=$(dir_of "$label")
  if ! have_cmd jq; then
    echo "(info) jq non trouvé, skip assert_jq pour $label"; return 0
  fi
  local val; val=$(jq -r "$filter" "$dir/body.json" 2>/dev/null || echo "")
  if [ "$val" != "$expected" ]; then
    echo "✖ [$label] jq:$filter -> attendu '$expected', obtenu '${val:-"(vide)"}'"
    echo "  Voir: $dir/body.json"
    exit 1
  fi
  echo "✔ [$label] jq:$filter == '$expected'"
}

# ---- Headers parsing ----
get_header(){ # get_header "label" "Header-Name" (dans reponse)
  local label="$1" hdr="$2" dir; dir=$(dir_of "$label")
  awk -v H="$hdr" 'BEGIN{IGNORECASE=1} $0 ~ "^"H": " {sub("^[^:]*: *",""); sub("\r$",""); print}' "$dir/headers.txt" | tail -n1
}
last_path_segment(){ local s="$1"; s="${s%%\?*}"; echo "${s##*/}"; }

# ---- Payloads ----
cat > "$DATA_DIR/booking_early.json" <<JSON
{
  "travelers": [
    { "name": "Alice", "category": "adult" },
    { "name": "Charlie", "category": "child" }
  ],
  "cabinType": "$CABIN_TYPE",
  "bookingDateTime": "$BOOKING_EARLY_ISO",
  "accountUsername": "alice123"
}
JSON

cat > "$DATA_DIR/booking_late.json" <<JSON
{
  "travelers": [
    { "name": "Alice", "category": "adult" },
    { "name": "Charlie", "category": "child" }
  ],
  "cabinType": "$CABIN_TYPE",
  "bookingDateTime": "$BOOKING_LATE_ISO",
  "accountUsername": "alice123"
}
JSON

# ========= TESTS =========

# 00 — Health
run_http "00_health" GET "$BASE_URL/health"
assert_status 200 "00_health"

# 10 — POST booking EARLY -> 201 + Location (ou fallback body.bookingId)
run_http_json_file "00_post_early" POST "$BASE_URL/cruises/$CRUISE_ID/bookings" "$DATA_DIR/booking_early.json"
assert_status 201 "00_post_early"
LOC_EARLY="$(get_header "00_post_early" "Location")"
if [ -z "$LOC_EARLY" ]; then
  # Fallback: certains mappers renvoient l'ID dans le body
  if have_cmd jq; then
    BOOKING_EARLY_ID="$(jq -r '.bookingId // empty' "$(dir_of 00_post_early)/body.json")"
  else
    BOOKING_EARLY_ID=""
  fi
  if [ -n "${BOOKING_EARLY_ID:-}" ]; then
    echo "(info) pas d'header Location, fallback .bookingId=$BOOKING_EARLY_ID"
  else
    echo "✖ [00_post_early] En-tête Location manquant et aucun bookingId dans le corps"
    echo "  Voir: $(dir_of 00_post_early)/headers.txt et body.json"
    exit 1
  fi
else
  BOOKING_EARLY_ID="$(last_path_segment "$LOC_EARLY")"
fi

# 11 — GET booking EARLY -> 200 + cost == 2999.98
run_http "01_get_early" GET "$BASE_URL/cruises/$CRUISE_ID/bookings/$BOOKING_EARLY_ID"
assert_status 200 "01_get_early"
if have_cmd jq; then
  assert_jq "01_get_early" '.cruiseId' "$CRUISE_ID"
  assert_jq "01_get_early" '.bookingId' "$BOOKING_EARLY_ID"
  assert_jq "01_get_early" '.cost|tostring' "$EXPECTED_COST_EARLY"
else
  assert_body_contains "01_get_early" "\"cruiseId\": \"$CRUISE_ID\""
  assert_body_contains "01_get_early" "\"bookingId\": \"$BOOKING_EARLY_ID\""
  assert_body_contains "01_get_early" "\"cost\": $EXPECTED_COST_EARLY"
fi

# 20 — POST booking LATE -> 201 + Location (ou fallback)
run_http_json_file "02_post_late" POST "$BASE_URL/cruises/$CRUISE_ID/bookings" "$DATA_DIR/booking_late.json"
assert_status 201 "02_post_late"
LOC_LATE="$(get_header "02_post_late" "Location")"
if [ -z "$LOC_LATE" ]; then
  if have_cmd jq; then
    BOOKING_LATE_ID="$(jq -r '.bookingId // empty' "$(dir_of 02_post_late)/body.json")"
  else
    BOOKING_LATE_ID=""
  fi
  if [ -n "${BOOKING_LATE_ID:-}" ]; then
    echo "(info) pas d'header Location, fallback .bookingId=$BOOKING_LATE_ID"
  else
    echo "✖ [02_post_late] En-tête Location manquant et aucun bookingId dans le corps"
    echo "  Voir: $(dir_of 02_post_late)/headers.txt et body.json"
    exit 1
  fi
else
  BOOKING_LATE_ID="$(last_path_segment "$LOC_LATE")"
fi

# 21 — GET booking LATE -> 200 + cost == 5999.97
run_http "03_get_late" GET "$BASE_URL/cruises/$CRUISE_ID/bookings/$BOOKING_LATE_ID"
assert_status 200 "03_get_late"
if have_cmd jq; then
  assert_jq "03_get_late" '.cruiseId' "$CRUISE_ID"
  assert_jq "03_get_late" '.bookingId' "$BOOKING_LATE_ID"
  assert_jq "03_get_late" '.cost|tostring' "$EXPECTED_COST_LATE"
else
  assert_body_contains "03_get_late" "\"cruiseId\": \"$CRUISE_ID\""
  assert_body_contains "03_get_late" "\"bookingId\": \"$BOOKING_LATE_ID\""
  assert_body_contains "03_get_late" "\"cost\": $EXPECTED_COST_LATE"
fi

echo
echo "✅ Tous les tests booking-cost ont réussi."
echo "🗂️  Détails: $LOG_DIR"
