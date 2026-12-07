# 0026: Blätterleisten oben und unten mit Vorschau

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW
- **Ersetzt:** den Abschnitt „Blättern“ in ADR 0012 und die Blätter-Buttons rechts in ADR 0013
- **Änderung (2026-12-07):** Die Vorschau ist grau und blendet zum Bildschirmrand hin aus (Verlauf). Der Blätter-Button hat
  die Farbe des Themas, auf der Startseite neutral. So lenken bunte Motive nicht vom Pfeil ab.
  Die Leiste hat keinen eigenen Rahmen mehr: Die Vorschau liegt auf dem Hintergrund und läuft zum Bildschirmrand hin
  ganz aus. Der Blätter-Button ist eine farbige Pille mit Pfeil. Die Seitenanzeige „2 / 3“ wird zu senkrechten
  Seitenpunkten am rechten Rand neben den Kacheln (ab 13 Seiten Seite und Seitenzahl übereinander). Getippt werden
  darf weiterhin auf die ganze Leiste.

## Kontext

Im ersten Aufbau (ADR 0013) stehen die Blätter-Buttons ▲ ▼ in einer Spalte rechts neben den Kacheln. Im Prototyp
zeigten sich zwei Schwächen:

- Bei 4 × 2 Kacheln bleibt unter dem Raster fast eine ganze Kachelreihe leer (rund 220 dp von 680 dp).
  Eine dritte Reihe wären aber zu viele Kacheln pro Seite.
- Dass es weitere Kacheln gibt, sieht man nur an der Seitenanzeige („2 / 3“) und an den Pfeilen. Das ist nicht
  eindeutig genug.

## Betrachtete Optionen

1. **Größere Kacheln (3 × 2) und Blättern rechts:** füllt den Platz, die Kacheln werden deutlich größer.
   Dafür passen nur 6 Kacheln auf eine Seite, und man muss mehr blättern.
2. **Blätterleisten oben und unten statt rechts:** Die rechte Spalte wird frei, die Leisten sind sehr große Ziele
   über die ganze Breite, und „hoch“ ist oben, „runter“ unten.
3. **Wie Option 2, die Leisten zeigen dazu angeschnitten die Nachbarreihe:** Die Leiste unten zeigt blass die
   obere Hälfte der nächsten Kachelreihe, die Leiste oben die untere Hälfte der vorigen.

## Entscheidung

Wir nutzen **Option 3**.

- Über und unter dem Kachelraster liegt je eine Blätterleiste, so breit wie das Raster. Ein Tippen irgendwo auf die
  Leiste blättert, mit derselben Auslösung beim Berühren und Sperrzeit wie alle Buttons (ADR 0012).
- In der Leiste liegt angeschnitten und blass die Nachbarreihe: unten die erste Reihe der nächsten Seite, oben die
  letzte Reihe der vorigen. Darüber steht ein großer Pfeil. Die angedeuteten Kacheln sind **kein eigenes Ziel**,
  sie lösen nie eine Aussage aus.
- Geblättert wird **seitenweise**, ohne Einstellung. Bei Bedarf ändern wir das später.
- **Am Rand** bleibt die jeweilige Leiste leer (kein Pfeil, keine Vorschau) und reagiert nicht. Die Kacheln bleiben
  immer an derselben Stelle, auch wenn es nur eine Seite gibt.
- Die Seitenanzeige („2 / 3“) steht klein am rechten Ende der unteren Leiste, nur wenn es mehrere Seiten gibt.
- Die Leisten sind mindestens etwa 1,3 cm hoch (80 dp). Was nach dem Raster an Höhe übrig bleibt, bekommen sie
  zusätzlich. Die Zeilenzahl ergibt sich aus der Spaltenzahl (Einstellung Kachelgröße). Passt eine Zeile fast, wird
  sie genommen und die Kacheln werden etwas kleiner. Höhe und Deckkraft der Vorschau sind zentrale Konstanten.
- Der Verlauf blättert mit denselben Leisten, ohne Vorschau.

## Konsequenzen

- Positiv: Der Platz wird besser genutzt, die Kacheln werden bei 4 × 2 etwas größer (rund 242 statt 224 dp).
  Dass es weitergeht, sieht man am angeschnittenen Inhalt. Die Blätterziele sind größer als vorher.
- Negativ / in Kauf genommen: Blättern liegt nicht mehr auf der rechten Seite neben „Zurück“. Wer auf die
  angedeutete Kachel tippt, blättert erst und muss die Kachel dann noch einmal antippen. Danach steht sie aber
  in der obersten Reihe.
- Folgearbeiten: Leistenhöhe, Deckkraft der Vorschau und die Schrittweite (Seite oder Reihe) auf dem Tablet mit der
  Person prüfen.
