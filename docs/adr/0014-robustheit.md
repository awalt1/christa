# 0014: Robustheit: Fehler, Absturz und Display

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Hinweis:** Die Datei- und Ordnernamen sind englisch ([ADR 0022](0022-englische-datei-und-ordnernamen.md)),
  z. B. `content.broken/` und `<name>.broken` statt `inhalt.defekt/` und `<name>.defekt`.

## Kontext

Die App ist das Sprachrohr eines Menschen. Sie muss sofort starten, darf keine Daten verlieren und die Person
nie mit Dialogen oder Fehlermeldungen blockieren (Leitprinzip in CLAUDE.md). Das Tablet liegt im Alltag auf dem Tisch
und soll jederzeit benutzbar sein.

Dieses ADR ergänzt [ADR 0011](0011-persistenz-dateibasiert.md) (Format, sicheres Schreiben, Erststart). Es soll
bewusst einfach bleiben: wenige Regeln, die für alle Dateien gleich gelten.

## Entscheidung

**1. Nur geprüfte Daten werden gespeichert**

- Jede YAML-Datei wird **beim Einlesen geprüft**, bevor sie übernommen wird: beim Import eines Pakets
  (ADR 0006, 0009), beim Speichern im Editor und beim Laden von Einstellungen und Verlauf.
- Gespeichert wird nur, was die Prüfung besteht, und dann atomar (ADR 0011). Dadurch sind die Dateien auf dem Gerät
  im Normalfall immer gültig. Kleine Mängel in den Inhalten sind Warnungen und kein Grund für eine Ablehnung (ADR 0009).
- Der mitgelieferte Standardinhalt wird im Build mit derselben Prüfung validiert.

**2. Ist eine gespeicherte Datei trotzdem unlesbar**

Das kann nur durch einen Fehler oder einen defekten Datenträger passieren. Dafür gilt eine einzige Regel:
**Die defekte Datei oder der defekte Ordner wird beiseitegelegt und mit Standardwerten neu begonnen.**

- `einstellungen.yaml` und `verlauf.yaml`: umbenennen in `<name>.defekt` (nur eine Generation), Standardwerte
  bzw. leerer Verlauf.
- `inhalt/`: umbenennen in `inhalt.defekt/`, danach wie beim Erststart den mitgelieferten Standardinhalt einspielen
  (ADR 0011). Der defekte Stand bleibt zur Reparatur erhalten, im Admin-Modus steht dazu ein Hinweis.
- Die Alltagsansicht zeigt davon nichts, es gibt keinen Dialog. Die App startet immer auf der Startseite.

**3. Bilder**

- Fehlt ein Bild oder lässt es sich nicht dekodieren, gilt ein Platzhalter, und die Kachel funktioniert weiter
  (Text, Sprache). Bilder werden in Zielgröße dekodiert, Fehler und Speichermangel werden abgefangen.

**4. Absturz**

- Ein globaler Fehlerhandler schreibt einen kurzen Eintrag in `absturz.log` (Zeit, Fehlerart, Stacktrace;
  **keine** Inhalte, keine gesprochenen Sätze, auf etwa 100 KB begrenzt) und startet die App neu.
  Das Protokoll ist im Admin-Modus einsehbar.
- Ein besonderer Schutz vor Absturzschleifen ist vorerst nicht vorgesehen. Er kommt erst dazu, wenn sich so etwas im Test zeigt.

**5. Display**

- Solange die App im Vordergrund ist, bleibt das Display an (`FLAG_KEEP_SCREEN_ON`). Das Tablet liegt auf dem Tisch
  und muss jederzeit sofort benutzbar sein. Die Helligkeit bleibt Sache von Android.
- Die Ausrichtung ist fest (ADR 0005).
- Empfohlene Einrichtung am Gerät (einmalig, wird dokumentiert): Bildschirmsperre auf „Keine“ und das Tablet am
  Netzteil, damit die Person nie vor einem Sperrbildschirm oder einem leeren Akku steht.

**6. Sprachausgabe**

- Die Initialisierung läuft asynchron, die Kacheln sind sofort bedienbar.
- Ist die Sprachausgabe nicht verfügbar oder fällt sie aus, bleibt der Satz in der Kopfleiste sichtbar, damit ihn das
  Gegenüber lesen kann. Ein kleines, nicht blockierendes Symbol zeigt den Zustand. Es gibt keinen Dialog.
- Klingel und Notfallsignal sind eigene Töne und funktionieren auch ohne Sprachausgabe.

**7. Lautstärke beim Notfallsignal (ADR 0012)**

- Vor dem Anheben schreibt die App die ursprüngliche Lautstärke atomar in eine kleine Datei. Nach dem Signal setzt sie
  die Lautstärke zurück und löscht die Datei (`try/finally`). Beim Start stellt sie die Lautstärke wieder her, falls die
  Datei noch da ist (Absturz während des Signals). Die Klingel ändert die Lautstärke nicht.

**8. Speicher voll oder Schreibfehler**

- Der bisherige Stand bleibt durch das atomare Schreiben unverändert (ADR 0011). Die Alltagsansicht merkt davon nichts.
  Der Editor zeigt eine Meldung im Admin-Modus. Der Import prüft vorher, ob genug Platz da ist.

**Zurückgestellt**

- **Autostart nach Neustart des Tablets** (z. B. als Start-App/Home-Launcher): für den ersten Schritt nicht nötig.
  Nach einem Neustart startet jemand die App von Hand. Wird später geprüft, falls es im Alltag stört.
- **Kiosk-Betrieb und „Bildschirm fixieren“:** gehören zu den Android-Bedienungshilfen (Offener Punkt A).

## Konsequenzen

- Positiv: Wenige, durchgehende Regeln. Die Person sieht im Alltag nie Fehlerdialoge. Defekte Daten gehen nicht
  verloren und lassen sich reparieren. Der Wiederherstellungsweg ist derselbe wie beim Erststart und damit schon getestet.
- Negativ / in Kauf genommen: Nach einem Neustart des Tablets muss jemand die App starten. Nach einem seltenen
  Datenträgerfehler sieht die Person kurz den Standardinhalt statt ihres eigenen, bis ein Paket importiert wird.
  Dauerhaft eingeschaltetes Display verbraucht Strom (daher Netzteil).
- Folgearbeiten:
  - Testpakete mit absichtlich defekten, erfundenen Dateien (kaputte YAML, fehlende Bilder, zu neues Schema,
    abgebrochener Austausch) und Abbruchtests für das Schreiben.
  - Fehlerhandler und Neustart auf Android 10 testen (Neustart aus dem eigenen Prozess).
  - Abdunkeln des Displays nach längerer Inaktivität als Option prüfen.
