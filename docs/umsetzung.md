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
- [x] Standard neu laden mit eigenen Änderungen (ADR 0032): Ausgangsstand `base.yaml`, geparkte Einträge
  `pending.yaml`, Sicherung `previous/` je Sprache, Prüfung vor dem Speichern; Abgleich in `ContentMerge`, Prüfung in
  `MergeCheck`, Zufallstests in `ContentMergeTest`

## 3. Oberfläche

- [x] Bildschirmaufbau: Kopfleiste, Panel links (immer sichtbar, ADR 0027), Kachelraster (ADR 0013)
- [x] Blätterleisten oben und unten mit angeschnittener Nachbarreihe, seitenweise (ADR 0026)
- [x] Kacheln: helle Fläche, farbiger Rand, Motiv, Beschriftung mit „…“ (ADR 0018, 0020)
- [x] Auslösung beim Berühren mit Sperrzeit, Aufleuchten, Klick-Ton (ADR 0012)
- [x] Verlauf und „Nochmal sagen“, Rückkehr zur Startseite nach dem Satz
- [x] Zugang zu den Optionen: Zahnrad etwa 3 Sekunden halten
- [x] Andere Bildschirmgrößen: ganze Oberfläche proportional skaliert, auf dem Zieltablet unverändert (ADR 0033)
- [x] Andere Bildschirmgrößen: ganze Oberfläche proportional skaliert, auf dem Zieltablet unverändert (ADR 0033)

## 4. Plattformfunktionen

- [x] Sprachausgabe: Android `TextToSpeech`, Desktop-Ersatz; Ausfall ohne Dialog, Symbol in der Kopfleiste (ADR 0014)
- [x] Klingel (Gong mit Gerätelautstärke) und Notfall (lautes Signal, fester Satz, Lautstärke anheben und sicher
  zurücksetzen)
- [x] Display bleibt an, Absturzprotokoll und Neustart (ADR 0014)
- [x] Bilder laden in Zielgröße, Platzhalter bei Fehlern
- [x] Emojis mit OpenMoji-Grafiken zeichnen (ADR 0008)

## 5. Optionen (Admin-Bereich)

- [x] Einstellungen: Teilschritte, Sperrzeit, Kachelgröße, Klick-Ton, Vibration
- [x] Stimme: Auswahl direkt in der App über alle installierten Engines, nach Engine
  gruppiert als „Stimme 1, 2 …“; nur installierte Stimmen, die ohne Netz sprechen. Ein Tipp wählt und spricht den
  Probesatz. Gespeichert je Sprache als `voice_de`/`voice_en` = `engine:stimme`; fehlt sie, gilt der Standard.
  Die Liste wird beim Öffnen und nach der Rückkehr in die App neu gesucht. „Weitere Einstellungen …“ öffnet die
  Android-Einstellungen. (Ein früherer Hinweis auf eine bestimmte fremde Sprach-App ist entfernt.)
- [x] Personen: anlegen, bearbeiten, sortieren, löschen, Grammatik mit Vorschau (ADR 0016)
- [x] Import und Export (Android: Datei-Dialog des Systems, Desktop: Dateiauswahl)
- [x] Verlauf löschen, Absturzprotokoll ansehen, Hinweis auf `content.broken/`, Info mit Lizenzen
- [x] Kachel-Editor (anlegen, bearbeiten, sortieren, löschen, Motiv wählen)
- [~] Update über GitHub Releases (ADR 0010): Suche geprüft; Download und Installation erst mit einem echten Release testbar; Release-Skript `tools/release.ps1`
- [x] Zwei Android-Varianten (ADR 0034, vorgeschlagen): `github` mit Update, `store` für Play Store und F-Droid ohne Update-Funktion und ohne Internet-Berechtigung; das Release-Skript baut zusätzlich das Store-AAB. Store-Texte in `fastlane/metadata/android/`, Schritte in [`veroeffentlichung.md`](veroeffentlichung.md)

## 6. Standardinhalt

- [x] Entwurf [`standardinhalt.md`](standardinhalt.md) als `content.yaml` anlegen und beim Build prüfen

## 7. Zweisprachigkeit (ADR 0025)

- [x] Feste Texte als `Strings` je Sprache (Deutsch, Englisch), Bedienung, Admin-Bereich und Meldungen
- [x] Sprachwahl mit Flaggen beim ersten Start, Umstellen in den Optionen; Stimme folgt der Sprache
- [x] Englischer Standardinhalt (Übersetzung mit demselben Baum, `default-content/en/`)
- [x] Englische Emoji-Suchbegriffe (CLDR, sechste Spalte im Index)
- [ ] Englische Stimme auf dem Zielgerät prüfen (nur wenn Englisch genutzt wird)

## 8. Freitext (ADR 0028)

- [x] Häufigkeitslisten Deutsch und Englisch (`tools/wordlist/`, je 40.000 Wörter), Namensnennung in App und README
- [x] Kachel „anderes …“ am Ende jeder Ebene (in der Farbe des Themas), abschaltbar in den Einstellungen
- [x] Tastatur: QWERTZ bzw. QWERTY, Umlaut-Taste (Deutsch) bzw. Apostroph (Englisch), „?“, Löschen, Wort löschen,
  Leertaste, Sprechen; eigene Sperrzeit (Standard 250 ms); Text mit Schreibmarke in der Kopfleiste
- [x] Pfadsatz als Anfang, Entwurf bleibt beim Verlassen erhalten
- [x] Wortvorschläge: Autovervollständigung (auch „mo“ → „möchte“), nächstes Wort aus Wortpaaren des Inhalts und des
  Gelernten, Personen und Inhaltswörter mit Vorrang, Schreibung fertiger Wörter aus dem Wörterbuch
- [x] Gelerntes in `learned.yaml` (Freitexte mit Pfad, Wörter, Wortpaare), Export als ZIP und Zurücksetzen im
  Bereich Verlauf der Optionen
- [ ] Im Prototyp prüfen: Treffsicherheit der Tasten, Sperrzeit der Tastatur, Sperre der Vorschläge (400 ms)
- [ ] Werkzeug oder Anleitung zum Auswerten von `learned.yaml`

Auslegungen bei der Umsetzung (zur Bestätigung):

- **Nach dem Sprechen** bleibt der Satz stehen, ohne Schreibmarke. Die nächste Buchstabentaste oder ein Vorschlag
  beginnt einen neuen Text, Löschen bearbeitet den alten weiter. „Sprechen“ spricht ihn noch einmal.
- **Großschreibung:** Der Satzanfang wird sofort groß, alle anderen Wörter beim Abschließen (Leertaste, „?“, Sprechen)
  nach dem Wörterbuch; bei zwei Schreibweisen („Essen“/„essen“) entscheidet das Wort davor.
- **Ein bewusst getippter Umlaut** („ü“) schlägt nur Wörter mit Umlaut vor, ein einfacher Buchstabe findet beide.
- **Vorschläge nach einer Änderung** sind 400 ms gesperrt und werden in dieser Zeit sichtbar kräftiger.
- **Startseite:** Mit elf Themen und vier Spalten steht „anderes …“ dort auf der zweiten Seite hinter den letzten drei Themen.
- **Gelerntes** speichert zu jedem Freitext die Kennungen und Beschriftungen des Pfads (Personen eingesetzt).

## Entschieden (2026-12-07, AW)

Die folgenden Auslegungen sind bestätigt und bleiben so:

- **Standardinhalt:** „Kaffee, bitte.“ und „Tee, bitte.“ als ganzer Satz; Markennamen ersetzt („ein Gedächtnisspiel“);
  „bitte“, Punkt und Ausrufezeichen nicht im Label, das Fragezeichen bleibt; „Ein Brötchen“ behält alle Ergänzungen
  von „Ein Brot“; die beiden Sätze mit „bitte“ im Bereich Toilette bleiben; Labels höchstens 25 Zeichen;
  Themenfarben wie gesetzt (endgültige Farbwerte weiterhin im Prototyp, ADR 0020).
- **ADR 0024** (Bilder laden ohne Bibliothek) ist akzeptiert.
- **Notfallsatz:** „Hilfe! Bitte komm sofort zu mir!“ (änderbar in den Einstellungen).
- **Verlauf:** Ein wiederholter Satz rückt nach vorn statt doppelt zu stehen; Ja und Nein kommen nicht in den Verlauf.
- **Blättern** nur über die Blätterleisten, kein Wischen (verträgt sich nicht mit der Auslösung beim Berühren).
- **Vollbild-Hinweis:** Beim ersten Start einmal durch die einrichtende Person mit „Ok“ bestätigen.
- **Gezippter Ordner:** Der Import akzeptiert auch ein Paket, dessen `content.yaml` in genau einem Unterordner liegt
  (kleine Erweiterung von ADR 0006).
- **Sprachausgabe am PC** über die Windows-Stimme (SAPI), nur zum Entwickeln.
- **Kachel-Editor:** id aus der Beschriftung; der gesprochene Text folgt beim Anlegen der Beschriftung, bis man ihn
  ändert; Rot steht nicht in der Farbauswahl (bleibt dem Notfall vorbehalten).
- **Emoji-Auswahl** ohne Hauttöne und Einzelbestandteile.

## Hinweise

- **Update erst mit Release testbar:** Die Suche funktioniert (im Emulator geprüft). Für Download und Installation
  braucht es ein erstes Release (`v0.1.0` mit signiertem APK). Kommt die Internet-Berechtigung erst durch ein Update
  hinzu, blockiert Android 10 das Netz bis zur Neuinstallation. Die erste Installation auf dem Tablet enthält sie
  bereits, daher betrifft das nur den Emulator.