# Meilensteine

Die Meilensteine folgen der Entwicklung. Der erste Stand ist als Code
vorhanden, baut und besteht die Unit-Tests; ein Lauf auf einem Gerät steht
noch aus. Künftige Arbeiten sind ausdrücklich als Vorschlag gekennzeichnet.

## M1 – Gerüst

**Status:** umgesetzt, Build verifiziert, Gerät offen  
**Zeitraum:** ab 09.12.2026

- Gradle-Projekt (Kotlin, Jetpack Compose, Glance, Room)
- Datenmodell für Kartei, Einträge und reale Kilos
- Grobe Startwerte (Shawarma, Pizza, belegtes Brot, Laufen, Rudern …)

**Abschlusskriterien:** Projekt baut in Android Studio und startet auf einem
Pixel.

## M2 – Ein-Tipp-Erfassung

**Status:** umgesetzt, Build verifiziert  
**Zeitraum:** ab 09.12.2026

- Hauptseite mit Feldern für Essen und Aktivität
- Eintrag mit Zeitstempel, Tagesbilanz oben

**Abschlusskriterien:** Ein Tipp erzeugt genau einen Eintrag und aktualisiert
die Tagesbilanz.

## M3 – Widgets

**Status:** umgesetzt, Build verifiziert, auf Emulator geprüft  
**Zeitraum:** ab 09.12.2026

- Glance-Widget mit Feldern für Essen und Aktivität
- 1×1-Widget frei konfigurierbar (Auswahl beim Platzieren)
- Übersichts-Widget (Zufuhr, Verbrauch, Wasser, Saldo)
- Tipp bucht direkt, ohne die App zu öffnen

**Abschlusskriterien:** Widget lässt sich hinzufügen; ein Tipp erscheint im
Verlauf.

## M4 – Verlauf und Graph

**Status:** umgesetzt, Build verifiziert  
**Zeitraum:** ab 09.12.2026

- Saldo der letzten 7 und 30 Tage
- Kumulierter Kalorienverlauf als Graph
- nachhaltige Kilos aus dem Saldo

**Abschlusskriterien:** Graph und Werte stimmen mit den Einträgen überein.

## M5 – Reale Kilos

**Status:** umgesetzt, Build verifiziert  
**Zeitraum:** ab 09.12.2026

- reale Gewichte manuell erfassen und löschen
- Gegenüberstellung nachhaltig vs. real

**Abschlusskriterien:** reale Kilos beeinflussen den Kaloriensaldo nicht.

## M6 – Kartei bearbeiten

**Status:** Vorschlag, noch keine Commits  
**Zeitraum:** ab Januar 2027

- Felder anlegen, umbenennen, mit kcal-Wert ändern und löschen
- Reihenfolge auf Hauptseite und Widget anpassen
- Tagesumsatz und Flüssigkeitsziel einstellbar machen

**Abschlusskriterien:** Kartei ist ohne Neuinstallation vollständig pflegbar.

## M7 – NAS-Sync und Web-Ansicht

**Status:** Vorschlag, noch keine Commits  
**Zeitraum:** offen

- kleiner Server auf dem NAS (Python) und Web-Ansicht
- Abgleich der Einträge zwischen Gerät und NAS

**Abschlusskriterien:** Gerät und Web zeigen denselben Stand; Ausfälle
verursachen keinen Datenverlust.

## Regeln

- Issues und Pull Requests referenzieren `M1`–`M7`.
- Ein Meilenstein wird erst nach erfüllten Abschlusskriterien geschlossen.
- Repository-Dokumentation und GitHub-Meilensteine werden synchron gehalten.
