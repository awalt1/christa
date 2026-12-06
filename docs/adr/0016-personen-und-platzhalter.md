# 0016: Personen zentral verwalten, Platzhalter in Kacheln

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Hinweis:** Die Feldnamen sind durch [ADR 0017](0017-yaml-schema-label-text-englisch.md) englisch
  (`personen` → `people`, `wem`/`wen` → `dative`/`accusative`, `tier` → `animal`, `nur` → `only` mit `humans`/`animals`,
  Platzhalter `{wer}`/`{wem}`/`{wen}` → `{name}`/`{dative}`/`{accusative}`). Die Entscheidung gilt unverändert.

## Kontext

Die wichtigste persönliche Anpassung sind die Menschen im Umfeld: Familie, Freunde, Nachbarn, Helfer, auch Haustiere.
Sie kommen in vielen Zusammenhängen vor: „Wie geht es …?“, „Wann kommt …?“, „Bitte ruf … an.“, „Grüß … von mir.“,
„Ich vermisse …“, „Zeig mir Fotos von …“, „Ich möchte mit … spazieren gehen.“

Legt man für jede Person in jedem Zusammenhang eine eigene Kachel an, entstehen sehr viele Kacheln. Bei einer neuen
Person vergisst man leicht Stellen, und ändert sich etwas, muss es überall nachgezogen werden.

Dazu kommt die Grammatik: Namen bleiben im Deutschen in allen Fällen gleich („Wie geht es Oma?“, „Bitte ruf Oma an.“).
Bezeichnungen mit Artikel oder Possessiv ändern sich („Wie geht es unserem Hund?“, „Bitte bring unseren Hund zu mir.“).

## Betrachtete Optionen

1. **Personen als normale Kacheln in jedem Zusammenhang:**
   - Vorteile: kein neuer Mechanismus.
   - Nachteile: Personen mal Zusammenhänge ergibt viele Kacheln. Fehleranfällig bei neuen oder entfernten Personen.
2. **Eine Personenseite je Person** (Themenkachel mit Foto, darunter fertige Sätze):
   - Vorteile: über das Gesicht sehr leicht zu finden.
   - Nachteile: Jede Person wiederholt dieselben zehn bis fünfzehn Sätze. Eine Änderung am Satzangebot muss bei jeder
     Person nachgezogen werden. In Listen wie „Wie geht es …“ fehlt die Person trotzdem.
3. **Zentrale Personenliste und Platzhalter in Kacheln:** Personen werden einmal angelegt. Eine Kachel mit Platzhalter
   erscheint automatisch einmal je Person.
   - Vorteile: eine Stelle für alle Personen, die überall wirkt. Personenseiten und Listen entstehen aus denselben Daten.
   - Nachteile: neuer Mechanismus in App, Editor und Prüfung. Die Fälle müssen je Person stimmen.

## Entscheidung

Wir nutzen **Option 3**.

### Personenliste

- Im Optionsmenü gibt es den Bereich **„Personen“**: anlegen, bearbeiten, sortieren, löschen.
- Gespeichert wird die Liste in `inhalt.yaml` im Block `personen`, die Fotos liegen in `bilder/`. Personen gehören damit
  zum Inhalt und wandern mit Export und Import ([ADR 0006](0006-export-import-paket-zip.md)). Das ergänzt
  [ADR 0009](0009-yaml-schema.md): Das Paket enthält die Konversationspfade **und die darin verwendeten Personen**.
- Das mitgelieferte Standardpaket enthält **zwölf Platzhalter-Einträge mit Kürzeln** (zehn Menschen, zwei Tiere),
  ohne Fotos (Liste in [`docs/standardinhalt.md`](../standardinhalt.md), Abschnitt 5.9). Bezugspersonen ersetzen sie im
  Optionsmenü durch Namen und Fotos oder löschen sie. Echte Namen und Fotos stehen nie im Repository.

```yaml
personen:
  - id: oma
    name: Oma                  # Anzeige und Nominativ {wer}; Dativ und Akkusativ sind gleich
    bild: bilder/oma.jpg
  - id: hund
    name: unser Hund           # Nominativ {wer}
    wem: unserem Hund          # Dativ
    wen: unseren Hund          # Akkusativ
    tier: true
    emoji: "🐕"
```

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `id` | beim Export immer | Stabile Kennung wie bei Kacheln (ADR 0009) |
| `name` | ja | Anzeige und Nominativ (`{wer}`) |
| `bild` oder `emoji` | nein | Motiv nach [ADR 0007](0007-kachelmotiv-bild-oder-emoji.md), meist ein Foto |
| `wem` | nein | Dativ (`{wem}`). Standard: `name` |
| `wen` | nein | Akkusativ (`{wen}`). Standard: `name` |
| `tier` | nein | `true` für ein Tier. Standard: `false` |

- Ein Eintrag steht immer für **eine** Person oder **ein** Tier (Einzahl), damit Verbformen stimmen („Wann kommt …?“).
  Gruppen wie „die Kinder“ bleiben normale Kacheln und stehen im Standardinhalt hinter den Personen.
- Es werden **immer alle Personen** gezeigt (gefiltert nur nach Mensch oder Tier, siehe `nur`). Eine Auswahl je Liste
  oder je Person gibt es nicht.
- Die **Reihenfolge der Liste gilt überall**. Die wichtigsten Personen stehen zuerst.
- Editor: Zum Anlegen genügen Name und Foto. Die Fälle stehen einklappbar unter „Grammatik“ und sind mit dem Namen
  vorbelegt. Eine **Vorschau** zeigt Beispielsätze („Wie geht es …?“, „Bitte ruf … an.“, „Wann kommt …?“), damit
  falsche Fälle sofort auffallen.

### Platzhalter

- In `text` und `satz` einer Kachel dürfen die Platzhalter **`{wer}`** (Nominativ), **`{wem}`** (Dativ) und
  **`{wen}`** (Akkusativ) stehen. Die Fragewörter zeigen, welcher Fall gemeint ist.
- **Musterkachel:** Enthält der `text` einer Kachel einen Platzhalter und ist auf dem Pfad noch keine Person gewählt,
  erscheint an ihrer Stelle **je Person eine Kachel**, in der Reihenfolge der Liste. Die Platzhalter werden durch die
  Formen der Person ersetzt. Als Motiv gilt das Bild oder Emoji der Person, sonst das Motiv der Musterkachel.
  Wo die Personen in einer Liste stehen, bestimmt damit die Position der Musterkachel unter ihren Geschwistern
  (Reihenfolge der YAML, ADR 0009). Feste Kacheln davor bleiben vorn, feste Kacheln dahinter rücken mit jeder Person
  einen Platz nach hinten.
- **Die gewählte Person gilt im ganzen Zweig:** Unterhalb einer so erzeugten Kachel beziehen sich alle Platzhalter auf
  diese Person, es wird nicht erneut aufgefächert. So entsteht mit einer einzigen Musterkachel `{wer}` und
  `sprechen: false` ([ADR 0015](0015-kacheln-ohne-sprachausgabe.md)) für jede Person eine **Personenseite** mit Foto.
- **Filter `nur`:** Eine Kachel mit `nur: menschen` oder `nur: tiere` erscheint nur für passende Personen.
  An einer Musterkachel wählt der Filter die Personen aus, im Zweig einer gewählten Person blendet er die Kachel ein
  oder aus. Ohne `nur` gilt die Kachel für alle.
- **Leere Kacheln verschwinden:** Eine Kachel mit `kinder`, die nach dem Einsetzen keine sichtbaren Unterkacheln mehr
  hat, wird ausgeblendet. Ohne Personen verschwinden Musterkacheln einfach, und der Standardinhalt funktioniert auch
  mit leerer Liste.
- Beginnt ein Satz mit einem Platzhalter, schreibt die App den ersten Buchstaben groß („unser Hund“ → „Unser Hund …“).
- Erzeugte Kacheln stehen nicht in der Datei. Ihre interne Kennung leitet die App aus der `id` der Musterkachel und der
  `id` der Person ab. Der Verlauf speichert wie bisher den fertigen Satz als Text
  ([ADR 0011](0011-persistenz-dateibasiert.md)), spätere Änderungen an Personen ändern ihn nicht.
- Texte mit Platzhalter stehen in der YAML **in Anführungszeichen**, denn eine geschweifte Klammer am Anfang hat in
  YAML eine eigene Bedeutung (wie `#` bei `farbe`, ADR 0009). Der Export setzt die Anführungszeichen immer.

```yaml
kacheln:
  - id: familie
    text: Familie & Menschen
    sprechen: false
    kinder:
      - id: personenseite
        text: "{wer}"                          # je Person eine Kachel mit Foto
        sprechen: false
        kinder:
          - id: p-wie-geht-es
            text: "Wie geht es {wem}?"         # „Wie geht es Oma?“
          - id: p-anrufen
            text: "Bitte ruf {wen} an."
            nur: menschen
          - id: p-futter
            text: "Hat {wer} schon Futter bekommen?"
            nur: tiere
      - id: wie-geht-es
        text: Wie geht es
        kinder:
          - id: wie-geht-es-dir
            text: dir?
          - id: wie-geht-es-person
            text: "{wem}?"                     # je Person: „Oma?“ → „Wie geht es Oma?“
          - id: wie-geht-es-familie
            text: der Familie?
```

### Prüfung beim Einlesen

Fortschreibung von ADR 0009 und [ADR 0014](0014-robustheit.md). Alles sind Warnungen, der Import läuft weiter.

- `personen` fehlt: leere Liste.
- Person ohne `name`: Der Eintrag wird übersprungen. Fehlende oder doppelte `id`: Die App vergibt eine neue.
- Unbekannter Platzhalter (z. B. `{wenn}`): Der Text bleibt unverändert.
- Platzhalter in `satz`, obwohl weder der Pfad eine Person hat noch die Kachel selbst eine Musterkachel ist:
  Die Kachel wird nicht angezeigt.
- Ungültiger Wert bei `nur`: gilt als „für alle“.

**Schema:** Es gibt noch keine App-Version, die Felder gehören deshalb von Anfang an zu Schema 1. Eine App ohne diese
Funktion würde Platzhalter wörtlich anzeigen.

## Konsequenzen

- Positiv: Eine Person wird einmal angelegt und erscheint überall. Neue oder entfernte Personen wirken sofort an allen
  Stellen. Personenseiten mit Foto entstehen ohne Mehraufwand. Das Satzangebot für Personen wird an einer Stelle
  gepflegt. Der Standardinhalt enthält nur Kürzel statt Namen und trotzdem alle Stellen, an denen Personen vorkommen.
- Negativ / in Kauf genommen: neuer Mechanismus in App, Editor und Prüfung. Korrekte Sätze hängen an korrekten Fällen
  (gemildert durch Vorbelegung und Vorschau). Da immer alle Personen erscheinen, verlängert jede Person jede Liste
  mit Musterkachel um einen Platz. Bei zwölf Personen sind das eineinhalb Seiten mehr (4×2). Gesteuert wird das über
  die Reihenfolge der Personen und die Position der Musterkachel. Genitiv und Mehrzahl werden nicht unterstützt.
- Folgearbeiten:
  - Bereich „Personen“ im Optionsmenü mit Vorschau entwerfen.
  - Beispielpaket mit erfundenen Personen als Testdatei (Platzhalter, Filter, leere Liste, falsche Platzhalter).
- Zurückgestellt: eine Aussprachehilfe für Namen, die die Sprachausgabe falsch ausspricht.
