# 0031: „Standardinhalt wiederherstellen“ behält die Personen

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW, Claude

## Kontext

Der Standardinhalt wird überarbeitet und mit einer neuen App-Version ausgeliefert. Auf einem Gerät, das schon läuft,
kommt er nur über „Standardinhalt wiederherstellen“ an, denn der gespeicherte Stand wird nie automatisch ersetzt
([ADR 0011](0011-persistenz-dateibasiert.md), [ADR 0030](0030-inhaltsstand-je-sprache.md)). Bisher ersetzte das
Wiederherstellen Kacheln **und** Personen. Die Personen mit Namen, Fotos und Fällen sind aber die aufwendigste
Anpassung ([ADR 0016](0016-personen-und-platzhalter.md)) und hängen nicht an einzelnen Kacheln: Der Standardinhalt
verweist nur über Platzhalter auf sie.

## Betrachtete Optionen

1. **Alles ersetzen wie bisher:** einfach, aber nach jeder Überarbeitung des Standards müssen alle Personen neu
   angelegt werden, oder man baut sie per Export und Import von Hand um.
2. **Kacheln zusammenführen** (neue Standardkacheln übernehmen, eigene Änderungen behalten): schwer verständlich und
   fehleranfällig, weil sich Struktur und Kennungen des Standards ändern können.
3. **Kacheln ersetzen, Personen behalten.**

## Entscheidung

Wir nutzen **Option 3**.

- „Standardinhalt wiederherstellen“ in den Optionen ersetzt den Kachelbaum der aktuellen Sprache durch den
  mitgelieferten Standard. Eigene Änderungen an Kacheln gehen dabei verloren.
- Die **Personen bleiben** unverändert erhalten: Namen, Fälle, Mensch oder Tier, Reihenfolge und Fotos. Die Fotos
  werden aus dem bisherigen Stand in den neuen kopiert, bevor der Stand atomar ausgetauscht wird.
- Ist der bisherige Stand unlesbar, gelten die Personen des Standards.
- Die Sprachwahl beim Erststart spielt weiterhin den vollständigen Standard ein, Personen eingeschlossen.
- Der Bestätigungsdialog nennt, was ersetzt wird und was bleibt.

## Konsequenzen

- Positiv: Ein überarbeiteter Standardinhalt lässt sich mit einem Knopfdruck übernehmen, ohne die Personen neu
  anzulegen.
- Negativ / in Kauf genommen: Wer auch die Personen des Standards zurückhaben möchte, legt sie von Hand an oder
  importiert ein Paket. Eigene Kacheln müssen vorher exportiert und danach von Hand wieder eingefügt werden.
