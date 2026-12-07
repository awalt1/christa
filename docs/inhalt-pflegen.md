# Inhalt am PC pflegen (Export und Import)

Kacheln und Personen lassen sich direkt auf dem Tablet bearbeiten (Optionen > Kacheln, Optionen > Personen).
Für größere Änderungen geht es am PC oft schneller: Inhalt als Paket exportieren, `content.yaml` in einem Texteditor
bearbeiten, Paket wieder importieren. Das Paket dient außerdem als Sicherung.

Grundlage sind [ADR 0006](adr/0006-export-import-paket-zip.md) (Paket) und
[ADR 0017](adr/0017-yaml-schema-label-text-englisch.md) (Schema).

## Kurzfassung

1. Auf dem Tablet das **Zahnrad etwa 3 Sekunden halten**, die Optionen öffnen sich.
2. **Import & Export > Exportieren …** und einen Speicherort wählen (z. B. `Download`).
   Es entsteht `christa-JJJJ-MM-TT-HHMM.zip`.
3. Die ZIP-Datei auf den PC übertragen (USB-Kabel, Mail, Cloud) und entpacken.
4. `content.yaml` bearbeiten, neue Bilder in den Ordner `images/` legen.
5. `content.yaml` und `images/` wieder zu einer ZIP-Datei packen und aufs Tablet übertragen.
6. **Import & Export > Importieren …**, Datei wählen, Zusammenfassung prüfen und bestätigen.

## Was im Paket steckt

```
christa-2026-12-07-1430.zip
├── content.yaml      Personen und Kachelbaum
└── images/           Fotos und Bilder (JPEG oder PNG)
```

- Das Paket enthält **Kacheln, Personen und Bilder**.
- **Nicht** enthalten sind die Einstellungen (Kachelgröße, Sperrzeit, Notfall-Satz …) und der Verlauf.
  Sie bleiben beim Import unverändert.
- Liegt `content.yaml` beim Packen in genau einem Unterordner (z. B. weil der ganze Ordner gezippt wurde),
  findet der Import sie trotzdem.

## Wichtig vor dem Import

- **Ein Import ersetzt den kompletten Inhalt.** Was nur auf dem Tablet geändert und nicht exportiert wurde, geht
  verloren. Ein automatisches Backup gibt es nicht. Deshalb: **vor dem Bearbeiten am PC frisch exportieren**
  und in der Zwischenzeit nichts auf dem Tablet ändern.
- Der Import wird vorher geprüft. Bei einem **Fehler** (z. B. kaputte YAML-Syntax) lehnt die App das Paket ab, und
  der bisherige Inhalt bleibt unverändert. **Warnungen** (z. B. fehlendes Bild) zeigt die Zusammenfassung mit
  Zeilennummer an; das Paket lässt sich trotzdem importieren, die betroffene Stelle wird so gut wie möglich übernommen.
- Der Austausch ist atomar: Entweder ist danach der neue Inhalt vollständig da oder der alte unverändert.

## Aufbau von `content.yaml`

Die Schlüssel sind englisch, die Inhalte (Beschriftungen, Sätze, Namen) in der Sprache der Nutzerin.
Die Datei ist UTF-8, eingerückt wird mit **Leerzeichen** (keine Tabs).

```yaml
schema: 1
exported: "2026-12-07T13:30:00Z"   # vom Export gesetzt, beim Import ohne Bedeutung
app_version: "0.1.0"               # ebenso

people:
  - id: oma
    name: Oma
    image: images/oma.jpg
  - id: hund
    name: unser Hund
    dative: unserem Hund
    accusative: unseren Hund
    animal: true
    emoji: "🐕"

tiles:
  - id: drinks
    label: Trinken
    speak: false              # Themenkachel: öffnet nur die Ebene
    emoji: "🥤"
    color: "#1E88E5"
    children:
      - id: drinks-water
        label: Wasser
        sentence: "Ich möchte bitte ein Glas Wasser."
        emoji: "💧"
      - id: drinks-want
        label: Ich möchte
        text: Ich möchte
        emoji: "🙋"
        children:
          - id: drinks-want-coffee
            label: Kaffee
            text: einen Kaffee.
            emoji: "☕"
```

Tippt man hier „Ich möchte“ und dann „Kaffee“, spricht die App „Ich möchte einen Kaffee.“

### Oberste Ebene

| Schlüssel | Pflicht | Bedeutung |
|---|---|---|
| `schema` | ja | Version des Formats, derzeit `1` |
| `people` | nein | Liste der Personen und Tiere |
| `tiles` | ja | Kacheln der Startseite, jeweils mit `children` für die nächste Ebene |
| `exported`, `app_version` | nein | Vom Export gesetzt, nur zur Information |

### Kacheln (`tiles`, `children`)

| Schlüssel | Pflicht | Bedeutung |
|---|---|---|
| `id` | ja | Eindeutige Kennung: nur Kleinbuchstaben `a–z`, Ziffern und `-`. Darf in der ganzen Datei nur einmal vorkommen. |
| `label` | ja | Beschriftung auf der Kachel. Kurz halten (höchstens etwa 25 Zeichen). Kein „…“ anhängen, das setzt die App bei Kacheln mit Unterkacheln selbst. |
| `text` | ja* | Gesprochener Baustein. Die Bausteine entlang des Pfads ergeben den Satz. |
| `sentence` | nein | Ganzer Satz, der statt des Pfadsatzes gesprochen wird. Nur bei Kacheln **ohne** `children`. |
| `speak` | nein | `false`: Kachel öffnet nur die nächste Ebene, wird nicht gesprochen und gehört nicht zum Satz (Themenkachel). Nur bei Kacheln **mit** `children`. |
| `image` | nein | Bild, relativer Pfad im Paket, z. B. `images/tasse.jpg` |
| `emoji` | nein | Ein bis drei Emojis, z. B. `"☕"` (in Anführungszeichen). Entweder `image` oder `emoji`, nicht beides. |
| `color` | nein | Randfarbe als Hex-Wert in Anführungszeichen, z. B. `"#1E88E5"`. Rot ist für den Notfall gedacht. |
| `only` | nein | `humans` oder `animals`: Kachel nur für Menschen bzw. nur für Tiere (siehe Personen). |
| `children` | nein | Unterkacheln, also die nächste Ebene |

\* `text` entfällt bei `speak: false` und bei Kacheln mit `sentence`. Fehlt er sonst, nimmt die App das `label`
(mit Warnung).

Die **Reihenfolge** in der Datei ist die Reihenfolge auf dem Bildschirm, von oben links nach unten rechts.
Passen nicht alle Kacheln einer Ebene auf eine Seite, wird geblättert.

### Personen (`people`)

| Schlüssel | Pflicht | Bedeutung |
|---|---|---|
| `id` | ja | Eindeutige Kennung wie bei Kacheln |
| `name` | ja | Anzeige und Grundform („Wer?“), z. B. `Oma` oder `unser Hund` |
| `dative` | nein | „Wem?“, z. B. `unserem Hund`. Standard: wie `name` |
| `accusative` | nein | „Wen?“, z. B. `unseren Hund`. Standard: wie `name` |
| `animal` | nein | `true` für ein Tier |
| `image` / `emoji` | nein | Foto oder Emoji der Person |

Ein Eintrag steht immer für **eine** Person oder **ein** Tier. Die Reihenfolge der Liste gilt überall:
Wichtige Personen nach oben.

### Platzhalter für Personen

In `label`, `text` und `sentence` dürfen `{name}`, `{dative}` und `{accusative}` stehen. Eine solche Kachel
erscheint **einmal je Person**, mit deren Foto oder Emoji. Darunter bezieht sich jeder Platzhalter auf die gewählte
Person. So entsteht mit einer einzigen Kachel eine Personenseite für alle:

```yaml
  - id: family
    label: Familie
    speak: false
    emoji: "👪"
    children:
      - id: family-person
        label: "{name}"
        speak: false
        emoji: "👤"
        children:
          - id: family-person-how
            label: "Wie geht es {dative}?"
            text: "Wie geht es {dative}?"
            emoji: "💬"
          - id: family-person-call
            label: "Ruf {accusative} an"
            text: "Bitte ruf {accusative} an."
            emoji: "📞"
```

Texte mit Platzhaltern **immer in Anführungszeichen** setzen, weil `{` in YAML sonst eine eigene Bedeutung hat.
Mit `only: humans` oder `only: animals` erscheint die Kachel nur für Menschen bzw. Tiere.

## Bilder

- Erlaubt sind **JPEG** und **PNG**. Die Datei in den Ordner `images/` legen und in `image:` mit relativem Pfad angeben,
  z. B. `image: images/garten.jpg`. Nur `/` als Trenner, keine Laufwerksbuchstaben, kein `..`.
- Große Fotos verkleinert die App beim Import automatisch (längste Seite 800 Pixel). Man muss sie vorher nicht anpassen.
- Fehlt ein Bild oder ist es unlesbar, gibt es eine Warnung, und die Kachel zeigt einen Platzhalter.
- Groß- und Kleinschreibung im Dateinamen beachten: Android unterscheidet sie. Weicht sie ab, findet der Import das
  Bild trotzdem, zeigt aber eine Warnung.
- Beim Import benennt die App die Bilder nach der `id` der Kachel oder Person um (z. B. `images/oma.jpg`).
  Im nächsten Export stehen also diese Namen, nicht die ursprünglichen.

## Tipps und typische Fehler

- **Editor:** Ein Editor mit YAML-Hervorhebung hilft sehr, z. B. Visual Studio Code oder Notepad++. Als Kodierung
  UTF-8 wählen, sonst gehen Umlaute und Emojis verloren.
- **Einrückung:** `children` einer Kachel stehen zwei Leerzeichen tiefer als ihr `id`, jede Kachel beginnt mit `- `.
  Ein verrutschtes Leerzeichen ist der häufigste Grund, warum ein Import abgelehnt wird; die Meldung nennt die Zeile.
- **Doppelpunkt, `#` oder Anführungszeichen im Text:** den ganzen Text in `"…"` setzen, z. B.
  `text: "Uhrzeit: bitte"`. Wörter wie `ja`, `nein`, `yes`, `no`, `on`, `off` als Text ebenfalls in Anführungszeichen.
- **Neue ids:** sprechend und eindeutig wählen, z. B. `drinks-want-tea`. Doppelte oder ungültige ids ersetzt die App
  mit Warnung durch neue.
- **Zurück zum Ausgangszustand:** Optionen > Import & Export > **Standardinhalt wiederherstellen …** spielt den
  mitgelieferten Kachelbaum wieder ein. Eigene Änderungen an Kacheln gehen dabei verloren, die **Personen bleiben**
  mit Namen und Fotos erhalten ([ADR 0031](adr/0031-wiederherstellen-behaelt-personen.md)). So kommt auch ein
  überarbeiteter Standardinhalt aus einer neuen App-Version aufs Gerät.
- **Am PC ausprobieren:** Wer das Projekt baut, kann das Paket auch in der Desktop-Version importieren
  (`gradlew :desktopApp:run`) und dort ansehen, bevor es aufs Tablet geht.
- Ein umfangreiches Beispiel ist der Standardinhalt in
  [`shared/src/commonMain/resources/default-content/de/content.yaml`](../shared/src/commonMain/resources/default-content/de/content.yaml).
