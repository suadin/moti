# Tests

Die Unit-Tests liegen unter `app/src/test/`, die Gerätetests unter
`app/src/androidTest/`. Gradle erzeugt die HTML-Reports automatisch:

- Unit: `app/build/reports/tests/testDebugUnitTest/index.html`
- Gerät: `app/build/reports/androidTests/connected/index.html`

Ausführen:

```sh
./gradlew testDebugUnitTest          # Unit, kein Gerät nötig
./gradlew connectedDebugAndroidTest  # Gerät/Emulator nötig
```
