# 0028: Freitext über die Kachel „anderes…“ mit großer Tastatur und Wortvorschlägen

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-07
- **Beteiligte:** AW

## Kontext

Der Inhalt deckt viele Aussagen ab, aber nie alle. Es fehlt ein Name, ein Ort, ein Gegenstand, oder die Person will
einen ganz eigenen Satz sagen. Bisher war eine Buchstabentafel bewusst zurückgestellt. Die Person konnte früher eine
Handy-Tastatur bedienen, Lesen und Schreiben sind also vermutlich möglich. Kleine Tasten sind aber nicht mehr treffbar.

Rahmen: Bedienung per Touch-Down mit Sperrzeit, große Buttons statt Wischen (ADR 0012), festes Panel links
(ADR 0027), Sätze aus Satzbausteinen entlang eines Pfads (ADR 0004), vollständig offline, GPL-3.0 (ADR 0002).
Im Querformat bleiben neben Panel (240 dp) und Kopfleiste (108 dp) etwa 1040 × 690 dp für eine Eingabe.

## Betrachtete Optionen

1. **Vollständige QWERTZ-Tastatur mit großen Tasten, Autovervollständigung und Vorschlag fürs nächste Wort.**
   - Vorteile: vertrautes Layout vom Handy, ein Tipp pro Buchstabe, eindeutig. Bei 10 Tasten pro Reihe sind die
     Tasten gut 100 dp breit (etwa 2,5 cm), rund viermal so breit wie auf dem Handy.
   - Nachteile: Tasten deutlich kleiner als Kacheln. Ob sie treffbar sind, zeigt erst der Test.
2. **Mehrdeutige Tastatur mit 8 Tasten (wie T9):** sehr große Tasten, ein Tipp pro Buchstabe.
   - Nachteile: neues Bedienkonzept, hängt vollständig am Wörterbuch, unbekannte Wörter brauchen einen Zusatzmodus.
3. **Zweistufige Buchstabentafel** (erst Gruppe, dann Buchstabe): sehr große Tasten, aber zwei Tipps pro Buchstabe.
4. **Kreismenü:** braucht meist Wischen oder Ziehen, passt nicht zu ADR 0012, schlechtere Flächennutzung.

Für den Einstieg in den Freitext wurden ein Button im Panel, ein Symbol in der Kopfleiste, eine Kachel nur auf der
Startseite und eine Kachel auf jeder Ebene betrachtet.

## Entscheidung

Wir nutzen **Option 1**. Bewährt sich die Tastatur im Test nicht, bleibt Option 2 als Ausweichlösung.

### Einstieg: die Kachel „anderes…“

- Die App fügt auf **jeder Ebene** als **allerletzte Kachel** eine Kachel „anderes…“ (englisch „other…“) ein,
  Motiv ⌨️. Sie steht nicht in der YAML und gehört nicht zum Inhalt, ähnlich dem automatischen „…“ aus ADR 0018.
- Hat eine Ebene mehrere Seiten, steht sie nur auf der **letzten Seite**, ganz am Ende.
- Auf der **Startseite** öffnet sie die Tastatur mit leerem Text.
- Auf tieferen Ebenen steht der **bisherige Pfadsatz** schon in der Tastatur (z. B. „Ich möchte “), mit gesetzter
  Person bei Personenseiten (ADR 0016) und unter Beachtung von `sentence` (ADR 0015). Stehen nur Themenkacheln
  (`speak: false`) im Pfad, bleibt der Text leer. Der vorbelegte Text lässt sich wie getippter Text löschen.
- Eine Einstellung schaltet „anderes…“ für alle Ebenen ab.

### Tastatur

- QWERTZ in drei Buchstabenreihen, darunter eine Reihe mit Leertaste, Löschen und Sprechen, darüber eine Reihe mit
  Wortvorschlägen. Kein Ü/Ö/Ä/ß in den Hauptreihen, sondern über die Vorschläge und eine eigene Umlaut-Taste.
- Keine Umschalttaste: Großschreibung von Satzanfang und Substantiven übernimmt das Wörterbuch.
- Satzzeichen nur „?“ (für die Betonung der Sprachausgabe), ein Punkt wird beim Sprechen ergänzt. Ziffern vorerst nicht.
- Löschen: ein Button für das letzte Zeichen und einer für das letzte Wort. Kein Gedrückthalten.
- Bearbeitet wird nur am Ende, es gibt keinen Cursor zum Verschieben.
- Auslösung wie bei Kacheln per Touch-Down, aber mit **eigener, kürzerer Sperrzeit** als Einstellung, damit
  Doppelbuchstaben („Bett“, „Kaffee“) möglich sind. Tastengröße als zentrale Konstante.
- Das Panel bleibt sichtbar (ADR 0027).

### Wortvorschläge

- 3–4 Vorschläge, ein Tipp übernimmt das Wort samt Leerzeichen. Ohne angefangenes Wort zeigt die Reihe Vorschläge
  für das **nächste Wort**.
- Nach jeder Änderung sind die Vorschläge kurz gesperrt, damit kein gerade nachgerutschtes Wort ausgelöst wird.
  Es wird nie automatisch ersetzt, gesprochen wird nur, was gewählt oder getippt wurde.
- Quellen, gemischt nach Gewicht:
  1. eine allgemeine deutsche **Häufigkeitsliste** als Asset. Eine Quelle mit Namensnennung (CC BY, CC BY-SA) ist
     zulässig. Die Wahl und Lizenzprüfung erfolgt bei der Umsetzung, Nennung wie bei OpenMoji (ADR 0008).
  2. die Wörter aus dem aktuellen Inhalt und die Namen aus `people`, mit Vorrang
  3. **Wortpaare** für das nächste Wort aus dem Inhalt (dem Standardinhalt bzw. der importierten `content.yaml`)
  4. was die Person selbst **gesprochen** hat (Wörter und Wortpaare)
- Gelernt wird nur aus gesprochenen Sätzen, damit Tippfehler nicht in den Wortschatz gelangen. Das Gelernte liegt als
  YAML im privaten App-Speicher (ADR 0011), bleibt **auf dem Gerät** und ist nicht Teil des Exports. Im Admin-Modus
  lässt es sich zurücksetzen.
- Englisch bekommt eine eigene Häufigkeitsliste, darf aber später folgen. Deutsch hat Vorrang (ADR 0025).

### Sprechen und danach

- Gesprochen wird über einen großen Sprechen-Button. Der Satz erscheint in der Kopfleiste und kommt in den Verlauf.
- Danach bleibt die Tastatur mit dem Text offen. Startseite oder Zurück beenden den Freitext.
- Ein angefangener Text geht beim Verlassen nicht verloren. Er bleibt als Entwurf erhalten, bis er gesprochen oder
  gelöscht wird, auch nach einem Tipp auf Notfall oder Klingel.

## Konsequenzen

- Positiv: Jede Aussage ist möglich, auch wenn der Inhalt sie nicht kennt. Der Einstieg ist überall an derselben
  Stelle. Der Pfadsatz spart Tipparbeit, die Vorschläge lernen mit.
- Negativ / in Kauf genommen: Jede Ebene bekommt eine Kachel mehr, auf manchen Ebenen entsteht dadurch eine zusätzliche
  Seite. Das APK wird um die Häufigkeitsliste größer. Die Tasten sind kleiner als Kacheln.
- Folgearbeiten:
  - Häufigkeitsliste auswählen, Lizenz prüfen, Größe begrenzen, Namensnennung ergänzen.
  - Im Prototyp prüfen: Treffsicherheit der Tasten, Sperrzeit der Tastatur, Sperre der Vorschläge.
  - Später denkbar: häufige Freitexte im Admin-Modus als Kachel übernehmen, Ziffernseite, Modus „Anfangsbuchstabe
    groß zeigen“ für das Gegenüber.
