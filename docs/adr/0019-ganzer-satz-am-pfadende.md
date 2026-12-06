# 0019: Am Pfadende wird der ganze Satz gesprochen

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Nach [ADR 0012](0012-bedienung-und-sprachausgabe.md) werden Teilschritte gesprochen: Beim Antippen einer Kachel
spricht die App ihren Baustein. Offen blieb als Folgearbeit, was beim letzten Klick eines Pfads gesprochen wird.
Beispiel: *Essen & Trinken* → „Kaffee“ → „mit Milch“.

## Betrachtete Optionen

1. **Ganzer Satz statt des letzten Bausteins:** „Kaffee“ … „Kaffee mit Milch, bitte.“
2. **Nur der letzte Baustein:** „Kaffee“ … „mit Milch, bitte.“ Am kürzesten, aber wer den Anfang verpasst, hört nur
   ein Bruchstück. Lange Pfade klingen abgehackt.
3. **Letzter Baustein, danach der ganze Satz:** „Kaffee“ … „mit Milch, bitte.“ … „Kaffee mit Milch, bitte.“
   Am gründlichsten, wirkt aber geschwätzig und langsam.

## Entscheidung

Wir nutzen **Option 1**.

- Kacheln mit Unterkacheln sprechen beim Antippen ihren `text` (Teilschritt), Themenkacheln (`speak: false`,
  [ADR 0015](0015-kacheln-ohne-sprachausgabe.md)) sprechen nichts.
- Am Ende des Pfads spricht die App **den ganzen Satz** statt des letzten Bausteins. Er ist identisch mit dem Satz in
  der Kopfleiste, im Verlauf und bei „Nochmal sagen“.
- Mit `sentence` wird nur dieser Satz gesprochen (ADR 0015).
- Sind die Teilschritte abgeschaltet, wird wie bisher nur der ganze Satz am Ende gesprochen. Für das Pfadende ändert
  die Einstellung also nichts.

## Konsequenzen

- Positiv: Das Gegenüber hört die Botschaft immer einmal vollständig am Stück. Gesprochenes und Angezeigtes stimmen
  überein.
- Negativ / in Kauf genommen: Der Anfang des Satzes ist zweimal zu hören, das kostet etwa eine Sekunde.
- Folgearbeiten: keine. Die Folgearbeit aus ADR 0012 ist damit erledigt.
