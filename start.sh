#!/bin/sh
# Baut die Debug-App und startet sie auf einem angeschlossenen Android-Gerät.
# Voraussetzungen: JDK 17+, Android SDK, adb im PATH, USB-Debugging am Pixel an.
set -e
cd "$(dirname "$0")"

if [ ! -x ./gradlew ]; then
    echo "gradlew fehlt oder ist nicht ausführbar." >&2
    exit 1
fi

./gradlew installDebug

if command -v adb >/dev/null 2>&1; then
    adb shell am start -n de.suadin.moti/.ui.MainActivity
else
    echo "Fertig. adb nicht gefunden, App bitte am Gerät starten."
fi
