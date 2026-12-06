# 0014: Robustheit: Fehler, Absturz, Autostart und Bildschirm

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Die App ist das Sprachrohr eines Menschen. Sie muss sofort starten, darf keine Daten verlieren und die Person
nie mit Dialogen oder Fehlermeldungen blockieren (Leitprinzip in CLAUDE.md). Das Tablet liegt im Alltag auf dem Tisch
und soll jederzeit benutzbar sein, auch nach einem Neustart oder einem Absturz, ohne dass jemand eingreifen muss.

Dieses ADR ergänzt [ADR 0011](0011-persistenz-dateibasiert.md) (Format und sicheres Schreiben) um das Verhalten
im Fehlerfall und um Start, Absturz, Bildschirm und Signale. Die Bedienung steht in
[ADR 0012](0012-bedienung-und-sprachausgabe.md), das Layout in [ADR 0013](0013-bildschirmaufbau.md).

## Betrachtete Optionen

Für die Frage, wie die App nach einem Neustart des Tablets wieder erscheint:

1. **Von Hand starten:** Eine Bezugsperson tippt die App an. Einfach, aber die Person kann ihr Tablet nach einem
   Neustart nicht allein nutzen.
2. **Boot-Receiver (`BOOT_COMPLETED`) startet die App:** Seit Android 10 dürfen Apps im Hintergrund keine
   Oberfläche mehr öffnen. Es bräuchte die Sonderberechtigung „Über anderen Apps einblenden“.
3. **App als Start-App (Home-Launcher) registrieren:** Android öffnet die Start-App nach dem Booten von selbst,
   und die Home-Taste führt dorthin zurück. Es ist keine Sonderberechtigung nötig.

## Entscheidung

**Grundsatz: Nichts blockiert die Alltagsansicht.** Es gibt dort keine Dialoge, keine Fehlermeldungen, keine
Ladebildschirme und keine Bestätigungen. Fehler und Hinweise erscheinen nur im Admin-Modus (Optionen, ADR 0012).
Fehler werden abgefangen, wo sie entstehen, und führen zu einer Rückfalllösung statt zum Abbruch.

**1. Start**

- Reihenfolge: Wiederherstellung nach unterbrochenem Austausch (ADR 0011), Einstellungen laden, Inhalt laden,
  Oberfläche zeigen. Der Verlauf lädt erst danach im Hintergrund. Bilder werden bei Bedarf geladen,
  bis dahin gilt ein Platzhalter.
- Die App startet immer auf der Startseite, auch nach einem Absturz.

**2. Beschädigte oder unlesbare Daten**

- **Einstellungen und Verlauf:** Ist die Datei unlesbar, verwendet die App Standardwerte bzw. einen leeren Verlauf.
  Die defekte Datei wird in `<name>.defekt` umbenannt (nur eine Generation) und nicht gelöscht.
- **Inhalt, teilweise lesbar:** Die Regeln aus ADR 0009 gelten auch beim Laden: Warnungen statt Abbruch,
  fehlerhafte Kacheln bekommen Platzhalter oder werden markiert.
- **Inhalt, gar nicht lesbar** (YAML-Syntaxfehler, `schema` unbekannt neuer, Ordner unvollständig):
  Die App startet **mit dem mitgelieferten Standardinhalt, nur im Arbeitsspeicher**. Der gespeicherte Ordner `inhalt/` bleibt
  **unverändert**, damit er sich reparieren lässt. Das Bearbeiten im Editor ist in diesem Zustand gesperrt, damit
  nichts stillschweigend überschrieben wird. Im Admin-Modus erscheint ein Hinweis mit drei Möglichkeiten:
  den defekten Stand als Paket exportieren (zur Reparatur am PC), ein Paket importieren, oder den Standardinhalt
  dauerhaft übernehmen. Der Standardinhalt wird im Build auf Gültigkeit geprüft.
- **Bilder:** Fehlt ein Bild oder ist es nicht dekodierbar, gilt ein Platzhalter, und die Kachel funktioniert
  weiter (Text, Sprache). Dekodiert wird in Zielgröße, Fehler und Speichermangel werden abgefangen.

**3. Absturz**

- Ein globaler Fehlerhandler schreibt einen kurzen Eintrag in `absturz.log` (Zeit, Fehlerart, Stacktrace;
  **keine** Inhalte, keine gesprochenen Sätze, begrenzt auf etwa 100 KB, älteste Einträge fallen weg) und
  startet die App neu. Die Person sieht höchstens ein kurzes Flackern. Das Protokoll ist im Admin-Modus einsehbar.
- **Schutz vor Absturzschleifen:** Ein Zähler (zurückgesetzt, wenn die App 2 Minuten stabil lief) steuert drei Stufen:
  normal, nach 3 Abstürzen in kurzer Zeit ohne Einstellungen und Verlauf (Dateien bleiben unverändert),
  bei weiteren Abstürzen zusätzlich mit dem Standardinhalt nur im Arbeitsspeicher. Im Admin-Modus wird angezeigt, dass
  ein Sicherheitsmodus aktiv war.

**4. Autostart**

- Wir wählen **Option 3: Die App wird als Start-App (Home-Launcher) eingetragen.** Bezugspersonen wählen sie einmal in den
  Android-Einstellungen unter „Standard-Apps → Start-App“. Danach erscheint sie nach jedem Neustart von selbst.
- Der Admin-Modus bietet eine Schaltfläche „Android-Einstellungen“, damit Bezugspersonen jederzeit zum System und
  zur ursprünglichen Start-App zurückkönnen. Die Person selbst sieht davon nichts.
- Option 1 bleibt der Rückfall, falls sich Option 3 auf dem Gerät als unzuverlässig erweist (im Prototyp prüfen).
  Option 2 verwenden wir nicht, weil sie eine zusätzliche Sonderberechtigung braucht.
- Kiosk-Betrieb mit „Bildschirm fixieren“ ist zurückgestellt und gehört zu den Android-Bedienungshilfen
  (Offener Punkt A).

**5. Bildschirm**

- Solange die App im Vordergrund ist, bleibt das Display an (`FLAG_KEEP_SCREEN_ON`). Das Tablet liegt auf dem Tisch
  und muss jederzeit sofort benutzbar sein. Die Helligkeit bleibt Sache von Android.
- Die Ausrichtung ist fest (ADR 0005), keine automatische Drehung.
- Empfohlene Einrichtung am Gerät (einmalig, wird dokumentiert): Bildschirmsperre auf „Keine“ und das Tablet am
  Netzteil, damit die Person nie vor einem Sperrbildschirm oder einem leeren Akku steht.

**6. Lautstärke bei Klingel und Notfall (aus ADR 0012)**

- Vor dem Anheben schreibt die App die ursprüngliche Lautstärke atomar in eine Datei. Die Wiedergabe läuft in
  `try/finally`, danach wird zurückgesetzt und die Datei gelöscht.
- Beim Start prüft die App, ob noch eine solche Datei existiert (Absturz oder Neustart während des Signals) und stellt die
  Lautstärke dann wieder her.

**7. Sprachausgabe**

- Die Initialisierung läuft asynchron. Die Kacheln sind sofort bedienbar. Sprachausgabe, die noch nicht bereit ist,
  wird kurz zurückgehalten (nur der zuletzt angeforderte Satz).
- Ist die Sprachausgabe nicht verfügbar oder fällt sie aus, bleibt der Satz in der Kopfleiste sichtbar, damit ihn das
  Gegenüber lesen kann. Ein kleines, nicht blockierendes Symbol in der Kopfleiste zeigt den Zustand. Die App versucht
  im Hintergrund erneut zu verbinden. Es gibt keinen Dialog. Fehlt das deutsche Sprachpaket, sieht man das im Admin-Modus.
- Klingel und Notfallsignal sind eigene Töne und funktionieren auch ohne Sprachausgabe.

**8. Speicher und Schreibfehler**

- Ist der Speicher voll oder schlägt ein Schreibvorgang fehl, bleibt der bisherige Stand durch das atomare Schreiben
  (ADR 0011) unverändert. Die Alltagsansicht merkt davon nichts. Der Editor zeigt die Meldung im Admin-Modus.
- Der Import prüft vor dem Entpacken, ob genug freier Speicher da ist (mindestens das Doppelte der entpackten Größe).

## Konsequenzen

- Positiv: Die Person sieht im Alltag nie Fehlerdialoge. Defekte Daten gehen nicht verloren und lassen sich reparieren.
  Nach Neustart und Absturz ist die App von selbst wieder da. Die Signale hinterlassen keine veränderte Lautstärke.
- Negativ / in Kauf genommen: Als Start-App eingetragen, ersetzt die App die Standardoberfläche. Bezugspersonen müssen
  das einmal einrichten und kennen den Weg zurück. Dauerhaft eingeschaltetes Display verbraucht Strom (daher Netzteil).
  Der Sicherheitsmodus zeigt unter Umständen kurzzeitig anderen Inhalt (Standardinhalt) als gewohnt.
  Mehr Zustände (Stufen, Fallbacks) bedeuten mehr Testaufwand.
- Folgearbeiten:
  - Home-Launcher-Verhalten und Autostart auf dem Tablet im Prototyp prüfen (Rückfall Option 1).
  - Testpakete mit absichtlich defekten, erfundenen Dateien (kaputte YAML, fehlende Bilder, zu neues Schema, abgebrochener
    Austausch) und Abbruchtests für das Schreiben.
  - Abdunkeln des Displays nach längerer Inaktivität als Option prüfen.
  - Fehlerhandler und Neustart auf Android 10 testen (Neustart aus dem eigenen Prozess).
