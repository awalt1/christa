# 0012: Bedienung, Sprachausgabe und Signale

- **Status:** Akzeptiert (Abschnitt „Blättern“ ersetzt durch [0026](0026-blaetterleisten-mit-vorschau.md))
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Änderung (2026-12-06):** Die Klingel nutzt die Gerätelautstärke, nur der Notfall hebt sie an.

## Kontext

Die Zielperson ist motorisch stark eingeschränkt. Zittern und ungenaues Treffen sind der Normalfall, ein
versehentliches Auslösen darf nichts Schlimmes bewirken, ein gewolltes Auslösen muss sicher gelingen.
Die App ist ihr Sprachrohr und muss zuverlässig und ohne Dialoge funktionieren.
Das Layout selbst steht in ADR 0013.

## Entscheidung

**Auslösung**

- Standard: Auslösung beim Berühren (Touch-Down) mit anschließender Sperrzeit gegen Doppelauslösung
  (Richtwert 600 ms). Beides ist in den Optionen einstellbar. Loslassen oder Verweildauer als Alternativen
  werden im Prototyp und mit der Person ausprobiert.
- **Klickflächen sind größer als ihre Symbole.** Ein Tipp neben ein Icon löst den Button trotzdem aus. Die Flächen
  benachbarter Buttons überlappen nie, die Leiste ist lückenlos in Zonen aufgeteilt.

**Blättern**

- Seitenweise mit großen Blätter-Buttons auf der rechten Seite (▲ ▼) und einer Seitenanzeige („2 / 3“).
  Die rechte Seite entspricht der Richtung, in der man gewohnt scrollt, und der Hand der Zielperson.
- Wischen (hoch/runter) funktioniert zusätzlich, ist aber nur Beigabe.

**Sprachausgabe**

- Android-eigenes TextToSpeech mit deutscher Offline-Stimme.
- **Teilschritte werden gesprochen:** Beim Antippen einer Kachel wird ihr Satzbaustein gesprochen, am Ende des
  Pfads der vollständige Satz. In den Optionen lassen sich die Teilschritte abschalten, dann wird nur der
  vollständige Satz gesprochen. Standard: Teilschritte an.
- Nach einem gesprochenen Satz kehrt die App automatisch zur Startseite zurück.
- „Nochmal sagen“ spricht den zuletzt gesprochenen vollständigen Satz erneut.

**Feedback**

- Beim Antippen leuchtet die Kachel sichtbar auf, dazu ein kurzer, leiser Klick-Ton.
  Vibration nur, falls das Gerät sie bietet. Beides abschaltbar.

**Klingel und Notfall**

- **Klingel:** ein angenehmer Gong, im Nachbarzimmer zu hören, aber nicht übermäßig laut.
  Er spielt mit der **eingestellten Lautstärke des Geräts**, die App verändert sie nicht.
  Der Ton wird selbst erzeugt oder stammt aus einer GPL-kompatiblen Quelle.
- **Notfall:** ein deutlich lautes, gut hörbares Signal, dazu wird ein fester Satz gesprochen.
  Es erfolgt **keine Alarmierung**. Das wird in den Optionen und in der Dokumentation klar benannt.
  Ein weiteres Antippen beendet das Signal.
- **Mindestlautstärke nur beim Notfall:** Das Notfallsignal spielt unabhängig von der eingestellten Lautstärke
  (hoch). Die App hebt sie dafür kurz an und setzt sie danach zurück (auch nach einem Absturz, siehe ADR 0014).
  Für die Klingel gibt es keine Anhebung.

**Zugang zu den Optionen**

- Die Optionen (darin Admin-Funktionen wie Kacheln bearbeiten, Import und Export, Update) sind nur über das
  Zahnrad erreichbar. Zum Öffnen muss es etwa 3 Sekunden gehalten werden. Ein Doppeltipp ist ungeeignet,
  weil Zittern leicht zwei schnelle Berührungen erzeugt.
- Eine PIN ist zunächst nicht vorgesehen und kann später ergänzt werden.

## Konsequenzen

- Positiv: Fehlbedienung ist harmlos, das Notfallsignal ist auch bei stumm gestelltem Tablet hörbar,
  die Sprachausgabe lässt sich an die Vorlieben anpassen.
- Negativ / in Kauf genommen: Die Klingel ist bei stumm gestelltem Tablet nicht zu hören. Das Anheben der Lautstärke
  beim Notfall greift in die Systemeinstellung ein und muss zuverlässig zurückgesetzt werden (auch nach Absturz). Teilschritte können als „geschwätzig“ empfunden werden, daher die Option.
- Folgearbeiten:
  - Auslösemodus, Sperrzeit, Haltedauer und die Größe der Klickflächen im Prototyp mit der Person testen.
  - Gong und Notfallsignal erzeugen und mit Lautstärke im Nachbarzimmer prüfen.
  - Ob bei Teilschritten am Pfadende der ganze Satz zusätzlich gesprochen wird, im Prototyp ausprobieren.
    (Entschieden in [ADR 0019](0019-ganzer-satz-am-pfadende.md): der ganze Satz statt des letzten Bausteins.)
