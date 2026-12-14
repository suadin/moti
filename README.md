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

Am einfachsten per WLAN (Wireless-Debugging am Pixel aktiviert):

```sh
cd ~/Projects/repos/moti
./install.sh
```

`install.sh` findet das Pixel im Netz, baut, installiert und startet. IP
übergeben oder Kopplungscode eingeben geht auch:

```sh
./install.sh 192.168.178.38   # IP direkt
```

Bei erster Verbindung fragt das Skript nach dem Kopplungscode
(am Handy: Drahtloses Debugging → „Gerät koppeln mit Kopplungscode“).

Alternativ per USB-Kabel (USB-Debugging an, Kabel angeschlossen):

```sh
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

Langes Drücken auf den Startbildschirm → **Widgets** → **moti**. Es gibt vier
Widgets:

- **moti – Kalorien** (4×2): Felder für Essen und Aktivität.
- **moti – Ein Tipp** (1×1): ein Icon, ein Feld. Beim Platzieren wählst du,
  welches Lebensmittel/Getränk der Tipp bucht.
- **moti – Übersicht** (2×1, skalierbar bis 4×2): Halbkreis-Tacho für Tag,
  Woche oder Monat (Auswahl beim Platzieren). Grün = Ziel, Blau = Wasserbonus,
  Gelb = Aktivität, Rot = Überschreitung, roter Zeiger = Zufuhr.
- **moti – Aktualisieren** (1×1): ein Tipp lädt alle moti-Widgets neu.

Ein Tipp bucht sofort, ohne die App zu öffnen; ein kurzer Hinweis zeigt den
Eintrag an.

## Bedienung

- **Heute:** Felder für Essen, Aktivität und Flüssigkeit. Ein Tipp trägt mit
  Zeitstempel ein. Die Zahl am Feld zeigt, wie oft du es heute schon getippt
  hast – so fallen Doppelklicks auf.
- **Nachpflegen:** Über „Heute / Gestern / Vorgestern / vor 3 T." oben wechselst
  du den Tag. Ein Tipp bucht dann auf den gewählten Tag.
- **Rückgängig:** Der letzte Eintrag erscheint direkt unter der Tagesbilanz
  und lässt sich mit einem Tipp wieder löschen.
- **Verlauf:** Saldo der letzten 7/30 Tage, kumulierter Verlauf als Graph,
  reale Kilos und die letzten Einträge (löschbar). Der Finger auf dem Graphen
  zeigt Datum und kg des nächstgelegenen Punkts; im Querformat füllt der Graph
  den Bildschirm.
- **Kartei:** Die Startwerte sind bewusst grob und lassen sich später anpassen.

### Berechnung

```
Saldo        = Summe(Essen + Getränke) − Summe(Aktivität)
nachhaltig   = Saldo ÷ 7000            → kg Fett (positiv = zugenommen)
Tagesziel    = 2.000 kcal              → fester Referenzwert, später einstellbar
Flüssigkeit  = ab 2,0 l pro Tag: +50 kcal Verdauungsbonus (Schätzwert)
Straftag     = 3.000 kcal              → für Wochen-/Monats-Tacho bei vergessenen Tagen
```

Der Wochen-/Monatstacho rechnet über die letzten 7 bzw. 28 Tage und nimmt für
Tage ohne Eintrag einen „Straftag" von 3.000 kcal an. Solange die Historie
kürzer ist, zeigt er „Noch nicht genügend Daten".

Der Flüssigkeitsbonus ist bewusst klein und als Näherung gedacht, kein
medizinischer Wert. Reale Kilos kommen separat über „Gewicht eintragen" hinein
und verändern den Kaloriensaldo nicht.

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
