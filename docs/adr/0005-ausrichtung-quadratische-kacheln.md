# 0005: Quadratische Kacheln, Ausrichtung als Einstellung

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Das Tablet liegt im Alltag auf dem Tisch. Ob Hoch- oder Querformat besser passt, ist vorab nicht sicher.
Eine automatische Drehung würde das Layout unerwartet ändern, und das motorische Gedächtnis für Kachelpositionen ginge verloren.

## Betrachtete Optionen

1. **Feste Ausrichtung im Code:** einfach, aber nicht ohne Neubau änderbar.
2. **Automatische Drehung per Sensor:** unerwünscht, siehe Kontext.
3. **Quadratische Kacheln, Ausrichtung als manuelle Einstellung:** Die Oberfläche ist ein Raster aus quadratischen Kacheln.
   Beim Wechsel werden nur Zeilen und Spalten sowie die Anordnung der Zonen angepasst.

## Entscheidung

Wir nutzen **quadratische Kacheln** und machen die **Ausrichtung zu einer manuellen Einstellung im Admin-Modus**
(Hoch- oder Querformat). Der Bildschirm dreht sich nicht automatisch.

- Kachelzahl pro Seite: etwa 6–8, abhängig vom Format (z. B. 4×2 quer, 2×4 hoch).
- Die Reihenfolge der Kacheln bleibt bei Ausrichtungswechsel gleich. Nur die Anordnung im Raster ändert sich.

## Konsequenzen

- Positiv: Ein Layout für beide Formate, einfache Tests am Desktop-Fenster in beiden Seitenverhältnissen.
- In Kauf genommen: Die Kachelpositionen ändern sich beim Wechsel. Der Wechsel sollte selten sein.
- Folgearbeiten: Das Verhältnis der Zonen (Kopfleiste, Schnellzugriff) zum Raster im Prototyp prüfen.
