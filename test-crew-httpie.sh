#!/usr/bin/env bash
# Tests USpace - Add Crew Member with HTTPie
# Prérequis: http (HTTPie) installé, serveur démarré sur :8181

BASE="http://localhost:8181"
CRUISE="JUPITER_MOONS_EXPLORATION_2085"

set -u  # fail on undefined var

if ! command -v http >/dev/null 2>&1; then
  echo "❌ HTTPie (http) n'est pas installé. Sur macOS: brew install httpie"
  exit 1
fi

# Dossier temporaire pour les payloads et sorties
WORKDIR="$(mktemp -d -t uspace-httpie-XXXXXX)"
echo "🗂️  Dossier de travail: $WORKDIR"

# --- Payloads JSON ---
cat > "$WORKDIR/post-crew.json" <<'JSON'
{
  "name": "John Doe",
  "employeeId": "ABC123"
}
JSON

cat > "$WORKDIR/post-crew-not-found.json" <<'JSON'
{
  "name": "Ghost Crew",
  "employeeId": "GHOST01"
}
JSON

cat > "$WORKDIR/post-crew-duplicate.json" <<'JSON'
{
  "name": "John Doe",
  "employeeId": "ABC123"
}
JSON

cat > "$WORKDIR/post-crew-invalid-id.json" <<'JSON'
{
  "name": "Jane Doe",
  "employeeId": "abc-123"
}
JSON

cat > "$WORKDIR/post-crew-missing-id.json" <<'JSON'
{
  "name": "No Id Here"
}
JSON

cat > "$WORKDIR/post-crew-no-cabin.json" <<'JSON'
{
  "name": "Second Crew",
  "employeeId": "DEF456"
}
JSON

# --- Helpers ---
# run_request METHOD PATH [<file] EXPECTED_STATUS [OPTIONAL_EXPECTED_ERROR_CODE]
run_request() {
  local method="$1"; shift
  local path="$1"; shift
  local expected="$1"; shift
  local expected_error="${1:-}"  # optionnel (pour vérifier le champ "error")

  local out="$WORKDIR/out-$(echo "$method$path" | tr '/: ' '_').txt"

  echo
  echo "▶️  $method $BASE$path"
  echo "    (statut attendu: $expected${expected_error:+, error: $expected_error})"

  # On imprime headers + body, et on capture dans un fichier
  # - raw body si on redirige depuis un fichier JSON (fait à l'appel)
  # - Content-Type fixé à application/json si POST
  if [[ "$method" == "POST" ]]; then
    # le corps doit être fourni via redirection d'entrée par l'appelant
    http --timeout 10 --print=HhBb \
      POST "$BASE$path" Content-Type:application/json \
      | tee "$out"
  else
    http --timeout 10 --print=HhBb \
      "$method" "$BASE$path" \
      | tee "$out"
  fi

  # Extraire le code HTTP de la dernière ligne de status
  local code
  code="$(grep -Eo 'HTTP/[^ ]+ [0-9]{3}' "$out" | tail -1 | awk '{print $2}')"

  if [[ "$code" == "$expected" ]]; then
    echo "✅ Status OK ($code)"
  else
    echo "❌ Status KO (reçu $code, attendu $expected)"
  fi

  # Vérifier le code d'erreur JSON si demandé
  if [[ -n "$expected_error" ]]; then
    if grep -q "\"error\":\s*\"$expected_error\"" "$out"; then
      echo "✅ Corps contient error=\"$expected_error\""
    else
      echo "❌ Corps ne contient pas error=\"$expected_error\""
    fi
  fi
}

check_crew_id_present() {
  local out="$WORKDIR/get-cruise.txt"
  echo
  echo "🔎 Vérification que crewMembersIds contient \"ABC123\""
  http --timeout 10 --print=HhBb GET "$BASE/cruises/$CRUISE" | tee "$out"
  if grep -q '"crewMembersIds"' "$out" && grep -q '"ABC123"' "$out"; then
    echo "✅ Présent dans crewMembersIds"
  else
    echo "❌ Pas trouvé dans crewMembersIds"
  fi
}

echo "ℹ️  Assure-toi que le serveur est démarré (mvn exec:java)."
sleep 0.5

# --- Scénarios ---

# 1) POST OK (201)
#    Ajoute un membre d'équipage ABC123 (consomme 1 cabine STANDARD)
cat "$WORKDIR/post-crew.json" | run_request POST "/cruises/$CRUISE/crewMembers" 201

# 2) GET cruise (200) et vérifier que ABC123 apparaît dans crewMembersIds
check_crew_id_present

# 3) POST Duplicate (400, CREW_MEMBER_ALREADY_EXISTS)
cat "$WORKDIR/post-crew-duplicate.json" | run_request POST "/cruises/$CRUISE/crewMembers" 400 "CREW_MEMBER_ALREADY_EXISTS"

# 4) POST invalid id (400, INVALID_EMPLOYEE_ID_FORMAT)
cat "$WORKDIR/post-crew-invalid-id.json" | run_request POST "/cruises/$CRUISE/crewMembers" 400 "INVALID_EMPLOYEE_ID_FORMAT"

# 5) POST not found cruise (404, CRUISE_NOT_FOUND)
cat "$WORKDIR/post-crew-not-found.json" | run_request POST "/cruises/UNKNOWN_CRUISE/crewMembers" 404 "CRUISE_NOT_FOUND"

# 6) POST missing employeeId (400, MISSING_PARAMETER)
cat "$WORKDIR/post-crew-missing-id.json" | run_request POST "/cruises/$CRUISE/crewMembers" 400 "MISSING_PARAMETER"

# 7) POST second membre quand STANDARD épuisée (400, CABIN_TYPE_NOT_AVAILABLE)
cat "$WORKDIR/post-crew-no-cabin.json" | run_request POST "/cruises/$CRUISE/crewMembers" 400 "CABIN_TYPE_NOT_AVAILABLE"

echo
echo "🏁 Terminé. Sorties dans: $WORKDIR"
