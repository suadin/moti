#!/bin/sh
# Baut moti, installiert es aufs Pixel und startet es.
#
# Gerät automatisch finden (Wireless-Debugging an) oder IP übergeben:
#   ./install.sh
#   ./install.sh 192.168.178.38
#   ./install.sh 192.168.178.38:33551
#
# Ist das Gerät noch nicht gekoppelt, fragt das Skript nach dem Kopplungscode
# (am Handy: Drahtloses Debugging → „Gerät koppeln mit Kopplungscode“).
set -e
cd "$(dirname "$0")"

# --- Werkzeug-Pfade -----------------------------------------------------
JAVA_HOME="${JAVA_HOME:-$HOME/.jdks/temurin-21}"
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
ADB="$ANDROID_HOME/platform-tools/adb"
export JAVA_HOME ANDROID_HOME
export PATH="$ANDROID_HOME/platform-tools:$PATH"

[ -x "$ADB" ] || { echo "adb nicht gefunden: $ADB" >&2; exit 1; }

# --- Gerät ermitteln ----------------------------------------------------
connect_svc()  { "$ADB" mdns services 2>/dev/null | awk -F'\t' '/_adb-tls-connect\._tcp/{print $3; exit}'; }
pair_svc()     { "$ADB" mdns services 2>/dev/null | awk -F'\t' '/_adb-tls-pairing\._tcp/{print $3; exit}'; }

if [ -n "$1" ]; then
    if echo "$1" | grep -q ':'; then
        ADDR="$1"
    else
        ADDR="$("$ADB" mdns services 2>/dev/null | awk -F'\t' -v ip="$1" \
            '$3 ~ "^" ip ":" && /_adb-tls-connect\._tcp/ {print $3; exit}')"
        [ -n "$ADDR" ] || ADDR="$1:5555"
    fi
else
    ADDR="$(connect_svc)"
    if [ -z "$ADDR" ]; then
        # Fallback: erstes per USB angeschlossenes Gerät
        ADDR="$("$ADB" devices | awk 'NR>1 && $2=="device" && $1 !~ /emulator/ {print $1; exit}')"
    fi
fi

[ -n "$ADDR" ] || {
    echo "Kein Gerät gefunden. Wireless-Debugging am Handy aktivieren" >&2
    echo "oder IP übergeben: ./install.sh 192.168.178.38" >&2
    exit 1
}

SERIAL="$ADDR"
echo "→ Gerät: $SERIAL"

# --- Verbinden (nur bei Netzwerk-Adressen) ------------------------------
if echo "$SERIAL" | grep -q ':'; then
    "$ADB" connect "$SERIAL" >/dev/null 2>&1 || true
    if ! "$ADB" -s "$SERIAL" get-state >/dev/null 2>&1; then
        echo "Kopplung nötig. Am Handy: Drahtloses Debugging →"
        echo "„Gerät koppeln mit Kopplungscode“ öffnen."
        PAIR=""
        i=0
        while [ -z "$PAIR" ] && [ "$i" -lt 20 ]; do
            PAIR="$(pair_svc)"
            [ -n "$PAIR" ] || sleep 1
            i=$((i + 1))
        done
        [ -n "$PAIR" ] || { echo "Kopplungs-Dienst nicht gefunden." >&2; exit 1; }
        printf 'Pairing-Code: '
        read -r CODE
        printf '%s\n' "$CODE" | "$ADB" pair "$PAIR"
        "$ADB" connect "$SERIAL" >/dev/null 2>&1 || true
        "$ADB" -s "$SERIAL" get-state >/dev/null 2>&1 || {
            echo "Verbindung fehlgeschlagen." >&2; exit 1
        }
    fi
fi

# --- Bauen, installieren, starten ---------------------------------------
echo "→ Baue APK …"
./gradlew --no-daemon :app:assembleDebug >/dev/null

echo "→ Installiere …"
"$ADB" -s "$SERIAL" install -r app/build/outputs/apk/debug/app-debug.apk

echo "→ Starte …"
"$ADB" -s "$SERIAL" shell am start -n de.suadin.moti/.ui.MainActivity >/dev/null

echo "✓ moti läuft auf $SERIAL"
