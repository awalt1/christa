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

- [ ] Datenordner je Plattform (`expect`/`actual`), Aufbau nach ADR 0011/0022
- [ ] Atomares Schreiben einzelner Dateien, Ordner-Austausch `content.new/` → `content/` mit Wiederherstellung
- [ ] Erststart mit Standardinhalt, defekte Dateien beiseitelegen (`.broken`), ADR 0014
- [ ] Einstellungen (`settings.yaml`) und Verlauf (`history.yaml`, 50 Einträge, im Hintergrund schreiben)
- [ ] ZIP-Import mit Prüfung (Zip-Slip, Größe, Bilder verkleinern) und Zusammenfassung, ZIP-Export (ADR 0006)

## 3. Oberfläche

- [ ] Bildschirmaufbau: Kopfleiste, ein- und ausklappbares Panel, Kachelraster, Blättern rechts (ADR 0013)
- [ ] Kacheln: helle Fläche, farbiger Rand, Motiv, Beschriftung mit „…“ (ADR 0018, 0020)
- [ ] Auslösung beim Berühren mit Sperrzeit, Aufleuchten, Klick-Ton (ADR 0012)
- [ ] Verlauf und „Nochmal sagen“, Rückkehr zur Startseite nach dem Satz
- [ ] Zugang zu den Optionen: Zahnrad etwa 3 Sekunden halten

## 4. Plattformfunktionen

- [ ] Sprachausgabe: Android `TextToSpeech`, Desktop-Ersatz; Ausfall ohne Dialog, Symbol in der Kopfleiste (ADR 0014)
- [ ] Klingel (Gong mit Gerätelautstärke) und Notfall (lautes Signal, fester Satz, Lautstärke anheben und sicher
  zurücksetzen)
- [ ] Display bleibt an, Absturzprotokoll und Neustart (ADR 0014)
- [ ] Bilder laden in Zielgröße, Platzhalter bei Fehlern
- [ ] Emojis mit OpenMoji-Grafiken zeichnen (ADR 0008)

## 5. Optionen (Admin-Bereich)

- [ ] Einstellungen: Teilschritte, Sperrzeit, Kachelgröße, Klick-Ton, Vibration
- [ ] Personen: anlegen, bearbeiten, sortieren, löschen, Grammatik mit Vorschau (ADR 0016)
- [ ] Import und Export (Android: Datei-Dialog des Systems, Desktop: Dateiauswahl)
- [ ] Verlauf löschen, Absturzprotokoll ansehen, Hinweis auf `content.broken/`, Info mit Lizenzen
- [ ] Kachel-Editor (anlegen, bearbeiten, sortieren, löschen, Motiv wählen)
- [ ] Update über GitHub Releases (ADR 0010)

## 6. Standardinhalt

- [ ] Entwurf [`standardinhalt.md`](standardinhalt.md) als `content.yaml` anlegen und beim Build prüfen

## Offene Fragen an AW

(werden während der Umsetzung ergänzt)
