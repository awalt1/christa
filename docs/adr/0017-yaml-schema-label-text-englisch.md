# 0017: YAML-Schema, Fassung 2: `label` und `text`, englische Schlüssel

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Ersetzt:** [ADR 0009](0009-yaml-schema.md)
- **Hinweis:** Die Datei- und Ordnernamen sind inzwischen ebenfalls englisch
  ([ADR 0022](0022-englische-datei-und-ordnernamen.md)), z. B. `image: images/oma.jpg`.
- **Hinweis:** Das „…“ an weiterführenden Kacheln setzt die App automatisch, es steht nicht im `label`
  ([ADR 0018](0018-weiterfuehrende-kacheln-auslassungspunkte.md)). Das Beispiel unten ist entsprechend angepasst.

## Kontext

Nach [ADR 0009](0009-yaml-schema.md) ist der `text` einer Kachel zugleich Beschriftung und gesprochener Baustein.
Bei der Arbeit am Standardinhalt ([`docs/standardinhalt.md`](../standardinhalt.md)) zeigt sich, dass beides oft
auseinandergeht:

- Die Kachel soll kurz und gut lesbar sein („Kaffee …“), gesprochen werden soll ein natürlicher Baustein
  („eine Tasse Kaffee“).
- Eine Markierung wie „…“ für Kacheln, die eine Ebene öffnen, geht nur, wenn die Beschriftung nicht gesprochen wird.

Außerdem sind die Schlüssel bisher deutsch. Das Repository ist öffentlich und international auffindbar, die
`README.md` ist deshalb englisch. Die Datei soll auch für Mitwirkende ohne Deutschkenntnisse lesbar sein.
Die Inhalte selbst (Beschriftungen, Sätze, Namen) bleiben deutsch.

## Betrachtete Optionen

1. **`text` für beides, dazu eine optionale abweichende Sprachfassung** (`sprechen: "eine Tasse Kaffee"`):
   - Vorteile: Gleiche Texte stehen nur einmal in der Datei.
   - Nachteile: Das Feld ist mal Wahrheitswert, mal Text. Ob eine Kachel etwas anderes spricht, als sie zeigt,
     sieht man erst auf den zweiten Blick.
2. **Eigenes optionales Feld für die Sprachfassung** (`vorlesen`):
   - Vorteile: klare Typen.
   - Nachteile: kann `sprechen: false` widersprechen, braucht eine Vorrangregel.
3. **Zwei Pflichtfelder `label` (Anzeige) und `text` (Sprache):**
   - Vorteile: eindeutig, jede Kachel sagt ausdrücklich, was sie zeigt und was sie spricht. Keine Sonderfälle.
   - Nachteile: Bei vielen Kacheln stehen zwei gleiche oder fast gleiche Texte in der Datei.

Für die Schlüssel: deutsch wie bisher oder englisch.

## Entscheidung

Wir nutzen **zwei Pflichtfelder `label` und `text` (Option 3)** und **englische Schlüssel** in allen YAML-Dateien
der App (Inhaltspaket, Einstellungen, Verlauf). Die Werte, also Beschriftungen, Sätze und Namen, bleiben deutsch.
Datei- und Ordnernamen bleiben vorerst wie in [ADR 0006](0006-export-import-paket-zip.md) und
[ADR 0011](0011-persistenz-dateibasiert.md) (`inhalt.yaml`, `bilder/`).

Alles Übrige aus ADR 0009 gilt unverändert weiter und steht hier vollständig, damit das Schema an einer Stelle
beschrieben ist. Die Felder aus [ADR 0015](0015-kacheln-ohne-sprachausgabe.md) und
[ADR 0016](0016-personen-und-platzhalter.md) sind übernommen. Ihre Entscheidungen gelten, nur die Namen sind englisch.

```yaml
schema: 1                          # Schema-Version, ganze Zahl
exported: 2026-12-06T10:00:00Z     # nur zur Information
app_version: 0.1.0                 # nur zur Information

people:                            # ADR 0016
  - id: oma
    name: Oma                      # Anzeige und Nominativ
    image: bilder/oma.jpg
  - id: dog
    name: unser Hund
    dative: unserem Hund
    accusative: unseren Hund
    animal: true
    emoji: "🐕"

tiles:                             # oberste Ebene (Startseite)
  - id: food-drink
    label: Essen & Trinken
    speak: false                   # Themenkachel, ADR 0015
    emoji: "🍽️"
    color: "#43A047"
    children:
      - id: thirst
        label: Durst
        text: Ich habe Durst.              # gesprochen: „Ich habe Durst.“
        emoji: "🥤"
      - id: coffee
        label: Kaffee                      # angezeigt: „Kaffee …“ (ADR 0018)
        text: eine Tasse Kaffee
        emoji: "☕"
        children:
          - id: coffee-milk
            label: mit Milch
            text: mit Milch.               # gesprochen: „Eine Tasse Kaffee mit Milch.“
            emoji: "🥛"
      - id: tea
        label: Tee
        text: Tee
        emoji: "🍵"
        children:
          - id: tea-peppermint
            label: Pfefferminz
            sentence: Einen Pfefferminztee, bitte.   # ersetzt den ganzen Satz
            emoji: "🌿"
  - id: family
    label: Familie & Menschen
    speak: false
    emoji: "👨‍👩‍👧"
    children:
      - id: person-page
        label: "{name}"                    # je Person eine Kachel, ADR 0016
        speak: false
        children:
          - id: person-how-are-you
            label: Wie geht es?
            text: "Wie geht es {dative}?"  # gesprochen: „Wie geht es Oma?“
            emoji: "💬"
          - id: person-call
            label: Anrufen
            text: "Bitte ruf {accusative} an."
            only: humans
            emoji: "📞"
```

**Kachel (`tiles`, `children`)**

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `id` | beim Export immer | Stabile Kennung (Kleinbuchstaben, Ziffern, `-`), eindeutig in der ganzen Datei |
| `label` | ja | Beschriftung auf der Kachel. Wird nie gesprochen. |
| `text` | ja, außer bei `speak: false` oder `sentence` | Gesprochener Baustein: wird als Teilschritt gesprochen und ist Teil des Satzes am Pfadende (ADR 0004, 0012) |
| `image` oder `emoji` | ja (im Editor) | Motiv nach [ADR 0007](0007-kachelmotiv-bild-oder-emoji.md); `image` ist ein relativer Pfad im Paket (ADR 0006) |
| `children` | nein | Unterkacheln; die Kachel öffnet dann die nächste Ebene |
| `sentence` | nein | Ganzer Satz, der sofort gesprochen wird und den Satz aus dem Pfad ersetzt, auf jeder Ebene (ADR 0004, 0015) |
| `speak` | nein | `false`: Die Kachel wird nicht gesprochen und gehört nicht zum Satz, nur zusammen mit `children` (ADR 0015) |
| `color` | nein | Kachelfarbe als Hex-Wert `#RRGGBB`, in Anführungszeichen (sonst gilt `#` in YAML als Kommentar) |
| `only` | nein | `humans` oder `animals`: Kachel nur für passende Personen (ADR 0016) |

**Person (`people`)**, Bedeutung wie in ADR 0016

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `id` | beim Export immer | Stabile Kennung |
| `name` | ja | Anzeige und Nominativ (`{name}`) |
| `image` oder `emoji` | nein | Motiv, meist ein Foto |
| `dative` | nein | Dativ (`{dative}`). Standard: `name` |
| `accusative` | nein | Akkusativ (`{accusative}`). Standard: `name` |
| `animal` | nein | `true` für ein Tier. Standard: `false` |

**Platzhalter** (ADR 0016): `{name}` (Nominativ), `{dative}`, `{accusative}` in `label`, `text` und `sentence`.
Eine Kachel ist eine Musterkachel, wenn ihr `label` oder ihr `text` einen Platzhalter enthält und auf dem Pfad noch
keine Person gewählt ist. Texte mit Platzhalter stehen in Anführungszeichen.

**Sprechen und Anzeigen**

- Der Satz am Pfadende besteht aus den `text`-Werten der Kacheln entlang des Pfads, verbunden mit einem Leerzeichen.
  Kacheln mit `speak: false` fehlen darin, eine Kachel mit `sentence` ersetzt den ganzen Satz.
- Die Kopfleiste zeigt den **gesprochenen** Satz, nicht die Beschriftungen.
- Die App schreibt den ersten Buchstaben des Satzes groß („eine Tasse Kaffee“ → „Eine Tasse Kaffee mit Milch.“).
  Das gilt auch für Platzhalter am Satzanfang (ADR 0016).
- Editor: Beim Anlegen wird `text` mit dem `label` vorbelegt. Man ändert ihn nur, wenn etwas anderes gesprochen werden
  soll.

**Reihenfolge und Raster** (unverändert aus ADR 0009): Die Kacheln erscheinen in der Reihenfolge der Liste, von oben
links nach unten rechts, Zeile für Zeile. Zeilen und Spalten ergeben sich in der App aus Ausrichtung, Bildschirm und
Kachelgröße (ADR 0005). Weder Raster noch Seiten stehen in der Datei, und es gibt keine leeren Plätze. Ein Inhalt ohne
Kacheln ist gültig.

**Nicht in der Datei** (unverändert aus ADR 0009, ergänzt um ADR 0016): Einstellungen der App, Schnellzugriff,
Klingel, Notfall, Zugangsschutz und alles, was nur für das einzelne Gerät gilt. Das Paket enthält die
Konversationspfade, die darin verwendeten Personen und die Bilder.

**Schema-Version** (unverändert aus ADR 0009): `schema` ist eine ganze Zahl und wird nur bei nicht abwärtskompatiblen
Änderungen erhöht. Eine neuere Version, als die App kennt, ist ein Fehler. Eine ältere wird beim Import umgewandelt.
Da es noch keine App-Version gibt, ist diese Fassung **Schema 1**.

**Umgang mit Fehlern** (Fehler lehnen ab, Warnungen lassen den Import zu, ADR 0006 und 0014)

- *Fehler:* YAML nicht lesbar, `schema` fehlt oder ist unbekannt neuer, keine Liste unter `tiles`.
- *Warnung, Import läuft weiter:*
  - `id` fehlt oder ist doppelt: Die App vergibt eine neue Kennung.
  - `label` fehlt: Der `text` wird als Beschriftung verwendet. Fehlt auch er, bleibt die Kachel leer und wird markiert.
  - `text` fehlt (ohne `speak: false` und ohne `sentence`): Das `label` wird gesprochen.
  - `children` und `sentence` gleichzeitig: `children` gilt, `sentence` wird ignoriert.
  - `speak: false` ohne `children`: Das Feld wird ignoriert (ADR 0015).
  - `color` ist kein gültiger Hex-Wert: Es gilt die Standardfarbe.
  - Unbekannte Schlüssel: ignoriert.
  - Motiv fehlt oder ist nicht darstellbar (ADR 0006, 0007, 0008): Platzhalter.
  - Personen und Platzhalter: wie in ADR 0016.

**Umbenennung gegenüber den bisherigen ADRs**

| bisher (ADR 0007, 0009, 0015, 0016) | jetzt |
|---|---|
| `kacheln` | `tiles` |
| `kinder` | `children` |
| `text` (Anzeige und Sprache) | `label` (Anzeige) und `text` (Sprache) |
| `satz` | `sentence` |
| `bild` | `image` |
| `farbe` | `color` |
| `sprechen` | `speak` |
| `exportiert` | `exported` |
| `personen` | `people` |
| `wem`, `wen` | `dative`, `accusative` |
| `tier` | `animal` |
| `nur: menschen`, `nur: tiere` | `only: humans`, `only: animals` |
| `{wer}`, `{wem}`, `{wen}` | `{name}`, `{dative}`, `{accusative}` |

## Konsequenzen

- Positiv: Kurze Beschriftungen und natürliche Sätze schließen sich nicht mehr aus. Eine Markierung wie „…“ im
  `label` ist möglich. Jede Kachel ist eindeutig, es gibt keine versteckten Sonderfälle. Die Datei ist auch ohne
  Deutschkenntnisse lesbar.
- Negativ / in Kauf genommen: Jede Kachel nennt zwei Texte, auch wenn sie gleich sind, die Datei wird dadurch länger.
  Gemildert wird das durch die Vorbelegung im Editor und durch die nachsichtige Prüfung beim Import. In der Datei
  mischen sich englische Schlüssel und deutsche Inhalte.
- Folgearbeiten:
  - Im Standardinhalt die Beschriftungen festlegen, wo sie vom gesprochenen Text abweichen.
  - ADR 0007, 0015 und 0016 verweisen für die Feldnamen auf dieses ADR.
  - Klären, ob Datei- und Ordnernamen (`inhalt.yaml`, `bilder/`, Dateien im App-Speicher) ebenfalls englisch werden.
    (Entschieden in [ADR 0022](0022-englische-datei-und-ordnernamen.md): ja, englisch.)
