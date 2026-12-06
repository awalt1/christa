# 0008: OpenMoji als mitgelieferte Emoji-Grafiken

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

ADR 0007 erlaubt Emojis als Kachelmotiv. Die Emoji-Schrift des Geräts ist dafür ungeeignet:
Android 10 kennt neuere Emojis nicht, und auf dem Desktop sehen Emojis anders aus als auf dem Tablet.
Wir wollen eine einheitliche Darstellung, vollständig offline, mit klaren Umrissen und gutem Kontrast.
Alle Inhalte müssen GPL-3.0-kompatibel sein (ADR 0002).

## Betrachtete Optionen

1. **Emoji-Schrift des Geräts:** kein Aufwand, aber uneinheitlich und auf Android 10 lückenhaft.
2. **Noto Color Emoji (OFL):** vollständig und aktuell, als Schrift einfach einzubinden.
   - Nachteil: Stil gefällt weniger, kein besonderer Fokus auf Kontrast.
3. **OpenMoji (Grafiken unter CC BY-SA 4.0):** klare Umrisse, kräftige Linien, rund 4.000 Motive.
   - Nachteil: Bildsammlung statt Schrift, Lizenzpflichten (Namensnennung, ShareAlike für die Grafiken).
4. **Twemoji, Fluent Emoji:** möglich, aber weniger passend (Twemoji wird nur noch von der Community gepflegt,
   Fluent hat Lücken).

## Entscheidung

Wir liefern **OpenMoji (Farbvariante)** mit der App aus und zeichnen Emojis immer damit, auf allen Plattformen.

- Die Zuordnung erfolgt über den Unicode-Code des Emojis (Hexcode) zur jeweiligen Grafikdatei.
- Die Grafiken liegen in der App, nicht im Austauschpaket. Das Paket enthält nur den Emoji-Text (ADR 0006, 0007).
- Die Emoji-Auswahl im Editor bietet alle Emojis an, die OpenMoji enthält. Ein Emoji ohne passende Grafik
  (z. B. in einem importierten Paket, das neuer ist als die mitgelieferte OpenMoji-Version) wird wie ein fehlendes
  Motiv behandelt: Platzhalter und Warnung beim Import, kein Fehler.
- Die zusätzlichen OpenMoji-Motive, die nicht im Unicode-Standard stehen, sind zunächst nicht Teil der Auswahl.
  Sie bräuchten eine eigene Kennung in der YAML und können später ergänzt werden.

**Lizenz**

- Die Grafiken stehen unter CC BY-SA 4.0. Bearbeitungen von BY-SA-4.0-Werken dürfen unter GPLv3 gestellt werden,
  die App bleibt daher GPL-3.0. Die Grafiken selbst behalten ihre Lizenz CC BY-SA 4.0.
- Pflichten: Namensnennung (OpenMoji, Link, Lizenz) im Info-Dialog der App und in der README,
  Kennzeichnung eigener Änderungen an den Grafiken, ShareAlike für weitergegebene Grafiken.
- Die Lizenz wurde anhand des OpenMoji-Repositorys geprüft (Stand 2026-12-06). Das ist keine Rechtsberatung.

## Konsequenzen

- Positiv: einheitliche, offline verfügbare Darstellung auf Tablet und PC, unabhängig von der Android-Version.
- Negativ / in Kauf genommen: die App wird größer, Lizenzpflichten kommen hinzu.
  Neue Unicode-Emojis erscheinen erst, wenn wir eine neuere OpenMoji-Version einbinden.
- Folgearbeiten:
  - PNG oder SVG wählen und die Dateigröße der APK prüfen. Gegebenenfalls reicht eine kleinere Auflösung
    oder nur die benötigten Motive.
  - Die Darstellung im Prototyp auf dem Tablet prüfen, auch in Kachelgröße mit drei Emojis nebeneinander.
  - Namensnennung in Info-Dialog und README aufnehmen.
  - Deutsche Suchbegriffe (Unicode CLDR) für die Textsuche beschaffen und deren Lizenz prüfen.
