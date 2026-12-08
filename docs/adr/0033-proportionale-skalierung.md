# 0033: Proportionale Skalierung auf andere Bildschirmgrößen

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-08
- **Beteiligte:** AW, Claude

## Kontext

Alle Maße der Oberfläche (Kopfleiste, Panel, Blätterleisten, Symbole, Schriften) sind feste dp-Werte, ausgelegt auf
das Zieltablet im Querformat: 1920 × 1200 Pixel bei 240 dpi, also 1280 × 800 dp. Nur das Kachelraster passt sich an
den Platz an. Auf kleineren Geräten fressen die festen Leisten den Platz der Kacheln, auf einem Handy im Querformat
bleibt für Kacheln fast nichts übrig.

Die App soll auch auf größeren und kleineren Tablets laufen. Handys sind für den Alltag nicht passend, sollen aber
zum Ausprobieren taugen, etwa bevor jemand ein Tablet anschafft. Oberste Bedingung: Die Darstellung auf dem
Zieltablet darf sich nicht verändern.

## Betrachtete Optionen

1. **Proportional skalieren:** Die ganze Oberfläche wird so dargestellt, als hätte das Gerät 1280 × 800 dp. Dazu
   wird die Dichte (`LocalDensity`) an einer Stelle mit einem Faktor versehen.
   - Vorteile: eine einzige Stelle im Code, kein Umbau der Maße. Die Oberfläche sieht überall aus wie auf dem
     Zieltablet. Dort ist der Faktor genau 1, es ändert sich nichts.
   - Nachteile: Auf kleinen Geräten werden auch Panel, Kopfleiste und Notfall-Button körperlich kleiner. Die
     Kacheln lassen sich über die Spaltenzahl ausgleichen, die Leisten nicht.
2. **Gestufte Maße je Bildschirmklasse:** `Look` wird zu einem aus der Fenstergröße berechneten Objekt, kleine
   Geräte bekommen ein schlankeres Panel nur mit Symbolen, niedrigere Leisten und eine Mindestgröße für Kacheln.
   - Vorteile: Bedienelemente behalten auf kleinen Geräten ihre körperliche Größe.
   - Nachteile: rund 190 Maßangaben umstellen, mehrere Layouts pflegen und prüfen, mehr Risiko für das Zieltablet.

## Entscheidung

Wir entscheiden uns für **Option 1, proportionale Skalierung**, weil sie mit minimalem Eingriff alle
Tablet-Größen abdeckt und das Zieltablet nachweislich unverändert lässt. Für Handys genügt sie als Probebetrieb.

- Der Faktor ist `min(Breite / 1280 dp, Höhe / 800 dp)`. Die Oberfläche passt damit immer ganz hinein, bei
  abweichendem Seitenverhältnis bekommen Kachelraster und Blätterleisten den zusätzlichen Platz.
- Abweichungen unter 1 % gelten als Bezugsgröße (Faktor genau 1), damit Pixelrundung nichts verändert.
- Die Skalierung gilt für die ganze App, auch für die Optionen und die Sprachwahl.
- Die Schriftgröße des Systems (`fontScale`) bleibt unberührt.

## Konsequenzen

- Positiv: Ein 7"-Tablet zeigt dasselbe Bild wie das Zieltablet, nur etwa ein Viertel kleiner. Größere Tablets
  zeigen alles größer. Auf einem Handy ist die App vollständig bedienbar, wenn auch klein. Eine geänderte
  „Anzeigegröße“ in den Android-Einstellungen verändert das Layout nicht mehr.
- Negativ / in Kauf genommen: Auf Handys sind Panel und Notfall-Button für die eigentliche Nutzung zu klein.
- Folgearbeiten: Ein Test sichert ab, dass der Faktor auf dem Zieltablet genau 1 ist. Werden Handys einmal
  ernsthaft gebraucht, kann ab einem kleinen Faktor eine kompakte Stufe (Option 2) ergänzt werden, ohne diese
  Entscheidung umzuwerfen. Das Hochformat ([ADR 0005](0005-ausrichtung-quadratische-kacheln.md)) braucht eine
  eigene Bezugsfläche.
