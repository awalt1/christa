# 0027: Linkes Panel immer sichtbar, nicht einklappbar

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW
- **Ersetzt:** das Ein- und Ausklappen des Panels in ADR 0013

## Kontext

Nach ADR 0013 ließ sich das linke Panel (Startseite, Verlauf, Klingel, Notfall, Ja, Nein) über einen Griff am Rand
ein- und ausklappen, der Zustand blieb gespeichert. Der Griff liegt direkt zwischen Panel und Kacheln. Bei
eingeschränkter Motorik trifft man ihn leicht aus Versehen. Danach fehlen Notfall, Klingel, Ja und Nein, und die
Person kann das Panel womöglich nicht selbst zurückholen. Mit den Blätterleisten oben und unten (ADR 0026) bringt
das Einklappen den Kacheln außerdem kaum Platz, weil ihre Größe von der Höhe begrenzt wird.

## Betrachtete Optionen

1. **Einklappbar lassen, Griff kleiner oder nur in den Optionen:** spart im Alltag nichts und bleibt eine Fehlerquelle.
2. **Panel immer sichtbar, kein Griff, keine Einstellung.**

## Entscheidung

Wir nutzen **Option 2**. Das Panel ist immer ausgeklappt, es gibt keinen Griff und keine Einstellung dafür. Der frühere
Wert `panel_expanded` in `settings.yaml` wird ignoriert. Die frei gewordene Breite des Griffs geht an die Panel-Buttons.

## Konsequenzen

- Positiv: Notfall, Klingel, Ja, Nein und Startseite sind immer erreichbar. Eine Fehlbedienung weniger.
- Negativ / in Kauf genommen: Die Breite des Panels steht den Kacheln nie zur Verfügung.
- Folgearbeiten: keine. Die Prüffrage aus ADR 0013 zum eingeklappten Streifen entfällt.
