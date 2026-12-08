# 0035: Neutrale Platzhalter statt Kürzel im Standardpaket

- **Status:** Akzeptiert
- **Datum:** 2026-12-08
- **Beteiligte:** AW

## Kontext

[ADR 0016](0016-personen-und-platzhalter.md) legt fest, dass das Standardpaket zwölf Platzhalter-Personen mit Kürzeln
mitbringt (zehn Menschen, zwei Tiere). Kürzel verraten nichts Konkretes, wirken aber wie echte Einträge. Mit der
geplanten Verteilung über App-Stores ([ADR 0034](0034-verteilung-ueber-app-stores.md)) bekommen auch fremde Menschen
den Standardinhalt. Für sie sind zwölf Kürzel ohne Bedeutung, und sie müssten sie erst einzeln löschen.

## Betrachtete Optionen

1. **Kürzel behalten:** Kein Aufwand, aber für alle außer dem ursprünglichen Umfeld bedeutungslos.
2. **Gar keine Personen:** Neutral, aber dann bleiben alle Stellen mit Platzhaltern unsichtbar
   (ADR 0016), und man sieht nicht, wofür die Personenliste gut ist.
3. **Zwei neutrale Platzhalter, ein Mensch und ein Tier:** `person1` und `animal1`.

## Entscheidung

Wir entscheiden uns für **Option 3**. Das Standardpaket enthält in beiden Sprachen genau zwei Einträge:

```yaml
people:
  - id: person1
    name: person1
    emoji: "👤"
  - id: animal1
    name: animal1
    animal: true
    emoji: "🐾"
```

Damit sind alle Stellen mit `{name}`, `{dative}` und `{accusative}` sichtbar, auch die nur für Menschen
(`only: humans`) und nur für Tiere (`only: animals`). Wer die App einrichtet, benennt die beiden Einträge um oder
löscht sie. Dieses ADR ersetzt den Abschnitt zu den zwölf Kürzeln in ADR 0016, alles andere dort gilt weiter.

## Konsequenzen

- Positiv: Der Standardinhalt enthält keine Spur eines konkreten Umfelds mehr und ist für alle gleich brauchbar.
- Neutral: Vorhandene Installationen behalten ihre Personen, denn Wiederherstellen und Neuladen des Standards lassen
  die Personen unverändert ([ADR 0031](0031-wiederherstellen-behaelt-personen.md),
  [ADR 0032](0032-eigene-aenderungen-beim-neuladen.md)). Nur ein Erststart oder eine Neuinstallation zeigt die neuen
  Platzhalter.
- Folgearbeiten: [`docs/standardinhalt.md`](../standardinhalt.md), Abschnitt 5.12, ist angepasst.
