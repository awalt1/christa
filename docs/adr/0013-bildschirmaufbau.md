# 0013: Bildschirmaufbau im Querformat

- **Status:** Akzeptiert (Blättern rechts ersetzt durch [0026](0026-blaetterleisten-mit-vorschau.md), Einklappen des Panels ersetzt durch [0027](0027-panel-immer-sichtbar.md))
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Das Zielgerät hat ein 10,1"-Display (1920×1200 px, grob 21,7 × 13,6 cm). Auf dem Bildschirm müssen etwa 6–8 große,
quadratische Kacheln (ADR 0005) Platz finden, dazu Satzanzeige, Navigation, Blättern und die festen Funktionen
(Klingel, Notfall, Ja, Nein, Verlauf). Alles soll groß genug zum Treffen sein, ohne dass die Kacheln zu klein werden.

## Betrachtete Optionen

1. **Schnellzugriff dauerhaft sichtbar:** immer erreichbar, kostet aber ständig Platz.
2. **Schnellzugriff ein- und ausklappbar, Zustand bleibt gespeichert:** spart Platz, ausgeklappt voll nutzbar.
3. **Alles in der Kopfleiste:** Die Buttons würden zu klein.

## Entscheidung

Wir nutzen **Option 2**. Der Bildschirm hat drei Zonen:

```
┌──────────────────────────────────────────────────────────────┐
│  🔁 │      „Ich möchte etwas trinken …“      │  ◀  │      ⚙  │  Kopfleiste
├──────────┬───────────────────────────────────┬───────────────┤
│ 🏠 Start │  [Kachel] [Kachel] [Kachel] [Kachel]│       ▲       │
│ 🕘 Verlauf│  [Kachel] [Kachel] [Kachel] [Kachel]│     2 / 3     │
│ 🔔 Klingel│                                   │       ▼       │
│ 🚨 Notfall│                                   │               │
│ Ja / Nein│                                    │               │
└──────────┴───────────────────────────────────┴───────────────┘
  Panel links (ein-/ausklappbar)   Kachelfläche      Blättern rechts
```

**Kopfleiste** (etwa 2,5–3 cm hoch, immer sichtbar)

- Mitte: Satzanzeige mit dem meisten Platz.
- Links vom Satz: **Nochmal sagen**.
- Rechts vom Satz: **Zurück** (eine Ebene nach oben).
- Ganz rechts oben: **Optionen** (Zahnrad), klein mit kleiner Klickfläche, da nur Bezugspersonen sie bedienen
  (Schutz siehe ADR 0012). „Nochmal sagen“ und „Zurück“ haben Klickflächen, die deutlich größer sind als ihre Symbole.

**Linkes Panel** (etwa 3 cm breit, unter der Kopfleiste)

- Von oben nach unten: **Startseite**, **Verlauf**, **Klingel**, **Notfall**, **Ja**, **Nein**.
  Der Button „Moment“ entfällt vorerst.
- Das Panel lässt sich über einen Griff am Rand ein- und ausklappen. Der Zustand bleibt gespeichert.
  Eingeklappt bleibt nur ein schmaler Streifen (etwa 0,8 cm).
- Standard beim ersten Start: ausgeklappt.
- Die Buttons sind **fest in der App**, nicht in der YAML (ADR 0009).
- Der **Verlauf** öffnet die Liste der zuletzt gesprochenen Sätze. Länge, Speicherung und Datenschutz
  regelt ADR 0011.

**Kachelfläche und Blättern**

- Quadratische Kacheln im festen Raster, Reihenfolge von oben links nach unten rechts (ADR 0009).
  Zeilen und Spalten ergeben sich aus der Kachelgröße, die einstellbar ist.
- Rechts die Blätter-Buttons ▲ ▼ mit Seitenanzeige (ADR 0012).

**Platzbudget** (grobe Schätzung ohne Abstände, bei ausgeblendeten Systemleisten)

| Raster | Panel | Kachelkante | Höhe der Kacheln | Rest für Kopfleiste |
|---|---|---|---|---|
| 4×2 | eingeklappt | ~4,7 cm | ~9,4 cm | ~4,2 cm |
| 4×2 | ausgeklappt | ~4,2 cm | ~8,4 cm | ~5,2 cm |
| 3×2 | ausgeklappt | ~5,6 cm | ~11,1 cm | ~2,5 cm |

Bei quadratischen Kacheln im Querformat begrenzt die Breite die Kachelgröße. Dadurch bleibt Höhe für eine
Kopfleiste, deren Buttons nicht winzig sind.

## Konsequenzen

- Positiv: Kachelfläche und Satzanzeige bekommen den meisten Platz, die festen Funktionen sind gebündelt.
  Die Zielperson nutzt mit der rechten Hand Blättern und „Zurück“ auf derselben Seite.
- Negativ / in Kauf genommen: **Ist das Panel eingeklappt, sind Startseite, Notfall, Klingel, Ja und Nein nicht
  direkt erreichbar.** Gemildert wird das durch den gespeicherten Zustand, den ausgeklappten Standard,
  „Zurück“ in der Kopfleiste und die automatische Rückkehr zur Startseite nach einem gesprochenen Satz.
- Folgearbeiten:
  - Maße im Prototyp auf dem Tablet prüfen (Kopfleistenhöhe, Panelbreite, Kachelgröße).
  - Prüfen, ob der eingeklappte Streifen Startseite und Notfall als kleine Symbole zeigen sollte.
  - Falls die Zielperson links bedient: Spiegelung als Einstellung in den Optionen prüfen.
  - Farben, Kontraste, Schriftgrößen und Blendwirkung festlegen (eigenes ADR nach dem Prototyp).
