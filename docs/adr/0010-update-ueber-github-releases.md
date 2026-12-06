# 0010: Update per APK über GitHub Releases

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Die App wird ohne Play Store und ohne Developer Account verteilt (APK direkt aufs Gerät). Damit Fehlerkorrekturen und
neue Funktionen nicht jedes Mal einen Kabel- oder Dateitransfer erfordern, soll sich die App über die öffentlichen
GitHub Releases ([ADR 0002](0002-lizenz-gpl-3.md)) aktualisieren lassen.

Rahmenbedingungen:

- Die App ist sonst **vollständig offline**. Netzzugriff ist nur für diese eine Funktion nötig.
- **Verlässlichkeit vor Funktionsumfang:** Die Person darf nie durch Update-Hinweise, Dialoge oder Fehlermeldungen
  gestört werden.
- Ohne Device-Owner-Rechte zeigt Android bei jeder Installation den System-Dialog. Eine stille Installation ist
  nicht möglich, und jemand muss „Installieren“ bestätigen.
- Ein Update gelingt nur, wenn die neue APK mit **demselben Schlüssel** signiert ist wie die installierte.
  Sonst bliebe nur Deinstallieren, und die lokalen Daten wären weg.

## Betrachtete Optionen

1. **Kein In-App-Update:** APK von Hand installieren. Am einfachsten, aber jedes Update braucht Dateitransfer.
2. **GitHub-API direkt abfragen** (`releases/latest`), APK-Asset des Releases laden und installieren.
   - Vorteile: keine zusätzliche Datei, keine zusätzliche Infrastruktur, Release und Update-Info sind identisch.
   - Nachteile: Abhängigkeit vom Aufbau der GitHub-API (stabil, öffentlich dokumentiert).
3. **Eigene `latest.json`** im Repo oder als Release-Asset: flexibel (z. B. Mindestversion, Hinweistext),
   aber eine weitere Datei, die gepflegt werden muss und veralten kann.
4. **Separates Release-Repository:** trennt Code und Binärdateien, verdoppelt aber die Pflege ohne Nutzen,
   da das Hauptrepository ohnehin öffentlich ist.
5. **Device-Owner-/Kiosk-Provisionierung für stille Updates:** unverhältnismäßig aufwendig und riskant.

## Entscheidung

Wir nutzen **Option 2**: die öffentliche GitHub-API des Haupt-Repositorys, ohne `latest.json` und ohne separates
Release-Repository.

**Ablauf**

- Die Prüfung läuft **nur manuell im Admin-Modus** („Nach Update suchen“), nie automatisch, nie im Hintergrund
  und nie im Alltagsbetrieb der Person.
- Die App fragt das neueste Release ab (`GET /repos/<Eigentümer>/<Repository>/releases/latest`, ohne Token).
  Der Tag hat die Form `vX.Y.Z`. Verglichen wird mit der installierten `versionName`. Ist das Release neuer
  und enthält es ein APK-Asset, wird es angeboten. Vorabversionen und Entwürfe werden von `releases/latest`
  ohnehin nicht geliefert.
- Nach Bestätigung im Admin-Modus lädt die App das APK in den App-eigenen Cache und übergibt es über die
  `PackageInstaller`-API an Android. Die Installation bestätigt der Mensch im System-Dialog.
- Vor dem Start der Installation weist die App darauf hin, den aktuellen Stand zu exportieren
  ([ADR 0006](0006-export-import-paket-zip.md)). Der App-Speicher bleibt bei einem Update erhalten,
  der Export ist eine zusätzliche Sicherung.
- **Fehler bleiben im Admin-Modus:** Kein Netz, API nicht erreichbar, Download abgebrochen oder Installation
  abgelehnt führen zu einer kurzen Meldung im Admin-Modus. Der laufende Betrieb und der installierte Stand
  bleiben unverändert.
- Es gibt **keine Downgrades** und kein Erzwingen eines Updates.

**Berechtigungen**

- `INTERNET` (nur für die Update-Prüfung und den Download) und `REQUEST_INSTALL_PACKAGES`.
- Die Berechtigung „Unbekannte Apps installieren“ wird einmal in den Android-Einstellungen für diese App erteilt.
- Es gibt keinen weiteren Netzzugriff, keine Telemetrie, keine Werbe- oder Analyse-Bibliotheken.

**Signierung und Releases**

- Es gibt **einen** Schlüssel (Keystore), der einmalig erzeugt wird und für die gesamte Lebensdauer der App
  gilt. Er wird **nie** ins Repository eingecheckt (auch nicht verschlüsselt).
- Der Schlüssel und sein Passwort werden an **mindestens zwei getrennten Orten** gesichert (z. B. Passwortmanager
  und Offline-Medium). Ein Verlust bedeutet: Neuinstallation der App und Datenübernahme per Export/Import.
- Release-APKs werden **zunächst lokal** auf dem Entwicklungsrechner gebaut und signiert und per `gh release create`
  mit Tag `vX.Y.Z` veröffentlicht. Eine CI-Pipeline mit Schlüssel als Secret ist nicht vorgesehen.
- `versionCode` steigt bei jedem Release streng monoton; `versionName` entspricht dem Tag.
- Es gibt **nur diesen einen Schlüssel, von Anfang bis Ende**, auch für Debug-Builds und Testinstallationen
  (kein separater Debug-Schlüssel). Dadurch lässt sich jede Installation auf dem Tablet jederzeit durch jede
  spätere Version ersetzen, ohne Deinstallation und ohne Datenverlust. Der Schlüssel muss deshalb schon ab der
  ersten Installation auf dem Entwicklungsrechner vorhanden und in den Gradle-Builds für alle Varianten
  hinterlegt sein. Für Entwicklung und Release gilt derselbe Keystore.
- Das Update gibt es nur für Android. Die Desktop-Variante (Entwicklungswerkzeug) wird nicht aktualisiert.

## Konsequenzen

- Positiv: kein eigener Server, keine zusätzliche Metadatendatei; Updates ohne Kabel; der Alltag der Person
  bleibt unberührt, weil alles im Admin-Modus liegt.
- Negativ / in Kauf genommen: Ein Mensch muss die Installation im System-Dialog bestätigen.
  Die App braucht die Internet-Berechtigung, obwohl sie sonst offline arbeitet.
  Der Release-Schlüssel ist ein Single Point of Failure und muss sorgfältig gesichert werden.
  Abhängigkeit von GitHub und seiner API.
- Folgearbeiten: Keystore erzeugen und zweifach sichern; Release-Skript (bauen, signieren, `gh release create`);
  HTTP-Client und `PackageInstaller`-Anbindung im Android-Teil (`expect`/`actual`); Verhalten bei API-Limit
  (60 Anfragen pro Stunde ohne Token) als einfache Meldung behandeln; ADR ersetzen, falls später stille Updates
  (Kiosk-Betrieb) gewünscht sind.
