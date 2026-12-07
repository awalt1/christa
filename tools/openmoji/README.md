# OpenMoji-Grafiken und Suchindex erzeugen

Diese Werkzeuge erzeugen den Inhalt von `shared/src/commonMain/resources/openmoji/`
(siehe [ADR 0007](../../docs/adr/0007-kachelmotiv-bild-oder-emoji.md) und
[ADR 0008](../../docs/adr/0008-openmoji-als-emoji-grafiken.md)):

- `<HEXCODE>.png`: OpenMoji-Farbgrafiken, verkleinert auf 160 × 160 px, Dateiname wie in `openmoji.json`
  (Großbuchstaben, jeder Codepunkt mindestens vierstellig, mit `-` verbunden, z. B. `0031-FE0F-20E3.png`).
- `index.tsv`: eine Zeile je Emoji, durch Tabulatoren getrennt:
  `Emoji`, `Hexcode`, `Gruppe`, `Untergruppe`, `deutsche Suchbegriffe`, `englische Suchbegriffe`
  (CLDR-Name zuerst, dann Stichwörter, mit ` | ` getrennt; Englisch seit [ADR 0025](../../docs/adr/0025-zweisprachigkeit.md)).
- `LICENSE.txt` und `CLDR-LICENSE.txt`: Lizenzhinweise (von Hand gepflegt, bei neuer Version anpassen).

Aufgenommen werden nur Emojis aus dem Unicode-Standard. Die OpenMoji-Zusatzmotive (Gruppen `extras-openmoji`,
`extras-unicode` und Codepunkte im Privatbereich E000–F8FF) fehlen absichtlich. Hauttöne sind enthalten.

Die heruntergeladenen Rohdaten gehören **nicht** ins Repository.

## Quellen (aktueller Stand)

| Daten | Version | Herkunft | Lizenz |
|---|---|---|---|
| `openmoji-618x618-color.zip` | OpenMoji 17.0.0 | https://github.com/hfg-gmuend/openmoji/releases | CC BY-SA 4.0 |
| `openmoji.json` | OpenMoji 17.0.0 | `data/openmoji.json` im Tag `17.0.0` | CC BY-SA 4.0 |
| `de/annotations.json` | CLDR 49.0.0 | `cldr-json/cldr-annotations-full/annotations/de/` in https://github.com/unicode-org/cldr-json | Unicode License v3 |
| `de/annotations.json` (abgeleitet) | CLDR 49.0.0 | `cldr-json/cldr-annotations-derived-full/annotationsDerived/de/` | Unicode License v3 |
| `en/annotations.json` und abgeleitet | CLDR 49.0.0 | wie oben, Ordner `en/` | Unicode License v3 |

## Ablauf

Voraussetzungen: Node.js (18 oder neuer) und ein JDK 11 oder neuer (z. B. das JBR von Android Studio).
In einem leeren Arbeitsordner außerhalb des Repositorys, `<V>` ist die OpenMoji-Version, `<C>` der cldr-json-Tag:

```sh
curl -L -o openmoji-618x618-color.zip https://github.com/hfg-gmuend/openmoji/releases/download/<V>/openmoji-618x618-color.zip
curl -L -o openmoji.json https://raw.githubusercontent.com/hfg-gmuend/openmoji/<V>/data/openmoji.json
curl -L -o annotations.json https://raw.githubusercontent.com/unicode-org/cldr-json/<C>/cldr-json/cldr-annotations-full/annotations/de/annotations.json
curl -L -o annotations-derived.json https://raw.githubusercontent.com/unicode-org/cldr-json/<C>/cldr-json/cldr-annotations-derived-full/annotationsDerived/de/annotations.json
curl -L -o annotations-en.json https://raw.githubusercontent.com/unicode-org/cldr-json/<C>/cldr-json/cldr-annotations-full/annotations/en/annotations.json
curl -L -o annotations-derived-en.json https://raw.githubusercontent.com/unicode-org/cldr-json/<C>/cldr-json/cldr-annotations-derived-full/annotationsDerived/en/annotations.json

# Alten Stand entfernen (nur PNGs und index.tsv, die Lizenzdateien bleiben)
OUT=<Repository>/shared/src/commonMain/resources/openmoji
rm -f "$OUT"/*.png "$OUT"/index.tsv

# 1. index.tsv und die Liste der Hexcodes erzeugen
node <Repository>/tools/openmoji/build-index.mjs openmoji.json annotations.json annotations-derived.json "$OUT" hexcodes.txt

# 1b. Englische Suchbegriffe als sechste Spalte anhängen (en-Annotationen wie oben, Ordner en/)
node <Repository>/tools/openmoji/add-keywords.mjs "$OUT/index.tsv" annotations-en.json annotations-derived-en.json 6

# 2. Grafiken direkt aus dem ZIP verkleinern (wenig Speicher genügt)
java -Xmx512m <Repository>/tools/openmoji/ResizeOpenMoji.java openmoji-618x618-color.zip hexcodes.txt "$OUT" 160

# 3. Prüfen, ob der Standardinhalt vollständig abgedeckt ist
node <Repository>/tools/openmoji/check-content.mjs <Repository>/shared/src/commonMain/resources/default-content/de/content.yaml "$OUT"
node <Repository>/tools/openmoji/check-content.mjs <Repository>/shared/src/commonMain/resources/default-content/en/content.yaml "$OUT"
```

Danach Version und Kantenlänge in `LICENSE.txt`, `CLDR-LICENSE.txt`, in dieser Datei und in der `README.md`
anpassen. Stand 17.0.0 mit 160 px: 3.953 Grafiken, zusammen rund 20,5 MB (dazu `index.tsv` mit rund 0,6 MB).
Wird es zu groß, mit 128 px erzeugen.
