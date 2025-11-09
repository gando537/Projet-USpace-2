#!/usr/bin/env bash
# HTTPie test runner for USpace "Excursions" (macOS/Linux)
set -Eeuo pipefail

HTTP=${HTTP:-http}
HTTP_TIMEOUT=${HTTP_TIMEOUT:-5}
BASE_URL=${BASE_URL:-http://localhost:8181}
CRUISE_ID=${CRUISE_ID:-JUPITER_MOONS_EXPLORATION_2085}
PLANET_NAME=${PLANET_NAME:-Mars}

LOG_ROOT=${LOG_ROOT:-logs}
TS=$(date +"%Y%m%d_%H%M%S")
LOG_DIR="$LOG_ROOT/excursions_$TS"
DATA_DIR="$LOG_DIR/data"
STEP=0

# Cruise window (selon README du projet)
CRUISE_DEPART="2085-01-25T12:00"
CRUISE_END="2085-02-01T12:00"

# Fenêtre planète dans la croisière
PLANET_ARRIVAL="2085-01-26T12:00"
PLANET_DEPART="2085-01-30T12:00"

# Excursion OK
EXC_OK_NAME="Excursion Mars Alpha"
EXC_OK_DESC="Découvrez la planète rouge!"
EXC_OK_START="2085-01-27T12:00"
EXC_OK_DURATION=2
EXC_OK_CAPACITY=10

# Variantes d'erreur
EXC_START_BEFORE_ARRIVAL="2085-01-26T11:00"
EXC_END_AFTER_DEPART_START="2085-01-30T11:00"
EXC_BAD_DURATION=0
EXC_BAD_CAPACITY=0
UNKNOWN_CRUISE="UNKNOWN_CRUISE_42"
UNKNOWN_PLANET="Neptune"

have_cmd(){ command -v "$1" >/dev/null 2>&1; }

mkdir -p "$LOG_DIR" "$DATA_DIR"
echo "==> Logs: $LOG_DIR"
echo "==> BASE_URL=$BASE_URL  CRUISE_ID=$CRUISE_ID  PLANET_NAME=$PLANET_NAME"

# ---------- helpers : bookmark par label (pas de glob) ----------
begin_step(){ # begin_step "label" -> echo dir + bookmark
  local label="$1"
  local dir="$LOG_DIR/$(printf "%02d_%s" "$STEP" "$label")"
  STEP=$((STEP+1))
  mkdir -p "$dir"
  printf "%s" "$dir" > "$LOG_DIR/_last_${label}"
  echo "$dir"
}
dir_of(){ cat "$LOG_DIR/_last_${1}"; }
extract_status(){ sed -n 's/^HTTP\/[0-9.]* \([0-9][0-9][0-9]\).*/\1/p' "$1" | head -n1; }

run_http(){ # run_http "label" METHOD URL [items...]
  local label="$1"; shift
  local method="$1"; shift
  local url="$1"; shift
  local dir; dir=$(begin_step "$label")

  # 1) Raw (status+headers+body)
  "$HTTP" -v --pretty=none --timeout="$HTTP_TIMEOUT" "$method" "$url" "$@" \
    > "$dir/raw.txt" 2>&1 || true
  local st; st=$(extract_status "$dir/raw.txt" || true)
  printf "%s" "${st:-}" > "$dir/status.txt"

  # 2) Body
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=b "$method" "$url" "$@" \
    > "$dir/body.json" 2> "$dir/body.stderr" || true

  # 3) Headers
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=H "$method" "$url" "$@" \
    > "$dir/headers.txt" 2> "$dir/headers.stderr" || true

  echo "→ [$label] HTTP ${st:-"(no status)"}  (logs: $(basename "$dir"))"
}

# *** IMPORTANT ***
# Pour les POST avec JSON, on ré-injecte le body **à chaque** requête.
run_http_json_file(){ # run_http_json_file "label" METHOD URL file.json
  local label="$1"; shift
  local method="$1"; shift
  local url="$1"; shift
  local jf="$1"
  local dir; dir=$(begin_step "$label")

  # 1) Raw
  "$HTTP" -v --pretty=none --timeout="$HTTP_TIMEOUT" "$method" "$url" Content-Type:application/json < "$jf" \
    > "$dir/raw.txt" 2>&1 || true
  local st; st=$(extract_status "$dir/raw.txt" || true)
  printf "%s" "${st:-}" > "$dir/status.txt"

  # 2) Body
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=b "$method" "$url" Content-Type:application/json < "$jf" \
    > "$dir/body.json" 2> "$dir/body.stderr" || true

  # 3) Headers
  "$HTTP" --pretty=none --timeout="$HTTP_TIMEOUT" --print=H "$method" "$url" Content-Type:application/json < "$jf" \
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
assert_status_one_of(){ # assert_status_one_of "201,400" "label"
  local exp_csv="$1" label="$2" dir; dir=$(dir_of "$label")
  local got=""; [ -f "$dir/status.txt" ] && got=$(cat "$dir/status.txt")
  local ok="no"; IFS=',' read -r -a arr <<< "$exp_csv"
  for e in "${arr[@]}"; do [ "$got" = "$e" ] && ok="yes"; done
  if [ "$ok" != "yes" ]; then
    echo "✖ [$label] attendu ∈ {$exp_csv}, obtenu ${got:-"(vide)"}"
    echo "  Voir: $dir/raw.txt"
    exit 1
  fi
  echo "✔ [$label] $got (∈ {$exp_csv})"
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
assert_body_contains_any(){ # assert_body_contains_any "label" "needle1" "needle2" ...
  local label="$1"; shift
  local dir; dir=$(dir_of "$label")
  local ok="no"
  for n in "$@"; do
    if grep -q --fixed-strings "$n" "$dir/body.json" 2>/dev/null; then ok="yes"; break; fi
  done
  if [ "$ok" != "yes" ]; then
    echo "✖ [$label] body ne contient aucun des motifs attendus:"
    for n in "$@"; do echo "   - $n"; done
    echo "  Voir: $dir/body.json"
    exit 1
  fi
  echo "✔ [$label] body contient au moins un motif attendu"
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

# ---------- payloads ----------
cat > "$DATA_DIR/planet_ok.json" <<JSON
{"name":"$PLANET_NAME","arrivalDateTime":"$PLANET_ARRIVAL","departureDateTime":"$PLANET_DEPART"}
JSON

cat > "$DATA_DIR/exc_ok.json" <<JSON
{"name":"$EXC_OK_NAME","description":"$EXC_OK_DESC","startDateTime":"$EXC_OK_START","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_missing_name.json" <<JSON
{"description":"$EXC_OK_DESC","startDateTime":"$EXC_OK_START","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_missing_description.json" <<JSON
{"name":"$EXC_OK_NAME","startDateTime":"$EXC_OK_START","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_missing_start.json" <<JSON
{"name":"$EXC_OK_NAME","description":"$EXC_OK_DESC","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_missing_duration.json" <<JSON
{"name":"$EXC_OK_NAME","description":"$EXC_OK_DESC","startDateTime":"$EXC_OK_START","capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_missing_capacity.json" <<JSON
{"name":"$EXC_OK_NAME","description":"$EXC_OK_DESC","startDateTime":"$EXC_OK_START","duration":$EXC_OK_DURATION}
JSON

cat > "$DATA_DIR/exc_bad_duration.json" <<JSON
{"name":"BadDuration","description":"X","startDateTime":"$EXC_OK_START","duration":$EXC_BAD_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_bad_capacity.json" <<JSON
{"name":"BadCapacity","description":"X","startDateTime":"$EXC_OK_START","duration":$EXC_OK_DURATION,"capacity":$EXC_BAD_CAPACITY}
JSON

cat > "$DATA_DIR/exc_start_before_arrival.json" <<JSON
{"name":"StartBeforeArrival","description":"X","startDateTime":"$EXC_START_BEFORE_ARRIVAL","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

cat > "$DATA_DIR/exc_end_after_depart.json" <<JSON
{"name":"EndAfterDepart","description":"X","startDateTime":"$EXC_END_AFTER_DEPART_START","duration":$EXC_OK_DURATION,"capacity":$EXC_OK_CAPACITY}
JSON

# ---------- TESTS ----------

# 00 — Health
run_http "health" GET "$BASE_URL/health"
assert_status 200 "health"

# 01 — Ajout planète (idempotent: 201 ou 400 PLANET_ALREADY_EXISTS)
run_http_json_file "planet_add" POST "$BASE_URL/cruises/$CRUISE_ID/planets" "$DATA_DIR/planet_ok.json"
assert_status_one_of "201,400" "planet_add"
if [ "$(cat "$(dir_of planet_add)/status.txt")" = "400" ]; then
  assert_body_contains "planet_add" "PLANET_ALREADY_EXISTS"
fi

# 02 — GET cruise (planète présente)
run_http "cruise_get_initial" GET "$BASE_URL/cruises/$CRUISE_ID"
assert_status 200 "cruise_get_initial"
if have_cmd jq; then
  assert_jq "cruise_get_initial" ".planets[] | select(.name==\"$PLANET_NAME\") | .name" "$PLANET_NAME"
else
  assert_body_contains "cruise_get_initial" "\"name\": \"$PLANET_NAME\""
fi

# 10 — POST excursion OK
run_http_json_file "post_exc_ok" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_ok.json"
assert_status 201 "post_exc_ok"

# 11 — GET cruise après ajout: excursion listée
run_http "cruise_get_after_ok" GET "$BASE_URL/cruises/$CRUISE_ID"
assert_status 200 "cruise_get_after_ok"
if have_cmd jq; then
  assert_jq "cruise_get_after_ok" ".planets[] | select(.name==\"$PLANET_NAME\") | .excursions[] | select(.name==\"$EXC_OK_NAME\") | .name" "$EXC_OK_NAME"
else
  assert_body_contains "cruise_get_after_ok" "\"excursions\""
  assert_body_contains "cruise_get_after_ok" "\"name\": \"$EXC_OK_NAME\""
fi

# 20 — MISSING_PARAMETER (400) — on accepte aussi les corps qui contiennent seulement le message.
for f in exc_missing_name.json exc_missing_description.json exc_missing_start.json exc_missing_duration.json exc_missing_capacity.json; do
  label="post_${f%.json}"
  run_http_json_file "$label" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/$f"
  assert_status 400 "$label"
  # Certains mappers renvoient "MISSING_PARAMETER", d'autres seulement "Missing parameter:".
  assert_body_contains_any "$label" "\"error\": \"MISSING_PARAMETER\"" "Missing parameter:"
done

# 30 — duration <= 0 (400 INVALID_PARAMETER)
run_http_json_file "post_bad_duration" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_bad_duration.json"
assert_status 400 "post_bad_duration"
assert_body_contains_any "post_bad_duration" "\"error\": \"INVALID_PARAMETER\"" "Excursion duration must be greater than 0."

# 31 — capacity <= 0 (400 INVALID_PARAMETER)
run_http_json_file "post_bad_capacity" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_bad_capacity.json"
assert_status 400 "post_bad_capacity"
assert_body_contains_any "post_bad_capacity" "\"error\": \"INVALID_PARAMETER\"" "Excursion capacity must be greater than 0."

# 40 — CRUISE_NOT_FOUND (404)
run_http_json_file "post_unknown_cruise" POST "$BASE_URL/cruises/$UNKNOWN_CRUISE/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_ok.json"
assert_status 404 "post_unknown_cruise"
assert_body_contains_any "post_unknown_cruise" "\"error\": \"CRUISE_NOT_FOUND\"" "Cruise not found"

# 41 — PLANET_NOT_FOUND (404)
run_http_json_file "post_unknown_planet" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$UNKNOWN_PLANET/excursions" "$DATA_DIR/exc_ok.json"
assert_status 404 "post_unknown_planet"
assert_body_contains_any "post_unknown_planet" "\"error\": \"PLANET_NOT_FOUND\"" "Planet not found"

# 42 — EXCURSION_ALREADY_EXISTS (400)
run_http_json_file "post_exc_duplicate" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_ok.json"
assert_status 400 "post_exc_duplicate"
assert_body_contains_any "post_exc_duplicate" "\"error\": \"EXCURSION_ALREADY_EXISTS\"" "Excursion already exists"

# 43 — start < arrival (400 INVALID_EXCURSION)
run_http_json_file "post_start_before_arrival" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_start_before_arrival.json"
assert_status 400 "post_start_before_arrival"
assert_body_contains_any "post_start_before_arrival" "\"error\": \"INVALID_EXCURSION\"" "Invalid excursion"

# 44 — end > depart (400 INVALID_EXCURSION)
run_http_json_file "post_end_after_depart" POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" "$DATA_DIR/exc_end_after_depart.json"
assert_status 400 "post_end_after_depart"
assert_body_contains_any "post_end_after_depart" "\"error\": \"INVALID_EXCURSION\"" "Invalid excursion"

echo
echo "✅ Tous les tests ont réussi."
echo "🗂️  Détails: $LOG_DIR"
