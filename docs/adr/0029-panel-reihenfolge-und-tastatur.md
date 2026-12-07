# 0029: Panel mit Notfall oben und Startseite unten, verkürzt auf der Tastatur

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW
- **Ersetzt:** die Reihenfolge der Panel-Buttons aus ADR 0013 und, nur für die Tastatur, „immer ganz sichtbar“ aus
  ADR 0027

## Kontext

Seit ADR 0028 gibt es eine Tastatur für Freitext. Neben dem festen Panel (240 dp, ADR 0027) bleiben für zehn Tasten pro
Reihe nur etwa 90 dp Breite. Das Panel ganz auszublenden kommt nicht in Frage, weil der Notfall immer erreichbar sein
muss. Bisher lautete die Reihenfolge Startseite, Verlauf, Klingel, Notfall, Ja, Nein, der Notfall lag also mitten
zwischen zwei Nachbarn.

Das Tablet liegt auf dem Tisch, die Hände ruhen am ehesten an der unteren Kante. Mit Auslösung beim Berühren
(ADR 0012) trifft man dort leichter etwas aus Versehen.

## Betrachtete Optionen

1. **Panel auf der Tastatur schmaler, nur Symbole:** Alle Reihen werden etwas breiter, aber Notfall und Startseite
   werden kleiner und verlieren ihre Beschriftung.
2. **Notfall unten, Startseite oben, auf der Tastatur nur diese beiden:** Die Buchstabenreihen laufen dazwischen über
   die ganze Breite. Der Notfall läge aber an der Kante, an der die Hände ruhen.
3. **Notfall oben, Startseite unten, auf der Tastatur nur diese beiden:** wie Option 2, aber ein versehentlicher
   Tipp an der unteren Kante führt nur zur Startseite.

## Entscheidung

Wir nutzen **Option 3**.

- **Reihenfolge des Panels** von oben nach unten: Notfall, Klingel, Verlauf, Ja, Nein, Startseite. Klingel und
  Notfall stehen zusammen, weil beide jemanden rufen.
- Zwischen „Nochmal sagen“ in der Kopfleiste und dem Notfall liegt ein etwas größerer Abstand, damit ein Fehltipp
  beim häufig genutzten „Nochmal sagen“ nicht den Alarm auslöst.
- **Auf der Tastatur** bleiben nur Notfall (oben links, neben den Wortvorschlägen) und Startseite (unten links, neben
  Wort löschen, Leertaste und Sprechen), an derselben Stelle wie sonst. Die drei Buchstabenreihen gehen über die
  ganze Breite, die Tasten werden dadurch etwa ein Drittel breiter (rund 120 statt 90 dp).
- Klingel, Verlauf, Ja und Nein fehlen auf der Tastatur. Über „Startseite“ sind sie mit einem Tipp erreichbar, ein
  angefangener Text bleibt dabei als Entwurf erhalten (ADR 0028).

## Konsequenzen

- Positiv: Breitere Buchstabentasten. Notfall und Startseite stehen in beiden Ansichten am selben Platz. Ein Fehltipp
  an der unteren Kante ist harmlos, die häufig genutzte Startseite liegt nah an der Hand.
- Negativ / in Kauf genommen: Der Notfall liegt weiter von der Hand entfernt. Ja und Nein brauchen auf der Tastatur
  einen Tipp mehr.
- Folgearbeiten: Im Prototyp prüfen, ob die Person den Notfall oben sicher erreicht und ob der Abstand zu „Nochmal
  sagen“ genügt.
