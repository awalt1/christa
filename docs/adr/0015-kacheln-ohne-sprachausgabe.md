# 0015: Kacheln ohne Sprachausgabe (`sprechen: false`)

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Hinweis:** Die Feldnamen sind durch [ADR 0017](0017-yaml-schema-label-text-englisch.md) englisch
  (`sprechen` → `speak`, `satz` → `sentence`, `kinder` → `children`). Die Entscheidung gilt unverändert.

## Kontext

Nach [ADR 0004](0004-satzbausteine-als-pfad.md) und [ADR 0009](0009-yaml-schema.md) wird der `text` jeder Kachel
angezeigt und gesprochen. Der Satz am Pfadende besteht aus den `text`-Werten **aller** Kacheln entlang des Pfads.

Der Entwurf für den Standardinhalt ([`docs/standardinhalt.md`](../standardinhalt.md)) gliedert die Startseite nach
Themen („Essen & Trinken“, „Schmerzen & Beschwerden“, „Familie & Menschen“ …), weil man ein Anliegen so ohne
Nachdenken findet. Ein Themenname ist aber kein Satzbaustein. Mit dem bisherigen Modell würde „Essen & Trinken
Ich habe Durst.“ gesprochen.

Themen sind der erste Anwendungsfall, aber nicht der einzige. Auch tiefer im Baum kann eine Kachel nur der
Orientierung dienen (z. B. „Frühstück & Brot“ unter „Essen & Trinken“), und weitere Fälle sind absehbar.

## Betrachtete Optionen

1. **Satzanfänge statt Themen auf der Startseite** („Ich möchte …“, „Ich habe …“, „Mir ist …“, „Wie geht es …“):
   - Vorteile: keine Änderung am Modell, oft ein Klick weniger.
   - Nachteile: Man muss den Satzanfang kennen, bevor man das Anliegen findet. „Hunger“ steckt unter „Ich habe“,
     „Essen“ unter „Ich möchte“. Es bräuchte deutlich mehr als acht Satzanfänge. Gruß, Gespräch, Fragen und Personen
     passen schlecht zu einem einzelnen Satzanfang.
2. **Themen, und jedes Pfadende darunter bekommt einen eigenen `satz`:**
   - Vorteile: keine Änderung am Schema.
   - Nachteile: Jede Aussage steht doppelt in der Datei (`text` und `satz`). Unter einem Thema lassen sich keine
     Bausteine mehr kombinieren. Der Themenname wird als Teilschritt gesprochen (ADR 0012).
3. **Feld nach der Rolle benannt: `thema: true`:**
   - Vorteile: Die Absicht ist in der Datei sofort erkennbar.
   - Nachteile: Der Name bindet das Verhalten an eine Rolle. Wird eine Kachel aus einem anderen Grund nicht
     gesprochen, passt der Name nicht mehr.
4. **Feld nach der Wirkung benannt: `sprechen: false`:**
   - Vorteile: Der Name sagt genau, was passiert, unabhängig davon, wofür die Kachel dient. Er gilt auf jeder Ebene
     und lässt Raum für spätere Anwendungen. Er ist positiv formuliert (Standard `true`) und vermeidet doppelte
     Verneinungen wie `stumm: true` oder `sprechen_deaktiviert: true`.
   - Nachteile: Die Rolle „Thema“ ist in der Datei nur indirekt erkennbar (Kachel mit `kinder` und `sprechen: false`).

## Entscheidung

Wir nutzen **Option 4**: das optionale Feld **`sprechen`** (Wahrheitswert, Standard `true`).

```yaml
kacheln:
  - id: essen-trinken
    text: Essen & Trinken
    sprechen: false            # öffnet die Ebene, wird nicht gesprochen und gehört nicht zum Satz
    emoji: "🍽️"
    kinder:
      - id: durst
        text: Ich habe Durst.  # gesprochen: „Ich habe Durst.“
        emoji: "🥤"
      - id: kaffee
        text: Kaffee
        emoji: "☕"
        kinder:
          - id: kaffee-milch
            text: mit Milch.   # gesprochen: „Kaffee mit Milch.“
            emoji: "🥛"
```

- Bei `sprechen: false` steht der `text` auf der Kachel, wird aber **nie gesprochen**: weder als Teilschritt noch als
  Teil des Satzes am Pfadende.
- Das Feld gilt auf **jeder Ebene**. Eine Kachel mit `kinder` und `sprechen: false` heißt in der Dokumentation
  **Themenkachel**. Das ist nur ein Begriff, kein eigenes Feld.
- Die Kopfleiste zeigt eine gewählte Themenkachel zur Orientierung dezent an, bis der erste gesprochene Baustein
  gewählt ist. Die genaue Darstellung klärt der Prototyp.
- **Vorerst nur zusammen mit `kinder`:** Ohne `kinder` meldet der Import eine Warnung und ignoriert das Feld,
  die Kachel ist dann eine normale Aussage (Fortschreibung der Warnungen aus ADR 0009). Was eine nicht gesprochene
  Kachel am Pfadende bedeuten soll, ist noch offen (siehe Folgearbeiten). Bis dahin bleibt der Fall ausgeschlossen.
- Kein neues Schema: Nach ADR 0009 erhöhen neue optionale Felder die Schema-Version nicht.
  Eine ältere App-Version ignoriert das Feld und spricht den Text mit. Das ist unschön, aber nicht schädlich.
- Der Editor bietet einen Schalter „Wird gesprochen“ (Standard: an).

**Klarstellung zu ADR 0009 (`satz`):** Eine Kachel mit `satz` spricht genau diesen Satz, auf jeder Ebene und
unabhängig vom bisherigen Pfad. So kann eine Kachel kurz beschriftet sein und trotzdem einen ganzen Satz sprechen,
z. B. „Pfefferminz“ unter „Tee“ spricht „Einen Pfefferminztee, bitte.“

## Konsequenzen

- Positiv: Die Startseite lässt sich nach Themen gliedern, die man ohne Nachdenken zuordnet. Unter einem Thema bleiben
  Bausteine kombinierbar. Das Feld ist nicht an Themen gebunden und lässt sich auf jeder Ebene nutzen. Das Schema
  bleibt kompatibel. Bezugspersonen können eigene Themen anlegen (z. B. eine Person mit Foto, darunter fertige Sätze).
- Negativ / in Kauf genommen: Gegenüber Satzanfängen auf der Startseite kostet manche Aussage einen Klick mehr.
  Es gibt drei Kachelarten (Thema, Satzanfang, Aussage), die die Person auseinanderhalten können muss.
- Folgearbeiten:
  - Im Prototyp eine einheitliche Markierung für Kacheln testen, die eine Ebene öffnen (Thema und Satzanfang),
    und prüfen, ob sich Themenkacheln zusätzlich abheben sollten.
  - Prüfung beim Import um die Warnung für `sprechen: false` ohne `kinder` ergänzen (ADR 0009, 0014).
  - Später prüfen, ob `sprechen: false` am Pfadende sinnvoll ist, z. B. als Abschlusskachel, die den bisher gebauten
    Satz ohne eigenen Zusatz spricht („Ich habe Schmerzen“ → Abschluss). Dafür wäre ein eigenes ADR nötig
    (Satzzeichen, leerer Satz).
  - Das Beispielpaket und den Standardinhalt mit `sprechen: false` anlegen.
