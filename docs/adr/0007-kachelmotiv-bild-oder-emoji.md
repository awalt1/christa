# 0007: Kachelmotiv: Bild oder Emoji

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Jede Kachel braucht ein Motiv, das die Aussage schnell erkennbar macht. Für persönliche Dinge (bestimmte Personen,
Gegenstände, Orte) sind eigene Bilder nötig. Für einfache, allgemeine Aussagen (trinken, essen, Ja, Nein, müde)
ist es aufwendig, jedes Mal ein Bild zu beschaffen, obwohl es dafür passende Emojis gibt.
Kacheln werden nicht von der Zielperson selbst angelegt, sondern von Bezugspersonen, die die App für sie
einrichten. Die Auswahl darf deshalb umfangreich sein und muss nicht auf die Bedienbarkeit durch die Zielperson
ausgelegt werden.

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
  emoji: "🥤"            # entweder Emoji (ein bis drei) …
- id: beispiel-3
  text: Tee mit Zitrone
  emoji: "🍵🍋"
- id: beispiel-2
  text: Spaziergang
  bild: bilder/spazieren.jpg   # … oder Bild
```

- Das Emoji-Motiv besteht aus **einem bis drei Emojis**, gespeichert als Unicode-Text in der YAML. Ein Emoji darf
  auch eine Kombination sein (Hautton, Verbindungszeichen, Flaggen). Es braucht keine Datei im Paket.
  Mehr als drei Emojis oder anderer Text im Feld sind eine Warnung, die Kachel nutzt dann die ersten drei.
- Der Admin-Editor bietet beim Anlegen beide Wege an: Bild hochladen oder Emojis wählen. Die Auswahl umfasst
  **alle Emojis**, nicht nur eine kuratierte Teilmenge, mit **Textsuche** (deutsche Suchbegriffe, z. B. „Tee“
  findet 🍵) und Kategorien. Die Suche filtert die Liste schon während der Eingabe.
  Solange die Emoji-Schrift des Geräts verwendet wird, zeigt die Auswahl nur Emojis, die das Gerät darstellen kann.
- Gelten gleichzeitig `bild` und `emoji`, hat das Bild Vorrang und der Import meldet eine Warnung.
  Fehlt beides oder ist das Motiv nicht darstellbar, erscheint ein neutrales Platzhaltermotiv (ebenfalls Warnung, kein Fehler).
- Die Pflicht aus ADR 0006 lautet damit: im Editor ein Motiv (Bild oder Emoji) pro Kachel, beim Import nur Warnung.

## Konsequenzen

- Positiv: einfache Kacheln sind in Sekunden angelegt, Pakete werden kleiner.
- Negativ / in Kauf genommen: Emojis sehen auf Tablet und PC unterschiedlich aus.
  Auf dem Zielgerät dürfen nur dort darstellbare Emojis angeboten werden.
- Bei drei Emojis wird jedes kleiner dargestellt. Das Layout in der quadratischen Kachel (nebeneinander oder
  gestaffelt) wird im Prototyp ausprobiert.
- Die Textsuche braucht deutsche Namen und Schlagwörter zu jedem Emoji. Dafür bieten sich die Unicode-CLDR-Annotationen
  an (Lizenz vor der Einbindung prüfen). Sie liegen als Datei in der App, die Suche funktioniert offline.
- Folgearbeiten: Darstellung der Emojis im Prototyp auf dem Tablet prüfen. Falls sie nicht überzeugt oder
  Lücken hat, eine Emoji-Schrift mitliefern (z. B. Noto Color Emoji unter OFL, Lizenz vorher prüfen),
  dann ist die Darstellung überall gleich und offline gesichert.
