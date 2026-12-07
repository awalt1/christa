# 0028: Freitext über die Kachel „anderes…“ mit großer Tastatur und Wortvorschlägen

- **Status:** Akzeptiert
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
  1. eine allgemeine deutsche **Häufigkeitsliste** als Asset (siehe unten)
  2. die Wörter aus dem aktuellen Inhalt und die Namen aus `people`, mit Vorrang
  3. **Wortpaare** für das nächste Wort aus dem Inhalt (dem Standardinhalt bzw. der importierten `content.yaml`)
  4. was die Person selbst **gesprochen** hat (Wörter und Wortpaare)
- Englisch bekommt eine eigene Häufigkeitsliste aus denselben Quellen, darf aber später folgen. Deutsch hat Vorrang
  (ADR 0025).

### Häufigkeitsliste

Betrachtet wurden Häufigkeiten aus Untertiteln ([FrequencyWords](https://github.com/hermitdave/FrequencyWords),
OpenSubtitles 2018, CC BY-SA 4.0), die [Leipzig Corpora Collection](https://wortschatz.uni-leipzig.de/en/download)
(CC BY) und Hunspell-Wörterbücher (igerman98, GPL, aber ohne Häufigkeiten). Die Untertitel bilden **gesprochene
Alltagssprache** ab („ich“, „du“, „mir“ ganz oben), passen also am besten zur Unterstützten Kommunikation, sind aber
durchgehend kleingeschrieben. Die Leipzig-Korpora sind Schriftsprache (Nachrichten), kennen aber die richtige
Groß- und Kleinschreibung. Ein Test mit dem kleinen Leipzig-Korpus (100.000 Sätze) ergab schon für 4.733 der 5.000
häufigsten Untertitel-Wörter die Schreibung („Kaffee“, „Rollstuhl“, „Übelkeit“, aber „möchte“).

Wir kombinieren beide:

- **Häufigkeit und Reihenfolge** aus FrequencyWords 2018, Deutsch (`de_50k`).
- **Schreibung** aus dem Leipzig-Korpus `deu_news_2023_1M`: je Wort die häufigste Schreibweise. Wörter, die dort
  fehlen, fallen weg. Das filtert zugleich Untertitel-Rauschen (Tippfehler, Filmnamen).
- Ergebnis: eine Liste mit rund 30.000–40.000 Wörtern (etwa 0,5 MB) als Asset. Sie steht als abgeleitetes Werk unter
  **CC BY-SA 4.0** (mit GPL-3.0 vereinbar, wie OpenMoji in ADR 0008).
- Ein Skript in `tools/` erzeugt die Liste. Die Rohdaten kommen nicht ins Repository, nur das Ergebnis.
- Namensnennung für beide Quellen in der App (Lizenzen) und in der README, für Leipzig mit dem dort erbetenen Zitat
  (Goldhahn, Eckart, Quasthoff, LREC 2012).
- Es kommt keine Bibliothek hinzu, nur eine Datei (ADR 0023).

### Gelerntes

- Gelernt wird nur aus gesprochenen **Freitexten**, damit Tippfehler nicht in den Wortschatz gelangen.
- Das Gelernte liegt in `learned.yaml` im privaten App-Speicher (ADR 0011, Name nach ADR 0022) und enthält:
  - Wörter mit Anzahl und letzter Nutzung
  - Wortpaare mit Anzahl
  - die gesprochenen **Freitexte** mit Anzahl, erster und letzter Nutzung und dem **Pfad**, von dem aus „anderes…“
    geöffnet wurde. Der Pfad zeigt, auf welcher Ebene eine Kachel gefehlt hat.
  - Die Datei ist in der Größe begrenzt (z. B. die letzten 1.000 verschiedenen Freitexte), seltene alte Einträge
    fallen zuerst weg.
- **Exportierbar:** Im Admin-Modus speichert „Gelerntes exportieren“ die Datei an einen gewählten Ort, auf demselben
  Weg wie der Inhaltsexport (ADR 0006). Sie ist **nicht Teil des Inhaltspakets**, damit ein weitergegebenes Paket
  keine persönlichen Sätze enthält und ein Import das Gelernte nicht verändert. Zweck: Auswertung, um fehlende
  Kacheln zu erkennen und den Standardinhalt zu verbessern. Die Auswertung geschieht außerhalb des Repositorys
  (`/private/`), ins Repository fließen nur verallgemeinerte Kacheln.
- Im Admin-Modus lässt sich das Gelernte zurücksetzen.
- Das Schema hat eine eigene `schema`-Version, damit Auswertungen auch ältere Exporte lesen können.

### Sprechen und danach

- Gesprochen wird über einen großen Sprechen-Button. Der Satz erscheint in der Kopfleiste und kommt in den Verlauf.
- Danach bleibt die Tastatur mit dem Text offen. Startseite oder Zurück beenden den Freitext.
- Ein angefangener Text geht beim Verlassen nicht verloren. Er bleibt als Entwurf erhalten, bis er gesprochen oder
  gelöscht wird, auch nach einem Tipp auf Notfall oder Klingel.

## Konsequenzen

- Positiv: Jede Aussage ist möglich, auch wenn der Inhalt sie nicht kennt. Der Einstieg ist überall an derselben
  Stelle. Der Pfadsatz spart Tipparbeit, die Vorschläge lernen mit. Der Export des Gelernten zeigt, wo der Inhalt Lücken hat.
- Negativ / in Kauf genommen: Jede Ebene bekommt eine Kachel mehr, auf manchen Ebenen entsteht dadurch eine zusätzliche
  Seite. Das APK wird um die Häufigkeitsliste größer. Die Tasten sind kleiner als Kacheln. `learned.yaml` enthält
  persönliche Sätze. Anders als der Verlauf (ADR 0011) verlässt es auf Wunsch das Gerät, der Export muss also privat
  bleiben.
- Folgearbeiten:
  - Skript für die Häufigkeitsliste schreiben, Liste erzeugen, Namensnennung in App und README ergänzen.
  - Werkzeug oder Anleitung zum Auswerten von `learned.yaml` (welche Freitexte von welchen Ebenen kommen).
  - Im Prototyp prüfen: Treffsicherheit der Tasten, Sperrzeit der Tastatur, Sperre der Vorschläge.
  - Später denkbar: häufige Freitexte im Admin-Modus als Kachel übernehmen, Ziffernseite, Modus „Anfangsbuchstabe
    groß zeigen“ für das Gegenüber.
