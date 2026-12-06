# 0004: Sätze entstehen aus Satzbausteinen entlang eines Pfads

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Die Person soll in der Regel nach 2–3 Klicks eine vollständige Aussage erreichen. Das ist ein Richtwert:
In besonderen Fällen, zum Beispiel bei selten gebrauchten oder sehr speziellen Aussagen, dürfen es auch mehr Klicks
sein. Häufige Aussagen sollen aber immer schnell erreichbar bleiben. Ein Kachelbaum mit fertigen Sätzen
wird schnell sehr groß. Wortweises Zusammenklicken ist für die Zielperson zu mühsam.

## Betrachtete Optionen

1. **Nur vollständige Sätze:** jede Blattkachel ist ein fertiger Satz.
   - Vorteile: einfach, grammatisch immer korrekt. Nachteile: viele Kacheln, Wiederholungen („Ich möchte Wasser“, „Ich möchte Tee“ …).
2. **Satzbausteine entlang eines Pfads:** jede Ebene steuert eine Wortgruppe bei, der Pfad ergibt den Satz
   (z. B. „Ich möchte“ → „etwas trinken“ → „ein Glas Wasser“).
   - Vorteile: weniger Kacheln, passt in der Regel zu 2–3 Ebenen. Nachteile: Grammatik muss in den Bausteinen stimmen.
3. **Freies Wort-für-Wort-Bauen:** zu langsam, abgelehnt.

## Entscheidung

Wir nutzen **Satzbausteine entlang eines Pfads (Option 2)**.

- Ein Baustein ist eine **ganze Wortgruppe**, kein einzelnes Wort, damit Artikel und Fälle stimmen.
- Der aufgebaute Satz erscheint in der Kopfleiste. Gesprochen wird der vollständige Satz am Pfadende.
  Ob Zwischenschritte ebenfalls gesprochen werden, wird im Prototyp ausprobiert.
- Jede Kachel kann zusätzlich einen vollständigen Satz direkt auslösen, zum Beispiel Ja, Nein, Moment, Klingel.
- Eine **Buchstabentafel** für freie Sätze ist zunächst nicht Teil der App, bleibt aber als spätere Option offen.

## Konsequenzen

- Das Datenmodell enthält pro Kachel Text (Baustein), Bildreferenz und Kindkacheln, mit stabilen IDs und Schema-Version.
- Die Inhaltspflege muss Bausteine so formulieren, dass jede erreichbare Kombination ein sinnvoller Satz ist.
- Folgearbeiten: YAML-Schema in einem eigenen ADR festlegen.
