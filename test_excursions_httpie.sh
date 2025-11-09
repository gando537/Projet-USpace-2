#!/usr/bin/env bash
set -euo pipefail

# ---- Config ----
BASE_URL="${BASE_URL:-http://localhost:8181}"
CRUISE_ID="${CRUISE_ID:-JUPITER_MOONS_EXPLORATION_2085}"
PLANET_NAME="${PLANET_NAME:-Mars}"

# ---- Checks ----
command -v http >/dev/null 2>&1 || { echo "✖ HTTPie (http) manquant. Installer: pipx install httpie ou brew install httpie"; exit 1; }
command -v jq   >/dev/null 2>&1 || { echo "✖ jq manquant. Installer: brew install jq"; exit 1; }

# ---- Helpers ----
STATUS="" BODY=""

run_http() {
  # Usage: run_http METHOD URL [@jsonfile]
  # Captures STATUS (HTTP code) and BODY (response body) without quitter le script en cas de 4xx/5xx.
  local method="$1"; shift
  local url="$1"; shift
  local args=("$@")

  set +e
  # Print: Request headers + Response headers + Body (no colors)
  local out
  out="$(http --pretty=none --print=Hhb --check-status "$method" "$url" "${args[@]}" 2>&1)"
  local rc=$?
  set -e

  # STATUS: last HTTP/ line code
  STATUS="$(printf '%s\n' "$out" | sed -n 's/^HTTP\/[0-9.]* \([0-9][0-9][0-9]\).*/\1/p' | tail -1)"

  # BODY: lines after the response headers' blank line following the last HTTP/ block
  BODY="$(printf '%s\n' "$out" | awk '
    /^HTTP\// { hline=NR } { lines[NR]=$0 }
    END {
      start=0
      for(i=hline+1;i<=NR;i++){
        if(lines[i]==""){ start=i+1; break }
      }
      if(start==0) start=NR+1
      for(i=start;i<=NR;i++) print lines[i]
    }')"

  return 0  # we ne cassons pas même si 4xx/5xx (on valide nous-mêmes)
}

expect_status() {
  local expected="$1"
  local label="$2"
  if [[ "$STATUS" == "$expected" ]]; then
    echo "✔ [$label] => HTTP $STATUS"
  else
    echo "✖ [$label] => attendu $expected, obtenu $STATUS"
    echo "Body:"
    echo "$BODY" | sed 's/^/    /'
    exit 1
  fi
}

expect_json_field() {
  local jq_filter="$1"
  local expected="$2"
  local got
  got="$(printf '%s' "$BODY" | jq -r "$jq_filter" 2>/dev/null || true)"
  if [[ "$got" == "$expected" ]]; then
    echo "  ↳ champ $jq_filter = \"$expected\" ✓"
  else
    echo "  ↳ champ $jq_filter attendu \"$expected\", obtenu \"$got\" ✗"
    echo "Body:"
    echo "$BODY" | sed 's/^/    /'
    exit 1
  fi
}

json_tmp() {
  # crée un fichier JSON temporaire avec le contenu fourni sur stdin, retourne le chemin
  local f
  f="$(mktemp -t uspace_excursion_XXXX.json)"
  cat >"$f"
  echo "$f"
}

echo "==> Test Excursions via HTTPie sur $BASE_URL (cruise: $CRUISE_ID, planet: $PLANET_NAME)"

# 0) Health (optionnel)
run_http GET "$BASE_URL/health"
expect_status 200 "Health"

# 1) Préparer l’itinéraire: ajouter la planète Mars (idempotent)
planet_payload="$(json_tmp <<'JSON'
{
  "name": "Mars",
  "arrivalDateTime": "2085-01-26T12:00",
  "departureDateTime": "2085-01-30T12:00"
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets" @"$planet_payload"
if [[ "$STATUS" == "201" ]]; then
  echo "✔ Planète ajoutée (201)"
elif [[ "$STATUS" == "400" ]]; then
  # Autoriser la re-exécution si déjà ajoutée
  if echo "$BODY" | jq -e '.error == "PLANET_ALREADY_EXISTS"' >/dev/null 2>&1; then
    echo "✔ Planète déjà présente (PLANET_ALREADY_EXISTS) — ok"
  else
    echo "✖ Ajout planète a échoué (attendu 201 ou PLANET_ALREADY_EXISTS)."
    echo "$BODY"
    exit 1
  fi
else
  echo "✖ Ajout planète: statut inattendu $STATUS"
  echo "$BODY"
  exit 1
fi

# 2) POST Excursion valide
exc_ok="$(json_tmp <<'JSON'
{
  "name": "Excursion sur Mars",
  "description": "Découvrez la planète rouge!",
  "startDateTime": "2085-01-27T12:00",
  "duration": 2,
  "capacity": 10
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_ok"
expect_status 201 "POST excursion valide"

# 3) GET cruise et vérifier l’excursion listée
run_http GET "$BASE_URL/cruises/$CRUISE_ID"
expect_status 200 "GET cruise avec excursions"
# Vérif présence excursion
count="$(printf '%s' "$BODY" | jq -r --arg n "Excursion sur Mars" --arg p "$PLANET_NAME" '
  [.planets[] | select(.name==$p) | .excursions[]? | select(.name==$n)] | length
' 2>/dev/null || echo 0)"
if [[ "$count" -ge 1 ]]; then
  echo "✔ Excursion présente dans GET /cruises"
else
  echo "✖ Excursion non trouvée dans GET /cruises"
  echo "$BODY" | sed 's/^/    /'
  exit 1
fi

# 4) Unicité du nom: re-POST même excursion → 400 EXCURSION_ALREADY_EXISTS
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_ok"
expect_status 400 "POST doublon"
expect_json_field '.error' 'EXCURSION_ALREADY_EXISTS'

# 5) MISSING_PARAMETER: omettre "name"
exc_missing_name="$(json_tmp <<'JSON'
{
  "description": "Sans nom",
  "startDateTime": "2085-01-27T12:00",
  "duration": 2,
  "capacity": 10
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_missing_name"
expect_status 400 "POST missing name"
expect_json_field '.error' 'MISSING_PARAMETER'
expect_json_field '.description' 'Missing parameter: name'

# 6) duration <= 0
exc_bad_duration="$(json_tmp <<'JSON'
{
  "name": "Durée nulle",
  "description": "Test",
  "startDateTime": "2085-01-27T12:00",
  "duration": 0,
  "capacity": 5
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_bad_duration"
expect_status 400 "POST duration <= 0"
expect_json_field '.error' 'INVALID_PARAMETER'
expect_json_field '.description' 'Excursion duration must be greater than 0.'

# 7) capacity <= 0
exc_bad_capacity="$(json_tmp <<'JSON'
{
  "name": "Capacité nulle",
  "description": "Test",
  "startDateTime": "2085-01-27T12:00",
  "duration": 2,
  "capacity": 0
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_bad_capacity"
expect_status 400 "POST capacity <= 0"
expect_json_field '.error' 'INVALID_PARAMETER'
expect_json_field '.description' 'Excursion capacity must be greater than 0.'

# 8) Cruise inexistante → 404 CRUISE_NOT_FOUND
run_http POST "$BASE_URL/cruises/NON_EXISTENT/planets/$PLANET_NAME/excursions" @"$exc_ok"
expect_status 404 "POST cruise inconnue"
expect_json_field '.error' 'CRUISE_NOT_FOUND'

# 9) Planet non présente dans l’itinéraire → 404 PLANET_NOT_FOUND
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/Pluton/excursions" @"$exc_ok"
# (l'énoncé précise 404 BAD REQUEST dans le bloc, mais code et libellé montrent 404 not found)
expect_status 404 "POST planet absente"
expect_json_field '.error' 'PLANET_NOT_FOUND'

# 10) INVALID_EXCURSION: start avant l’arrivée
exc_before_arrival="$(json_tmp <<'JSON'
{
  "name": "Avant arrivée",
  "description": "Fenêtre invalide",
  "startDateTime": "2085-01-25T10:00",
  "duration": 1,
  "capacity": 3
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_before_arrival"
expect_status 400 "POST start < arrival"
expect_json_field '.error' 'INVALID_EXCURSION'

# 11) INVALID_EXCURSION: fin après départ (Mars part 2085-01-30T12:00)
exc_after_departure="$(json_tmp <<'JSON'
{
  "name": "Après départ",
  "description": "Dépasse fenêtre",
  "startDateTime": "2085-01-30T11:00",
  "duration": 2,
  "capacity": 3
}
JSON
)"
run_http POST "$BASE_URL/cruises/$CRUISE_ID/planets/$PLANET_NAME/excursions" @"$exc_after_departure"
expect_status 400 "POST end > departure"
expect_json_field '.error' 'INVALID_EXCURSION'

echo "✅ Tous les tests Excursions sont passés."
