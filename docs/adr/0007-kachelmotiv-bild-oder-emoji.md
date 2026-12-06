# 0007: Kachelmotiv: Bild oder Emoji

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Jede Kachel braucht ein Motiv, das die Aussage schnell erkennbar macht. Für persönliche Dinge (bestimmte Personen,
Gegenstände, Orte) sind eigene Bilder nötig. Für einfache, allgemeine Aussagen (trinken, essen, Ja, Nein, müde)
ist es aufwendig, jedes Mal ein Bild zu beschaffen, obwohl es dafür passende Emojis gibt.

Zu beachten: Emojis werden vom System gezeichnet. Das Zielgerät hat Android 10, dessen Emoji-Schrift neuere
Emojis nicht kennt (sie erscheinen dann als leeres Kästchen). Auf dem Desktop sehen Emojis anders aus als auf dem Tablet.

## Betrachtete Optionen

1. **Nur Bilder:** einheitlich, aber für einfache Sachen unnötig aufwendig.
2. **Bild oder Emoji, pro Kachel wählbar:** flexibel, Emojis sofort verfügbar, ohne Datei.
   - Nachteil: Darstellung hängt von der Emoji-Schrift des Geräts ab.
3. **Zusätzlich eine mitgelieferte Symbolbibliothek:** viel Aufwand und eigene Lizenzprüfung, vorerst nicht nötig.

## Entscheidung

Wir nutzen **Bild oder Emoji (Option 2)**. Jede Kachel hat genau ein Motiv:

```yaml
- id: beispiel-1
  text: etwas trinken
  emoji: "🥤"            # entweder Emoji …
- id: beispiel-2
  text: Spaziergang
  bild: bilder/spazieren.jpg   # … oder Bild
```

- Ein Emoji wird als Unicode-Text in der YAML gespeichert (auch Folgen mit Hautton oder Verbindungszeichen,
  aber genau ein Emoji). Es braucht keine Datei im Paket.
- Der Admin-Editor bietet beim Anlegen beide Wege an: Bild hochladen oder Emoji wählen.
  Die Emoji-Auswahl zeigt nur Emojis, die das Gerät darstellen kann.
- Gelten gleichzeitig `bild` und `emoji`, hat das Bild Vorrang und der Import meldet eine Warnung.
  Fehlt beides oder ist das Motiv nicht darstellbar, erscheint ein neutrales Platzhaltermotiv (ebenfalls Warnung, kein Fehler).
- Die Pflicht aus ADR 0006 lautet damit: im Editor ein Motiv (Bild oder Emoji) pro Kachel, beim Import nur Warnung.

## Konsequenzen

- Positiv: einfache Kacheln sind in Sekunden angelegt, Pakete werden kleiner.
- Negativ / in Kauf genommen: Emojis sehen auf Tablet und PC unterschiedlich aus.
  Auf dem Zielgerät dürfen nur dort darstellbare Emojis angeboten werden.
- Folgearbeiten: Darstellung der Emojis im Prototyp auf dem Tablet prüfen. Falls sie nicht überzeugt oder
  Lücken hat, eine Emoji-Schrift mitliefern (z. B. Noto Color Emoji unter OFL, Lizenz vorher prüfen),
  dann ist die Darstellung überall gleich und offline gesichert.
