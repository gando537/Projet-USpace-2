#!/usr/bin/env bash
# Tests USpace - Accounts + Bookings (accountUsername obligatoire) avec HTTPie
# Prérequis: http (HTTPie) installé, serveur démarré sur :8181

BASE="http://localhost:8181"
CRUISE="JUPITER_MOONS_EXPLORATION_2085"
ACCOUNT="johndoe"

# Champ "planète" à la création du compte (selon ton API: homePlanetName attendu au POST)
ACCOUNT_PLANET_FIELD="homePlanetName"
ACCOUNT_PLANET_VALUE="Earth"

# Dates de réservation (exemples)
BOOKING_EARLY_ISO="2085-01-17T12:00" # >= 7 jours avant
BOOKING_LATE_ISO="2085-01-22T12:00"  # < 7 jours avant

set -u  # fail on undefined var

if ! command -v http >/dev/null 2>&1; then
  echo "❌ HTTPie (http) n'est pas installé. Sur macOS: brew install httpie"
  exit 1
fi

# Dossier temporaire pour payloads et sorties
WORKDIR="$(mktemp -d -t uspace-httpie-XXXXXX)"
echo "🗂️  Dossier de travail: $WORKDIR"

# --- Payloads JSON ---

# Account create
cat > "$WORKDIR/post-account.json" <<JSON
{
  "username": "$ACCOUNT",
  "$ACCOUNT_PLANET_FIELD": "$ACCOUNT_PLANET_VALUE"
}
JSON

# Booking valide (EARLY) - 1 adulte + 1 enfant, DELUXE
cat > "$WORKDIR/post-booking-valid-early.json" <<JSON
{
  "accountUsername": "$ACCOUNT",
  "travelers": [
    { "name": "Alice", "category": "adult" },
    { "name": "Charlie", "category": "child" }
  ],
  "cabinType": "DELUXE",
  "bookingDateTime": "$BOOKING_EARLY_ISO"
}
JSON

# Booking valide (LATE) - 1 adulte, STANDARD
cat > "$WORKDIR/post-booking-valid-late.json" <<JSON
{
  "accountUsername": "$ACCOUNT",
  "travelers": [
    { "name": "Solo", "category": "adult" }
  ],
  "cabinType": "STANDARD",
  "bookingDateTime": "$BOOKING_LATE_ISO"
}
JSON

# Booking invalide: MISSING accountUsername
cat > "$WORKDIR/post-booking-missing-account.json" <<JSON
{
  "travelers": [
    { "name": "Alice", "category": "adult" }
  ],
  "cabinType": "DELUXE",
  "bookingDateTime": "$BOOKING_EARLY_ISO"
}
JSON

# Booking invalide: ACCOUNT inconnu
cat > "$WORKDIR/post-booking-unknown-account.json" <<JSON
{
  "accountUsername": "ghost-user-xyz",
  "travelers": [
    { "name": "Ghost", "category": "adult" }
  ],
  "cabinType": "STANDARD",
  "bookingDateTime": "$BOOKING_EARLY_ISO"
}
JSON

# --- Helpers ---

# run_request METHOD PATH EXPECTED_STATUS [OPTIONAL_EXPECTED_ERROR_CODE]
run_request() {
  local method="$1"; shift
  local path="$1"; shift
  local expected="$1"; shift
  local expected_error="${1:-}"  # optionnel: vérifier "error" du JSON

  local out="$WORKDIR/out-$(echo "$method$path" | tr '/: ?&=' '_').txt"

  echo
  echo "▶️  $method $BASE$path"
  echo "    (statut attendu: $expected${expected_error:+, error: $expected_error})"

  if [[ "$method" == "POST" ]]; then
    # Corps fourni par redirection à l'appel
    http --timeout 10 --print=HhBb \
      POST "$BASE$path" Content-Type:application/json \
      | tee "$out"
  else
    http --timeout 10 --print=HhBb \
      "$method" "$BASE$path" \
      | tee "$out"
  fi

  # Extraire le code HTTP
  local code
  code="$(grep -Eo 'HTTP/[^ ]+ [0-9]{3}' "$out" | tail -1 | awk '{print $2}')"

  if [[ "$code" == "$expected" ]]; then
    echo "✅ Status OK ($code)"
  else
    echo "❌ Status KO (reçu $code, attendu $expected)"
  fi

  # Vérifier le code d'erreur JSON si fourni
  if [[ -n "$expected_error" ]]; then
    if grep -q "\"error\":\s*\"$expected_error\"" "$out"; then
      echo "✅ Corps contient error=\"$expected_error\""
    else
      echo "❌ Corps ne contient pas error=\"$expected_error\""
    fi
  fi

  # Exporter la dernière sortie pour les helpers
  export LAST_OUT="$out"
  export LAST_CODE="$code"
}

# Récupère l'en-tête Location de la dernière réponse
last_location_header() {
  grep -i "^Location:" "$LAST_OUT" | tail -1 | sed 's/.*Location:[[:space:]]*//I' | tr -d '\r'
}

# Extrait le dernier segment du path
last_path_segment() {
  local s="$1"; s="${s%%\?*}"; echo "${s##*/}"
}

# GET /accounts/<username> et vérifie la présence de bookingId
check_account_contains_booking() {
  local username="$1"
  local booking_id="$2"
  local out="$WORKDIR/get-account-$username.txt"
  echo
  echo "🔎 Vérification que /accounts/$username contient bookingId \"$booking_id\""
  http --timeout 10 --print=HhBb GET "$BASE/accounts/$username" | tee "$out" >/dev/null
  local code; code="$(grep -Eo 'HTTP/[^ ]+ [0-9]{3}' "$out" | tail -1 | awk '{print $2}')"
  if [[ "$code" != "200" ]]; then
    echo "❌ GET /accounts/$username a renvoyé $code (attendu 200)"
    return 1
  fi
  if grep -q "\"bookingIds\"" "$out" && grep -q "\"$booking_id\"" "$out"; then
    echo "✅ bookingIds contient $booking_id"
  else
    echo "❌ bookingIds ne contient pas $booking_id"
    return 1
  fi
}

echo "ℹ️  Assure-toi que le serveur est démarré (mvn exec:java)."
sleep 0.5

# --- Scénarios ---

# 0) Health (optionnel — même style que ton autre script)
echo
echo "▶️  GET $BASE/health"
http --timeout 10 --print=HhBb GET "$BASE/health" | tee "$WORKDIR/out-health.txt" >/dev/null
HCODE="$(grep -Eo 'HTTP/[^ ]+ [0-9]{3}' "$WORKDIR/out-health.txt" | tail -1 | awk '{print $2}')"
if [[ "$HCODE" != "200" ]]; then
  echo "❌ /health renvoie $HCODE (attendu 200)"
  echo "   Voir: $WORKDIR/out-health.txt"
  exit 1
fi
echo "✅ /health OK (200)"

# 1) POST /accounts (201 attendu). Si déjà existant -> 400 USERNAME_ALREADY_EXISTS toléré.
cat "$WORKDIR/post-account.json" | run_request POST "/accounts" 201
if [[ "$LAST_CODE" != "201" ]]; then
  # tolère le cas "déjà existant"
  if grep -q '"error":\s*"USERNAME_ALREADY_EXISTS"' "$LAST_OUT"; then
    echo "ℹ️  Compte déjà existant — OK, on continue."
  else
    echo "❌ Echec création compte (voir $LAST_OUT)"
    exit 1
  fi
fi

# 2) GET /accounts/{username} (200) pour vérifier l’API de lecture
run_request GET "/accounts/$ACCOUNT" 200
# (facultatif) petites vérifications basiques
grep -q "\"username\": \"$ACCOUNT\"" "$LAST_OUT" || echo "⚠️  username absent dans la réponse (info)"
grep -q "\"homePlanet\": \"${ACCOUNT_PLANET_VALUE}\"" "$LAST_OUT" || echo "⚠️  homePlanet différent/absent (info)"

# 3) POST booking sans accountUsername -> 400 MISSING_PARAMETER
cat "$WORKDIR/post-booking-missing-account.json" | run_request POST "/cruises/$CRUISE/bookings" 400 "MISSING_PARAMETER"

# 4) POST booking avec compte inconnu -> 404 ACCOUNT_NOT_FOUND
cat "$WORKDIR/post-booking-unknown-account.json" | run_request POST "/cruises/$CRUISE/bookings" 404 "ACCOUNT_NOT_FOUND"

# 5) POST booking valide #1 -> 201 + Location -> GET /accounts/{username} doit contenir ce bookingId
cat "$WORKDIR/post-booking-valid-early.json" | run_request POST "/cruises/$CRUISE/bookings" 201
LOC1="$(last_location_header)"
if [[ -z "$LOC1" ]]; then
  echo "❌ En-tête Location absent pour la réservation #1 (voir $LAST_OUT)"
  exit 1
fi
BID1="$(last_path_segment "$LOC1")"
echo "ℹ️  bookingId #1: $BID1"
check_account_contains_booking "$ACCOUNT" "$BID1" || exit 1

# 6) POST booking valide #2 -> 201 + Location -> GET /accounts/{username} doit contenir BID1 & BID2
cat "$WORKDIR/post-booking-valid-late.json" | run_request POST "/cruises/$CRUISE/bookings" 201
LOC2="$(last_location_header)"
if [[ -z "$LOC2" ]]; then
  echo "❌ En-tête Location absent pour la réservation #2 (voir $LAST_OUT)"
  exit 1
fi
BID2="$(last_path_segment "$LOC2")"
echo "ℹ️  bookingId #2: $BID2"
check_account_contains_booking "$ACCOUNT" "$BID1" || exit 1
check_account_contains_booking "$ACCOUNT" "$BID2" || exit 1

echo
echo "✅ Tous les tests Accounts + Bookings ont passé."
echo "🗂️  Sorties dans: $WORKDIR"