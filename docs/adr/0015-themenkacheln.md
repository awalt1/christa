# 0015: Themenkacheln: Kacheln ohne Satzbaustein

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Nach [ADR 0004](0004-satzbausteine-als-pfad.md) und [ADR 0009](0009-yaml-schema.md) wird der `text` jeder Kachel
angezeigt und gesprochen. Der Satz am Pfadende besteht aus den `text`-Werten **aller** Kacheln entlang des Pfads.

Der Entwurf für den Standardinhalt ([`docs/standardinhalt.md`](../standardinhalt.md)) gliedert die Startseite nach
Themen („Essen & Trinken“, „Schmerzen & Beschwerden“, „Familie & Menschen“ …), weil man ein Anliegen so ohne
Nachdenken findet. Ein Themenname ist aber kein Satzbaustein. Mit dem bisherigen Modell würde „Essen & Trinken
Ich habe Durst.“ gesprochen.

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
3. **Neues optionales Feld `thema: true`:** Die Kachel öffnet ihre Unterkacheln, ihr Text gehört aber nicht zum Satz.
   - Vorteile: Themen und Satzbausteine lassen sich frei mischen. Darunter funktioniert das Pfadmodell unverändert.
   - Nachteile: eine dritte Kachelart, die in Darstellung und Editor berücksichtigt werden muss.

## Entscheidung

Wir nutzen **Option 3**.

```yaml
kacheln:
  - id: essen-trinken
    text: Essen & Trinken
    thema: true                # Themenkachel: öffnet die Ebene, gehört nicht zum Satz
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

- Eine **Themenkachel** öffnet ihre `kinder`. Ihr `text` steht auf der Kachel, gehört aber **nicht zum Satz** und
  wird **nicht als Teilschritt gesprochen**.
- Die Kopfleiste zeigt das gewählte Thema zur Orientierung dezent an, bis der erste Baustein gewählt ist.
  Die genaue Darstellung klärt der Prototyp.
- Themen dürfen auf jeder Ebene stehen und verschachtelt sein (Thema in Thema).
- `thema: true` wirkt nur zusammen mit `kinder`. Ohne `kinder` meldet der Import eine Warnung und ignoriert das Feld,
  die Kachel ist dann eine normale Aussage (Fortschreibung der Warnungen aus ADR 0009).
- Kein neues Schema: Nach ADR 0009 erhöhen neue optionale Felder die Schema-Version nicht.
  Eine ältere App-Version ignoriert das Feld und spricht den Themennamen mit. Das ist unschön, aber nicht schädlich.
- Der Editor bietet bei Kacheln mit Unterkacheln einen Schalter „Thema (wird nicht gesprochen)“.

**Klarstellung zu ADR 0009 (`satz`):** Eine Kachel mit `satz` spricht genau diesen Satz, auf jeder Ebene und
unabhängig vom bisherigen Pfad. So kann eine Kachel kurz beschriftet sein und trotzdem einen ganzen Satz sprechen,
z. B. „Pfefferminz“ unter „Tee“ spricht „Einen Pfefferminztee, bitte.“

## Konsequenzen

- Positiv: Die Startseite lässt sich nach Themen gliedern, die man ohne Nachdenken zuordnet. Unter einem Thema bleiben
  Bausteine kombinierbar. Das Schema bleibt kompatibel. Bezugspersonen können eigene Themen anlegen
  (z. B. eine Person mit Foto als Thema, darunter fertige Sätze).
- Negativ / in Kauf genommen: Gegenüber Satzanfängen auf der Startseite kostet manche Aussage einen Klick mehr.
  Es gibt drei Kachelarten (Thema, Satzanfang, Aussage), die die Person auseinanderhalten können muss.
- Folgearbeiten:
  - Im Prototyp eine einheitliche Markierung für Kacheln testen, die eine Ebene öffnen (Thema und Satzanfang),
    und prüfen, ob sich Themen zusätzlich abheben sollten.
  - Prüfung beim Import um die Warnung für `thema` ohne `kinder` ergänzen (ADR 0009, 0014).
  - Das Beispielpaket und den Standardinhalt mit `thema` anlegen.
