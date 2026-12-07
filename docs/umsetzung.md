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

## Offene Fragen an AW

### Standardinhalt (beim Anlegen der YAML ausgelegt)

1. **„bitte.“ unter „Kaffee …“ und „Tee …“:** Zusammengesetzt ergäbe das „Kaffee bitte.“ ohne Komma. Umgesetzt als
   `sentence: "Kaffee, bitte."` bzw. „Tee, bitte.“ mit dem label „bitte“.
2. **Markenname:** „Memory spielen“ wurde zu „ein Gedächtnisspiel spielen, bitte.“ (Abschnitt 8 schließt Marken aus).
3. **Satzzeichen in Labels:** „bitte“ ist aus allen Labels entfernt („Bitte gib mir …“ zeigt „Gib mir …“), Punkt und
   Ausrufezeichen ebenfalls. Das **Fragezeichen bleibt** im Label („Wirklich?“). „Ja, bitte“ bleibt als feste Wendung.
4. **Kopien:** „Ein Brötchen“ übernimmt alle Ergänzungen von „Ein Brot“, dadurch gibt es „Ein Brötchen ohne Rinde,
   bitte.“. Kürzen?
5. **Toilette:** „Bitte lass mich kurz allein.“ und „Bitte mach die Tür zu.“ enthalten „bitte“, obwohl die Sprachregel
   den Bereich Toilette ohne „bitte“ vorsieht. So aus dem Entwurf übernommen.
6. **Labels gekürzt** auf höchstens 25 Zeichen, z. B. „Noch nicht fertig“, „Anderes Thema“, „Vielleicht Fieber“.
7. **Themenfarben** als Platzhalter gesetzt: Grau-Blau `#607D8B`, Blau `#1E88E5`, Orange `#FB8C00`, Grün `#43A047`,
   Gelb `#F9A825`, Violett `#8E24AA`, Rosa `#D81B60`, Türkis `#00897B` (ADR 0020: endgültig im Prototyp).

### Umsetzung

8. **ADR 0024 (Bilder laden ohne Bibliothek)** ist `Vorgeschlagen` und braucht deine Zustimmung.
9. **Paket als gezippter Ordner:** Der Import akzeptiert zusätzlich ein Paket, dessen `content.yaml` in genau einem
   Unterordner liegt (so entsteht es, wenn man am PC einen Ordner zippt). Das ist eine kleine Erweiterung von ADR 0006.
10. **Verlauf ohne Doppelte:** Wird ein Satz erneut gesprochen, rückt er im Verlauf nach vorn, statt doppelt zu stehen.
11. **Notfallsatz:** Vorgabe ist „Hilfe! Bitte komm sofort zu mir!“, änderbar unter Einstellungen. Passt die Formulierung?
12. **Ja und Nein** werden gesprochen, aber nicht im Verlauf gespeichert (sie wären dort ohne Frage wertlos).
13. **Kein Wischen zum Blättern:** Wischen verträgt sich nicht mit der Auslösung beim Berühren (der erste Kontakt
    löst schon die Kachel aus). Geblättert wird nur über die großen Pfeile.
14. **Sprachausgabe am PC:** Die Desktop-Fassung spricht über die Windows-Stimme (SAPI), nur zum Entwickeln.
15. **Kachel-Editor:** Neue Kacheln bekommen ihre id aus der Beschriftung. Beim Anlegen übernimmt der gesprochene Text
    die Beschriftung, bis man ihn ändert. Rot steht nicht in der Farbauswahl (bleibt dem Notfall vorbehalten).
16. **Emoji-Auswahl:** Hauttöne und Einzelbestandteile sind ausgeblendet, damit die Auswahl übersichtlich bleibt.
17. **Hinweis „Vollbildmodus“:** Android zeigt beim ersten Start einmal den System-Hinweis zum Vollbild. Er muss einmal mit
    „Ok“ bestätigt werden (auf dem Tablet am besten durch dich bei der Einrichtung).
18. **Update erst mit Release testbar:** Die Suche funktioniert (im Emulator geprüft). Für Download und Installation
    braucht es ein erstes Release (`v0.1.0` mit signiertem APK). Die Installation darf erst danach auf das Tablet.
    Hinweis: Kommt die Internet-Berechtigung erst durch ein Update hinzu, blockiert Android 10 das Netz bis zur
    Neuinstallation. Die erste Installation auf dem Tablet enthält sie bereits, daher betrifft das nur den Emulator.
