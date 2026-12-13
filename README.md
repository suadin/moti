# moti

Grobe Kalorien- und Aktivitätserfassung für Android: ein Tipp auf ein Feld
trägt ein, Widgets erledigen das direkt vom Startbildschirm. Aus dem
Kaloriensaldo wird über Wochen und Monate ein nachhaltiger Kilo-Verlauf.
Real gewogene Kilos werden getrennt erfasst.

## Installation

Die App wird auf dem Rechner gebaut und per USB auf das Pixel installiert.
Minimal ist Android 8 (API 26); getestet wird auf einem Pixel.

### 1. Werkzeuge auf dem Rechner

**Empfohlen: Android Studio** (bringt JDK und Android SDK mit).

- Android Studio installieren, beim ersten Start das SDK mitinstallieren.
- Alternativ nur Kommandozeile: JDK 17 oder neuer und die Android
  `cmdline-tools`, danach SDK 35 und Build-Tools installieren:

  ```sh
  sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
  ```

### 2. Projekt bauen und aufs Pixel bringen

1. Auf dem Pixel: Einstellungen → Über das Telefon → 7× auf „Build-Nummer",
   dann Entwickleroptionen → **USB-Debugging** an.
2. Pixel per USB verbinden, Rückfrage am Telefon bestätigen.
3. Bauen und starten:

   ```sh
   cd ~/Projects/repos/moti
   ./start.sh
   ```

   `start.sh` baut die Debug-App, installiert sie und öffnet sie. Ohne Gerät
   nur bauen:

   ```sh
   ./gradlew assembleDebug   # app/build/outputs/apk/debug/app-debug.apk
   ```

Mit Android Studio: `File → Open` → `~/Projects/repos/moti`, Gradle-Sync
abwarten, Gerät oben auswählen und ▶ drücken. Das SDK wird automatisch geladen.

Falls Gradle das SDK nicht findet, `local.properties` anlegen:

```properties
sdk.dir=/home/DEIN_NAME/Android/Sdk
```

### 3. Widget hinzufügen

Langes Drücken auf den Startbildschirm → **Widgets** → **moti**. Es gibt zwei
Widgets:

- **moti – Kalorien** (4×2): Felder für Essen und Aktivität.
- **moti – Shawarma** (1×1): ein Icon, ein Feld. Ein Tipp bucht Shawarma.

Ein Tipp bucht sofort, ohne die App zu öffnen; ein kurzer Hinweis zeigt den
Eintrag an.

## Bedienung

- **Heute:** Felder für Essen und Aktivität. Ein Tipp trägt mit Zeitstempel ein.
- **Widget „Shawarma":** 1×1-Icon auf dem Startbildschirm, ein Tipp trägt ein.
- **Verlauf:** Saldo der letzten 7/30 Tage, kumulierter Verlauf als Graph,
  reale Kilos und die letzten Einträge (löschbar).
- **Kartei:** Die Startwerte sind bewusst grob und lassen sich später anpassen.

### Berechnung

```
Saldo        = Summe(Essen) − Summe(Aktivität)
nachhaltig   = Saldo ÷ 7000   → kg Fett (positiv = zugenommen)
```

Reale Kilos kommen separat über „Gewicht eintragen" hinein und verändern den
Kaloriensaldo nicht.

## Aufbau

| Pfad | Zweck |
| --- | --- |
| `app/` | Android-App (Kotlin, Jetpack Compose, Glance, Room) |
| `app/src/main/java/de/suadin/moti/data/` | Datenmodell, DAOs, Room, Repository |
| `app/src/main/java/de/suadin/moti/domain/` | reine Rechenlogik (kcal → kg, Tage) |
| `app/src/main/java/de/suadin/moti/ui/` | Oberfläche und Verlaufsgraph |
| `app/src/main/java/de/suadin/moti/widget/` | Startbildschirm-Widget |
| `gradle/` | Versionen und Gradle-Wrapper |
| `tests/` | Hinweise zu Unit- und Gerätetests |

Ein NAS-Sync und eine Web-Ansicht sind als späterer Meilenstein geplant
(siehe [MILESTONES.md](MILESTONES.md)).

## Tests

```sh
./gradlew testDebugUnitTest          # Unit-Tests, kein Gerät nötig
./gradlew connectedDebugAndroidTest  # Gerät/Emulator nötig
```

HTML-Reports: `app/build/reports/tests/testDebugUnitTest/index.html`.

## Änderungen

Versionsgeschichte: [CHANGELOG.md](CHANGELOG.md).

## Lizenz

Code: MIT. Dokumentation: CC BY 4.0. Siehe [LICENSE](LICENSE).
