# 0020: Helle Kacheln mit farbigem Rand

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Jede Kachel kann eine Farbe haben (`color`, [ADR 0017](0017-yaml-schema-label-text-englisch.md)). Im Standardinhalt
hat jedes Thema eine Farbe, die seine Unterkacheln übernehmen ([`docs/standardinhalt.md`](../standardinhalt.md)).
Das Tablet liegt im Alltag auf dem Tisch, deshalb ist Blendung ein Thema. Text und Motiv müssen auch für eine ältere
Person gut lesbar sein. Offen war, wie die Farbe auf der Kachel erscheint.

## Betrachtete Optionen

1. **Vollflächig eingefärbte Kacheln:** Die Farbe fällt am stärksten auf. Große, kräftige Flächen können aber ermüden
   oder blenden, und bei manchen Farben ist der Kontrast zur Schrift knapp.
2. **Helle, neutrale Kacheln mit farbigem Rand oder Streifen:** bester Kontrast für Text und Motiv, ruhiges Bild,
   die Farbe bleibt als Orientierung erhalten. Sie fällt aber weniger auf.
3. **Erst nach dem Prototyp entscheiden.**

## Entscheidung

Wir nutzen **Option 2**.

- Die Kachelfläche ist hell und neutral, Text und Motiv stehen darauf in dunkler Schrift mit hohem Kontrast.
- `color` färbt **nur den Rand bzw. einen Streifen** der Kachel. Ohne `color` gilt die Standardfarbe.
- Der Bereich muss so breit sein, dass er auch auf Abstand und bei Blendung klar erkennbar ist.
- Rot bleibt dem Notfall vorbehalten ([ADR 0013](0013-bildschirmaufbau.md)).

Die genaue Form (umlaufender Rand oder Streifen oben bzw. links), die Breite, der Farbton der Fläche und die
endgültigen Themenfarben werden im Prototyp auf dem Tablet bestimmt.

## Konsequenzen

- Positiv: Lesbarkeit ist unabhängig von der gewählten Farbe, auch bei selbst gewählten Farben der Bezugspersonen.
  Weniger Blendung durch große Farbflächen. Die Folgearbeit aus ADR 0009, die Textfarbe nach der Kachelfarbe zu
  wählen, entfällt.
- Negativ / in Kauf genommen: Die Farbe wirkt schwächer als bei vollflächigen Kacheln. Die Orientierung muss stärker
  über Motiv und Beschriftung laufen.
- Folgearbeiten:
  - Im Prototyp Form und Breite des farbigen Bereichs, die Flächenfarbe und die Themenfarben festlegen.
  - Prüfen, ob die Themenfarben auch bei Farbsehschwäche unterscheidbar sind.
  - Prüfen, ob ein dunkler Modus (dunkle Fläche, helle Schrift) bei Blendung besser ist; falls ja, eigenes ADR.
