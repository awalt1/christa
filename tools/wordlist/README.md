# Häufigkeitsliste für die Wortvorschläge erzeugen

Das Skript `build-wordlist.mjs` erzeugt `shared/src/commonMain/resources/wordlist/<sprache>.txt`, die Grundlage der
Wortvorschläge der Tastatur ([ADR 0028](../../docs/adr/0028-freitext-tastatur-mit-wortvorschlaegen.md)).

```
node tools/wordlist/build-wordlist.mjs --lang de
node tools/wordlist/build-wordlist.mjs --lang en
```

Optionen: `--max 40000` (Länge der Liste), `--cache <ordner>` (Rohdaten, Standard: Temp-Ordner). Die Rohdaten
(rund 230–290 MB je Sprache) gehören **nicht** ins Repository. Benötigt werden Node.js und `tar`.

## Quellen

| Daten | Herkunft | Lizenz | Wofür |
|---|---|---|---|
| FrequencyWords 2018, `de_50k`/`en_50k` | https://github.com/hermitdave/FrequencyWords (OpenSubtitles) | CC BY-SA 4.0 | Häufigkeit, Reihenfolge |
| `deu_news_2023_1M`, `eng_news_2023_1M` | https://wortschatz.uni-leipzig.de/en/download | CC BY | Groß- und Kleinschreibung, Filter |

Das Ergebnis steht unter CC BY-SA 4.0, Hinweise in `resources/wordlist/LICENSE.txt`, in der README und in der App
(Optionen, Info).

## Regeln

- Die Untertitel bilden gesprochene Alltagssprache ab, sind aber kleingeschrieben. Die Schreibung kommt aus dem
  Leipzig-Korpus, gezählt **ohne** Wörter am Satzanfang (sonst gälte „Das“ als Schreibweise von „das“).
- Haben zwei Schreibweisen je mindestens 20 % („Essen“/„essen“, „Morgen“/„morgen“), bleiben beide, die Häufigkeit
  wird aufgeteilt.
- Höfliche Anrede („Sie“, „Ihnen“, „Ihr“ …) bekommt einen festen Anteil von 30 %, weil Nachrichten sie kaum zeigen.
- Wörter, die im Korpus fehlen, fallen weg (Tippfehler, Filmnamen). Wörter, die dort nur am Satzanfang stehen
  („danke“), bleiben kleingeschrieben.
- Englisch: Die Untertitel trennen Kurzformen am Apostroph. „don“ + „'t“ wird wieder zu „don't“ zusammengesetzt,
  Bruchstücke wie „ll“ oder „re“ fallen weg. Formen wie „I'm“ fehlen deshalb noch.
- Einzelne Buchstaben nur, wenn sie Wörter sind (Englisch „a“, „I“).
