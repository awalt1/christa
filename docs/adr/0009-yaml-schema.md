# 0009: YAML-Schema für die Konversationspfade

- **Status:** Ersetzt durch [0017](0017-yaml-schema-label-text-englisch.md)
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

ADR 0006 legt das ZIP-Paket mit `inhalt.yaml` fest, ADR 0004 das Inhaltsmodell (Satzbausteine entlang eines Pfads),
ADR 0007 das Kachelmotiv. Offen ist die genaue Form der YAML: Struktur, Pflichtfelder, Versionierung und der Umgang
mit Fehlern. Die Datei wird von Bezugspersonen auch von Hand am PC bearbeitet, sie soll also gut lesbar sein.
Die App darf wegen einer fehlerhaften Datei nie unbenutzbar werden (Leitprinzip: Verlässlichkeit vor Funktionsumfang).

Konfigurierbar sind **nur die Hauptkonversationspfade**. Die besonderen Funktionen der App (Kopfleiste,
Schnellzugriff mit Klingel, Notfall, Ja/Nein/Moment, Verlauf, Admin-Menü) legen wir selbst fest und liefern sie
fest mit der App aus. Sie stehen nicht in der YAML.

## Betrachtete Optionen

1. **Verschachtelter Baum:** Kinder stehen direkt unter ihrer Kachel.
   - Vorteile: Struktur sofort sichtbar, Reihenfolge ergibt sich aus der Position, keine Verweise auf Eltern nötig.
   - Nachteile: tiefe Einrückung bei vielen Ebenen (in der Regel nur 2–3).
2. **Flache Liste mit Verweis auf die Elternkachel (`eltern: id`):**
   - Vorteile: einfach zu verarbeiten. Nachteile: schwer lesbar, Verweise können ins Leere zeigen oder Zyklen bilden.

## Entscheidung

Wir nutzen einen **verschachtelten Baum (Option 1)**. Schlüssel sind deutsch und ASCII (keine Umlaute),
die Datei ist UTF-8 und verwendet nur einfaches YAML (keine Anker, Verweise oder Tags).

```yaml
schema: 1                          # Schema-Version, ganze Zahl
exportiert: 2026-12-06T10:00:00Z   # nur zur Information
app_version: 0.1.0                 # nur zur Information

kacheln:                           # oberste Ebene (Startseite)
  - id: trinken
    text: Ich möchte
    emoji: "🥤"
    farbe: "#1E88E5"
    kinder:
      - id: trinken-tee
        text: etwas trinken
        emoji: "🍵"
        kinder:
          - id: trinken-tee-zitrone
            text: einen Tee mit Zitrone
            emoji: "🍵🍋"
  - id: spazieren
    text: Ich möchte spazieren gehen
    bild: bilder/spazieren.jpg
  - id: danke
    text: Danke
    emoji: "🙏"
    satz: Vielen Dank.
```

**Kachel**

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `id` | beim Export immer | Stabile Kennung (Kleinbuchstaben, Ziffern, `-`), eindeutig in der ganzen Datei |
| `text` | ja | Satzbaustein: wird auf der Kachel angezeigt und gesprochen |
| `bild` oder `emoji` | ja (im Editor) | Motiv nach ADR 0007; `bild` ist ein relativer Pfad im Paket (ADR 0006) |
| `kinder` | nein | Unterkacheln; die Kachel öffnet dann die nächste Ebene |
| `satz` | nein | Vollständiger Satz, der beim Antippen sofort gesprochen wird (ADR 0004), z. B. „Vielen Dank.“ |
| `farbe` | nein | Kachelfarbe als Hex-Wert `#RRGGBB`, in Anführungszeichen (sonst gilt `#` in YAML als Kommentar) |

- Eine Kachel ohne `kinder` und `satz` ist ein Ende des Pfads: Gesprochen wird der Satz aus den
  `text`-Werten entlang des Pfads (ADR 0004).
- **Reihenfolge und Raster:** Die Kacheln erscheinen in der Reihenfolge der Liste, von oben links nach unten rechts,
  Zeile für Zeile. Wie viele Zeilen und Spalten eine Seite hat, ergibt sich in der App aus Ausrichtung,
  Bildschirm und Kachelgröße (die Kacheln können größer oder kleiner eingestellt werden, ADR 0005).
  Weder Raster noch Seiten stehen in der Datei. Es gibt keine leeren Plätze.
- Ein Inhalt ohne Kacheln ist gültig (leere App), damit ein Neuanfang möglich ist.

**Nicht in der Datei (präzisiert ADR 0006):** Einstellungen der App (Ausrichtung, Auslösung, Sperrzeit,
Kachelgröße, Sprachausgabe), Schnellzugriff, Klingel, Notfall, Zugangsschutz des Admin-Modus und alles, was nur für
das einzelne Gerät gilt. Das Paket enthält ausschließlich die Konversationspfade und deren Bilder.
Ein Block `einstellungen` lässt sich später ergänzen, ohne die Schema-Version zu erhöhen (siehe unten).

**Schema-Version**

- `schema` ist eine ganze Zahl. Sie wird nur bei **nicht abwärtskompatiblen** Änderungen erhöht.
  Neue optionale Felder erhöhen sie nicht.
- Eine neuere Version als die App kennt, ist ein Fehler (Import abgelehnt, ADR 0006).
  Eine ältere Version wird beim Import automatisch umgewandelt.

**Umgang mit Fehlern** (Fortschreibung von ADR 0006: Fehler lehnen ab, Warnungen lassen den Import zu)

- *Fehler:* YAML nicht lesbar, `schema` fehlt oder ist unbekannt neuer, keine Liste unter `kacheln`.
- *Warnung, Import läuft weiter:*
  - `id` fehlt oder ist doppelt: die App vergibt eine neue Kennung. So lassen sich auch handgeschriebene Dateien importieren.
  - `text` fehlt: die Kachel bekommt einen leeren Text und wird markiert.
  - `kinder` und `satz` gleichzeitig: `kinder` gilt, `satz` wird ignoriert.
  - `farbe` ist kein gültiger Hex-Wert: es gilt die Standardfarbe.
  - Unbekannte Schlüssel: ignoriert.
  - Motiv fehlt oder ist nicht darstellbar (ADR 0006, 0007, 0008): Platzhalter.

## Konsequenzen

- Positiv: lesbare, von Hand pflegbare Datei. Fehlerhafte Dateien führen zu Warnungen statt zum Abbruch.
  Stabile IDs ermöglichen später Zusammenführen. Das Paket bleibt klein und enthält nur Inhalte.
  Raster, Kachelgröße und Ausrichtung lassen sich ändern, ohne die Datei anzufassen.
- Negativ / in Kauf genommen: Bei sehr tiefen Bäumen wird die Einrückung unübersichtlich.
  Jede Kachel mit Pfad-Sätzen muss grammatisch zu ihren Eltern passen (Pflege durch Bezugspersonen).
  Einstellungen müssen auf jedem Gerät einzeln gesetzt werden.
- Folgearbeiten:
  - Textfarbe automatisch nach Helligkeit der Kachelfarbe wählen (hell/dunkel), damit jede Hex-Farbe lesbar bleibt.
  - YAML-Bibliothek für Kotlin Multiplatform wählen (z. B. auf Basis von kotlinx.serialization) und Lizenz prüfen.
  - Beispiel-Paket mit erfundenen, generischen Daten ins Repository legen und als Testdatei nutzen.
