# 0025: Zweisprachig: Deutsch und Englisch

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW, Claude

## Kontext

Die App war bisher nur deutsch. Damit auch andere Menschen von ihr profitieren können, soll sie zusätzlich auf
Englisch nutzbar sein. Der Schwerpunkt bleibt Deutsch: Der Standardinhalt wird auf Deutsch weiterentwickelt, Englisch
bekommt mindestens die Bedienung und eine Übersetzung des Standardinhalts. Neue Bibliotheken sollen vermieden werden
([ADR 0023](0023-bibliotheken.md)), und die Person darf nie durch Dialoge blockiert werden.

## Betrachtete Optionen

1. **Compose Multiplatform Resources** (`strings.xml` je Sprache).
   - Vorteile: Standardweg, Übersetzer kennen das Format.
   - Nachteile: weitere Abhängigkeit, folgt der Systemsprache statt einer Einstellung in der App, fehlende
     Übersetzungen fallen erst zur Laufzeit auf.
2. **Texte als Kotlin-Objekte**: eine Schnittstelle `Strings` mit allen festen Texten, je Sprache ein Objekt.
   - Vorteile: keine Abhängigkeit, eine fehlende Übersetzung verhindert das Bauen, Texte mit Zahlen und Namen sind
     einfache Funktionen, die Sprache ist eine Einstellung der App.
   - Nachteile: Übersetzen heißt Kotlin bearbeiten.

## Entscheidung

Wir nutzen **Option 2** (`io.github.awalt1.christa.i18n`: `Language`, `Strings`, `StringsDe`, `StringsEn`).

- **Sprachwahl beim ersten Start:** Zwei große Flächen mit Flagge (🇩🇪 Deutsch, 🇬🇧 English), zweisprachig beschriftet.
  Gefragt wird nur bei einer frischen Installation. Bestehende Installationen ohne Einstellung gelten als Deutsch und
  werden nicht gefragt, damit die Person nach einem Update nicht auf eine Auswahl stößt.
- **Umstellen in den Optionen** (Einstellungen → Sprache), sofort wirksam. `settings.yaml` speichert `language: de|en`.
  Danach fragt die App (in der neuen Sprache), ob auch der Standardinhalt dieser Sprache geladen werden soll
  („Standardinhalt laden“ oder „Kacheln behalten“). Das betrifft nur den Admin-Bereich, nie die Person.
- **Was die Sprache umfasst:** die gesamte Bedienung und den Admin-Bereich, die festen Sätze (Ja, Nein, Notfallsatz,
  Testsatz), die Meldungen der Prüfung, des Imports und des Updates, die Emoji-Suche und die Stimme der Sprachausgabe
  (Englisch: erst britisch, dann amerikanisch, je nachdem, was installiert ist).
- **Inhalt:** Die Kacheln gehören dem Nutzer und werden beim Sprachwechsel nur nach Rückfrage ersetzt. Den Standardinhalt gibt es je
  Sprache (`default-content/de/`, `default-content/en/`). Beim ersten Start wird der Inhalt der gewählten Sprache
  eingespielt, später nur auf Wunsch (Rückfrage beim Sprachwechsel oder „Standardinhalt wiederherstellen“).
- **Englischer Standardinhalt:** eine Übersetzung des deutschen mit demselben Baum (gleiche ids, Motive, Farben).
  Wo englische Satzbildung entlang des Pfads nicht aufgeht (z. B. „Das Fenster“ + „auf, bitte.“), steht an der
  letzten Kachel ein ganzer Satz (`sentence`, [ADR 0015](0015-kacheln-ohne-sprachausgabe.md)). Platzhalter sind nur
  `{name}`, weil Namen im Englischen nicht dekliniert werden.
- **Notfallsatz:** Solange er nicht geändert wurde, folgt er der Sprache. Ein eigener Satz wird gespeichert und bleibt.
- **Emoji-Suche:** `openmoji/index.tsv` erhält eine sechste Spalte mit den englischen CLDR-Annotationen
  (`tools/openmoji/add-keywords.mjs`).

## Konsequenzen

- Positiv: Die App ist international nutzbar, ohne neue Abhängigkeit. Fehlende Übersetzungen fallen beim Bauen auf.
- Negativ / in Kauf genommen: Der englische Standardinhalt ist eine Momentaufnahme. Änderungen am deutschen Inhalt
  werden nicht automatisch übertragen; er darf auseinanderlaufen. Die Grammatikfelder der Personen (Dativ, Akkusativ)
  sind nur für deutsche Inhalte nötig.
- Folgearbeiten: Weitere Sprachen brauchen ein weiteres `Strings`-Objekt, einen Standardinhalt und eine Spalte im
  Emoji-Index.
