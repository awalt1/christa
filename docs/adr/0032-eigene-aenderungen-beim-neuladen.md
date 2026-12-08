# 0032: Eigene Änderungen beim Neuladen des Standardinhalts übernehmen

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-08
- **Beteiligte:** AW, Claude

## Kontext

Der Standardinhalt wird laufend verbessert und mit neuen App-Versionen ausgeliefert. Auf einem laufenden Gerät kommt
er nur über das Neuladen in den Optionen an ([ADR 0031](0031-wiederherstellen-behaelt-personen.md)). Bisher gingen
dabei alle eigenen Änderungen an Kacheln verloren: neue Kacheln, Umbenennungen, Bilder, Löschungen, Reihenfolge.
ADR 0031 hatte das Zusammenführen als „schwer verständlich und fehleranfällig“ verworfen. Weil jede Kachel eine feste
`id` hat, die beim Bearbeiten erhalten bleibt, lässt es sich aber verlässlich lösen.

## Betrachtete Optionen

1. **Änderungsprotokoll:** jede Bearbeitung im Editor mitschreiben und danach wieder abspielen. Damit sind Änderungen
   per Import oder YAML nicht erfasst, und Protokoll und Stand können auseinanderlaufen.
2. **Abgleich mit drei Ständen:** Zusätzlich wird der Standard aufgehoben, aus dem der eigene Stand entstanden ist. Die
   eigenen Änderungen sind der Unterschied zwischen diesem Ausgangsstand und dem eigenen Stand. Sie werden auf den neuen
   Standard angewendet.

## Entscheidung

Wir nutzen **Option 2**.

- Jeder Inhaltsstand hat einen **Ausgangsstand** `base.yaml` im Inhaltsordner. Er ist eine unveränderte Kopie des
  eingespielten Standards. Weil er im Inhaltsordner liegt, gibt es ihn **je Sprache** (ADR 0030).
- Abgleich über die Kachel-`id`:
  - Eigene neue Kacheln samt Unterbaum kommen an ihren bisherigen Platz, hinter ihren bisherigen Vorgänger.
  - Geänderte Felder (Beschriftung, Sprachausgabe, Motiv, Farbe, `only`) überschreiben nur diese Felder im neuen
    Standard. Ändern beide dasselbe Feld, gewinnt die eigene Änderung.
  - **Umbenennen** ist eine Bearbeitung derselben Kachel, kein Neuanlegen. Ein hinzugefügtes **Bild** ist eine
    Änderung des Motivs. Die Bilddatei wird mitkopiert.
  - Verschobene Kacheln werden verschoben, selbst gelöschte bleiben gelöscht. Eine geänderte Reihenfolge wird auf die
    gemeinsamen Geschwister übertragen, neue Standardkacheln behalten ihren Platz.
  - Verwendet der neue Standard die id einer eigenen neuen Kachel, bekommt die eigene Kachel eine neue id.
- Was keinen Platz findet, wird **geparkt** statt verworfen. Das betrifft eine eigene Kachel, deren Elternteil entfallen
  ist, und eine geänderte Kachel, die der Standard entfernt hat. Geparkt wird nur eigene Arbeit, der bisherige Pfad
  steht zur Orientierung dabei. Die Einträge liegen in `pending.yaml` im Inhaltsordner und erscheinen im Kachel-Editor,
  wo man sie einsortieren oder verwerfen kann.
- **Prüfung vor dem Speichern:** Alle ids sind eindeutig, Baum und geparkte Einträge werden unverändert wieder
  eingelesen, und jede eigene neue oder geänderte Kachel steht mit ihren eigenen Werten im Baum oder bei den geparkten
  Einträgen. Schlägt die Prüfung fehl, wird nichts geändert.
- **Sicherung:** Vor jedem Neuladen wird der bisherige Stand samt Bildern nach `previous/` im Inhaltsordner gelegt
  (eine Stufe, je Sprache). Man kann ihn in den Optionen zurückholen. Dabei tauschen Sicherung und aktueller Stand die
  Plätze, der Schritt lässt sich also rückgängig machen.
- **Export und Import** nehmen `base.yaml` und `pending.yaml` mit (beide optional), aber nicht die Sicherung. Ein Import
  ersetzt den Stand weiterhin ohne neue Sicherung (ADR 0006), eine vorhandene Sicherung bleibt erhalten.
- **Kein Altbestand:** Fehlt `base.yaml` (Stand von vor diesem ADR, altes Paket, unlesbare Datei), sind keine eigenen
  Änderungen bekannt. Das Neuladen ersetzt den Kachelbaum dann einmal vollständig wie bisher, die Personen bleiben. Der
  aktuelle Standard wird nie stillschweigend als Ausgangsstand angenommen, ein alter Baum sähe sonst aus, als wären alle
  neuen Kacheln gelöscht.
- Wahlweise lässt sich weiterhin „alles zurücksetzen“: Kachelbaum wie im Standard, Geparktes wird verworfen.
- Im Kachel-Editor sind Kacheln gekennzeichnet, die vom Ausgangsstand abweichen („eigene“, „geändert“).

Ersetzt in ADR 0031 die Regel „Eigene Änderungen an Kacheln gehen dabei verloren“. Der Rest von ADR 0031 gilt weiter.

## Konsequenzen

- Positiv: Ein überarbeiteter Standard lässt sich übernehmen, ohne eigene Anpassungen zu verlieren. Was sich nicht
  zuordnen lässt, bleibt erhalten, und der Stand vor dem Neuladen lässt sich zurückholen.
- Pflege des Standards: **ids stabil halten**, auch wenn sich Beschriftungen ändern. Ändert sich eine id, gilt die
  Kachel als entfernt und neu. Eigene Änderungen daran werden dann geparkt.
- Negativ / in Kauf genommen: Pro Sprache liegt eine Kopie des Standards (rund 1 MB) und eine Sicherung im App-Speicher.
