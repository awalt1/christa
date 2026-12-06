# 0009: YAML-Schema für Inhalt und Einstellungen

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

ADR 0006 legt das ZIP-Paket mit `inhalt.yaml` fest, ADR 0004 das Inhaltsmodell (Satzbausteine entlang eines Pfads),
ADR 0007 das Kachelmotiv. Offen ist die genaue Form der YAML: Struktur, Pflichtfelder, Versionierung und der Umgang
mit Fehlern. Die Datei wird von Bezugspersonen auch von Hand am PC bearbeitet, sie soll also gut lesbar sein.
Die App darf wegen einer fehlerhaften Datei nie unbenutzbar werden (Leitprinzip: Verlässlichkeit vor Funktionsumfang).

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
schema: 1                      # Schema-Version, ganze Zahl
exportiert: 2026-12-06T10:00:00Z   # nur zur Information
app_version: 0.1.0             # nur zur Information

einstellungen:
  ausrichtung: quer            # quer | hoch (ADR 0005)
  ausloesung: beruehren        # beruehren | loslassen | verweilen
  sperrzeit_ms: 600

schnellzugriff:                # dauerhaft erreichbare Kacheln
  - id: ja
    text: Ja
    emoji: "👍"
    satz: Ja.
  - id: klingel
    text: Klingel
    emoji: "🔔"
    aktion: klingel

kacheln:                       # oberste Ebene (Startseite)
  - id: trinken
    text: Ich möchte
    emoji: "🥤"
    farbe: blau
    kinder:
      - id: trinken-tee
        text: etwas trinken
        emoji: "🍵"
        kinder:
          - id: trinken-tee-zitrone
            text: einen Tee mit Zitrone
            emoji: "🍵🍋"
      - leer: true             # reserviert einen Platz im Raster
  - id: spazieren
    text: Ich möchte spazieren gehen
    bild: bilder/spazieren.jpg
```

**Kachel**

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `id` | beim Export immer | Stabile Kennung (Kleinbuchstaben, Ziffern, `-`), eindeutig in der ganzen Datei |
| `text` | ja | Satzbaustein: wird auf der Kachel angezeigt und gesprochen |
| `bild` oder `emoji` | ja (im Editor) | Motiv nach ADR 0007; `bild` ist ein relativer Pfad im Paket (ADR 0006) |
| `kinder` | nein | Unterkacheln; die Kachel öffnet dann die nächste Ebene |
| `satz` | nein | Vollständiger Satz, der beim Antippen sofort gesprochen wird (ADR 0004), z. B. „Ja.“ |
| `aktion` | nein | Feste, von der App bekannte Aktion statt Sprechen, zunächst nur `klingel` |
| `farbe` | nein | Name aus einer festen Palette der App (kein freier Farbwert), damit der Kontrast gesichert bleibt |
| `leer: true` | nein | Platzhalter für einen freien Platz im Raster, sonst keine weiteren Felder |

- Eine Kachel ohne `kinder`, `satz` und `aktion` ist ein Ende des Pfads: Gesprochen wird der Satz aus den
  `text`-Werten entlang des Pfads (ADR 0004).
- Die Reihenfolge in der Liste ist die Reihenfolge im Raster. Seiten ergeben sich aus Raster und Reihenfolge,
  sie stehen nicht in der Datei.
- `schnellzugriff` hat dieselbe Kachelform, aber keine `kinder`.
- Ein Inhalt ohne Kacheln ist gültig (leere App), damit ein Neuanfang möglich ist.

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
  - `kinder` und `satz` oder `aktion` gleichzeitig: `kinder` gilt, der Rest wird ignoriert.
  - Unbekannte Schlüssel, unbekannte `farbe`, unbekannte `aktion`, unbekannter Wert in `einstellungen`:
    ignoriert, es gilt der Standardwert.
  - Motiv fehlt oder ist nicht darstellbar (ADR 0006, 0007, 0008): Platzhalter.

**Einstellungen**

- Der Block `einstellungen` ist optional, jeder Wert hat einen Standard. Er enthält nur Werte, die auf dem Tablet
  und am PC sinnvoll übernommen werden. Die genaue Liste und die Standardwerte folgen mit den UX-Entscheidungen
  (Auslösemodus, Kachelgröße, Sprachausgabe).
- **Nicht im Paket:** Zugangsschutz des Admin-Modus und alles, was nur für das einzelne Gerät gilt.

## Konsequenzen

- Positiv: lesbare, von Hand pflegbare Datei. Fehlerhafte Dateien führen zu Warnungen statt zum Abbruch.
  Stabile IDs ermöglichen später Zusammenführen und Verlaufsfunktionen.
- Negativ / in Kauf genommen: Bei sehr tiefen Bäumen wird die Einrückung unübersichtlich.
  Jede Kachel mit Pfad-Sätzen muss grammatisch zu ihren Eltern passen (Pflege durch Bezugspersonen).
- Folgearbeiten:
  - Palette der Farben und Liste der Aktionen festlegen (zusammen mit den UX-Punkten Farben/Kontrast, Klingel, Notfall).
  - Inhalt des Schnellzugriffs klären (dauerhaft sichtbar oder aufklappbar, welche Buttons).
  - YAML-Bibliothek für Kotlin Multiplatform wählen (z. B. auf Basis von kotlinx.serialization) und Lizenz prüfen.
  - Beispiel-Paket mit erfundenen, generischen Daten ins Repository legen und als Testdatei nutzen.
