# Umsetzungsstand

Arbeitsliste für die Umsetzung der entschiedenen Punkte (ADRs). Die Reihenfolge folgt den Abhängigkeiten:
Erst das Datenmodell, dann Logik und Speicher, dann Oberfläche und Plattformfunktionen, zuletzt der Admin-Bereich.
Offene Fragen, die eine Entscheidung brauchen, stehen am Ende.

Legende: [x] erledigt, [~] teilweise, [ ] offen

## 1. Kern (gemeinsamer Code)

- [x] Datenmodell für Inhalt, Personen, Einstellungen und Verlauf (ADR 0004, 0016, 0017)
- [x] YAML einlesen und prüfen: Fehler und Warnungen nach ADR 0017, 0015, 0016, 0018 (kaml)
- [x] YAML schreiben (Export, Editor), Platzhaltertexte in Anführungszeichen
- [x] Ansichtslogik: Personen einsetzen, Filter `only`, leere Kacheln ausblenden, „…“ an weiterführenden Kacheln
- [x] Pfad und Satz: `speak: false`, `sentence`, Großschreibung am Satzanfang, Teilschritte, ganzer Satz am Ende
  (ADR 0012, 0015, 0019)
- [x] Erfundenes Testpaket und Tests für alle Regeln

## 2. Speicher und Austausch (JVM, gemeinsam für Android und Desktop)

- [x] Datenordner je Plattform (`expect`/`actual`), Aufbau nach ADR 0011/0022
- [x] Atomares Schreiben einzelner Dateien, Ordner-Austausch `content.new/` → `content/` mit Wiederherstellung
- [x] Erststart mit Standardinhalt, defekte Dateien beiseitelegen (`.broken`), ADR 0014
- [x] Einstellungen (`settings.yaml`) und Verlauf (`history.yaml`, 50 Einträge, im Hintergrund schreiben)
- [x] ZIP-Import mit Prüfung (Zip-Slip, Größe, Bilder verkleinern) und Zusammenfassung, ZIP-Export (ADR 0006)

## 3. Oberfläche

- [x] Bildschirmaufbau: Kopfleiste, ein- und ausklappbares Panel, Kachelraster, Blättern rechts (ADR 0013)
- [x] Kacheln: helle Fläche, farbiger Rand, Motiv, Beschriftung mit „…“ (ADR 0018, 0020)
- [x] Auslösung beim Berühren mit Sperrzeit, Aufleuchten, Klick-Ton (ADR 0012)
- [x] Verlauf und „Nochmal sagen“, Rückkehr zur Startseite nach dem Satz
- [x] Zugang zu den Optionen: Zahnrad etwa 3 Sekunden halten

## 4. Plattformfunktionen

- [x] Sprachausgabe: Android `TextToSpeech`, Desktop-Ersatz; Ausfall ohne Dialog, Symbol in der Kopfleiste (ADR 0014)
- [x] Klingel (Gong mit Gerätelautstärke) und Notfall (lautes Signal, fester Satz, Lautstärke anheben und sicher
  zurücksetzen)
- [x] Display bleibt an, Absturzprotokoll und Neustart (ADR 0014)
- [x] Bilder laden in Zielgröße, Platzhalter bei Fehlern
- [x] Emojis mit OpenMoji-Grafiken zeichnen (ADR 0008)

## 5. Optionen (Admin-Bereich)

- [x] Einstellungen: Teilschritte, Sperrzeit, Kachelgröße, Klick-Ton, Vibration
- [x] Personen: anlegen, bearbeiten, sortieren, löschen, Grammatik mit Vorschau (ADR 0016)
- [x] Import und Export (Android: Datei-Dialog des Systems, Desktop: Dateiauswahl)
- [x] Verlauf löschen, Absturzprotokoll ansehen, Hinweis auf `content.broken/`, Info mit Lizenzen
- [x] Kachel-Editor (anlegen, bearbeiten, sortieren, löschen, Motiv wählen)
- [~] Update über GitHub Releases (ADR 0010): Suche geprüft; Download und Installation erst mit einem echten Release testbar, Release-Skript fehlt noch

## 6. Standardinhalt

- [x] Entwurf [`standardinhalt.md`](standardinhalt.md) als `content.yaml` anlegen und beim Build prüfen

## Entschieden (2026-12-07, AW)

Die folgenden Auslegungen sind bestätigt und bleiben so:

- **Standardinhalt:** „Kaffee, bitte.“ und „Tee, bitte.“ als ganzer Satz; Markennamen ersetzt („ein Gedächtnisspiel“);
  „bitte“, Punkt und Ausrufezeichen nicht im Label, das Fragezeichen bleibt; „Ein Brötchen“ behält alle Ergänzungen
  von „Ein Brot“; die beiden Sätze mit „bitte“ im Bereich Toilette bleiben; Labels höchstens 25 Zeichen;
  Themenfarben wie gesetzt (endgültige Farbwerte weiterhin im Prototyp, ADR 0020).
- **ADR 0024** (Bilder laden ohne Bibliothek) ist akzeptiert.
- **Notfallsatz:** „Hilfe! Bitte komm sofort zu mir!“ (änderbar in den Einstellungen).
- **Verlauf:** Ein wiederholter Satz rückt nach vorn statt doppelt zu stehen; Ja und Nein kommen nicht in den Verlauf.
- **Blättern** nur über die Pfeile, kein Wischen (verträgt sich nicht mit der Auslösung beim Berühren).
- **Vollbild-Hinweis:** Beim ersten Start einmal durch die einrichtende Person mit „Ok“ bestätigen.

## Noch zu bestätigen

Kleinere Auslegungen aus der Umsetzung, die noch nicht ausdrücklich bestätigt sind:

1. **Paket als gezippter Ordner:** Der Import akzeptiert zusätzlich ein Paket, dessen `content.yaml` in genau einem
   Unterordner liegt (so entsteht es, wenn man am PC einen Ordner zippt). Kleine Erweiterung von ADR 0006.
2. **Sprachausgabe am PC:** Die Desktop-Fassung spricht über die Windows-Stimme (SAPI), nur zum Entwickeln.
3. **Kachel-Editor:** Neue Kacheln bekommen ihre id aus der Beschriftung. Beim Anlegen übernimmt der gesprochene Text
   die Beschriftung, bis man ihn ändert. Rot steht nicht in der Farbauswahl (bleibt dem Notfall vorbehalten).
4. **Emoji-Auswahl:** Hauttöne und Einzelbestandteile sind ausgeblendet, damit die Auswahl übersichtlich bleibt.

## Hinweise

- **Update erst mit Release testbar:** Die Suche funktioniert (im Emulator geprüft). Für Download und Installation
  braucht es ein erstes Release (`v0.1.0` mit signiertem APK). Kommt die Internet-Berechtigung erst durch ein Update
  hinzu, blockiert Android 10 das Netz bis zur Neuinstallation. Die erste Installation auf dem Tablet enthält sie
  bereits, daher betrifft das nur den Emulator.