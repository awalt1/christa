# Standardinhalt: Struktur und Vokabular

> Umgesetzt in `shared/src/commonMain/resources/default-content/de/content.yaml`. Die englische Fassung liegt in
> `default-content/en/content.yaml` ([ADR 0025](adr/0025-zweisprachigkeit.md)). Sie ist eine Übersetzung, deren Satzbausteine
> an die englische Grammatik angepasst sind. Sie hat dieselbe Struktur und dieselben `id`s wie die deutsche, ist aber,
> wo nötig, an englischsprachige Gewohnheiten angepasst (etwa bei Kartenspielen, Sportarten und Behördengängen).
> Ändert sich der deutsche Inhalt, wird sie nicht automatisch mitgeändert.
>
> **Status: umgesetzt, im Dezember 2026 überarbeitet.** Das ist die Grundlage für das mitgelieferte Standardpaket
> ([ADR 0011](adr/0011-persistenz-dateibasiert.md)). Für die Überarbeitung wurde der Bedarf neu gesammelt, in drei
> getrennten Durchgängen:
>
> - Alltagssituationen,
> - soziale Gesprächssituationen (Alltag, Familie, Freunde, Spiel),
> - Gesundheit.
>
> Danach wurde alles mit dem bisherigen Baum zusammengeführt.
>
> Der Inhalt ist generisch: keine Namen, keine Diagnosen, keine Personenbezüge. Personen sind nur als Kürzel
> vorbereitet (5.12). Persönliches ergänzen Bezugspersonen im Admin-Modus (Abschnitt 7).
>
> **Neuen Standard übernehmen:** In den Optionen „Standardinhalt wiederherstellen“ drücken. Die gepflegten Personen bleiben
> dabei erhalten ([ADR 0031](adr/0031-wiederherstellen-behaelt-personen.md)). Eigene Änderungen an Kacheln werden ersetzt.
> Jede Sprache hat ihren eigenen Stand ([ADR 0030](adr/0030-inhaltsstand-je-sprache.md)).
>
> Die Gliederung setzt Themenkacheln voraus ([ADR 0015](adr/0015-kacheln-ohne-sprachausgabe.md)). Weitere Grundlagen:
>
> - Personen und Platzhalter: [ADR 0016](adr/0016-personen-und-platzhalter.md),
> - Feldnamen und Schema: [ADR 0017](adr/0017-yaml-schema-label-text-englisch.md),
> - Freitext über „anderes…“: [ADR 0028](adr/0028-freitext-tastatur-mit-wortvorschlaegen.md).

## 1. Leitlinien

1. **Finden geht vor Sparen.** Die Startseite gliedert nach Themen, die man ohne Nachdenken zuordnet
   („Durst? → Essen & Trinken“). Erst darunter werden Sätze aus Bausteinen gebaut. Lieber ein Thema mehr, das man auf
   Anhieb findet, als ein Sammelthema, unter dem man suchen muss. Deshalb hat die Startseite elf Themen (Abschnitt 4).
2. **Klickbudget**
   - **1 Klick:** Notfall, Klingel, Verlauf, Ja, Nein und Startseite. Sie liegen im Panel
     ([ADR 0027](adr/0027-panel-immer-sichtbar.md), [ADR 0029](adr/0029-panel-reihenfolge-und-tastatur.md)) und
     kommen im Baum nicht vor.
   - **2 Klicks:** die häufigsten Aussagen (Thema → Aussage).
   - **3 Klicks:** Kombinationen (Thema → Satzanfang → Ergänzung).
   - **4–6 Klicks:** Spezielles, etwa Körperseite, Schmerzzahl, Sie-Form, Brotbelag.
   - Jeder Blätter-Klick zählt mit. Deshalb stehen die wichtigsten Kacheln jeder Ebene auf deren erster Seite.
3. **Reihenfolge nach Häufigkeit.** Die ersten **6** Kacheln jeder Ebene sind die wichtigsten, das passt auch bei 3×2.
   Kachel 7 und 8 sind die nächsten (bei 4×2). Seltenes steht auf Seite 2 und 3.
   - Eine Ebene hat höchstens 23 Kacheln. Die App hängt „anderes…“ an, so passt alles auf drei Seiten.
   - Auf der Personenseite gilt die Grenze getrennt für Menschen und für Tiere.
4. **Teilschritte tragen schon die Botschaft.** Teilschritte werden gesprochen ([ADR 0012](adr/0012-bedienung-und-sprachausgabe.md)).
   Nach „Kaffee …“ weiß das Gegenüber schon Bescheid, die letzte Ebene präzisiert nur noch.
5. **Joker statt Vollständigkeit.** Am Ende jeder Ebene steht „anderes…“. Es öffnet die Tastatur, in der der bisherige
   Satz schon steht (ADR 0028). Dazu kommen Joker wie „Ich zeige es dir.“, auf die das Gegenüber nachfragt.
   Der Baum muss nicht jede Sorte kennen.
6. **Selbstbestimmung und Würde.** Zum Standard gehören zum Beispiel:
   - Aussagen wie „Ich verstehe alles, ich kann nur schlecht sprechen.“, „Bitte nicht raten, ich tippe es.“ und
     „Ich kann selbst entscheiden.“,
   - Bitten, die die Pflege würdevoll machen: „Bitte sag mir vorher, was du machst.“, *Würde & Intimsphäre*,
   - Beschwerde und Schutz (Abschnitt 8).

   Pflegethemen sind knapp und sachlich formuliert.
7. **Situationen vor Körperteilen.** *Schmerzen & Gesundheit* ordnet nach Situationen: Warnzeichen, Medikamente,
   Arzt kommt, Praxis, Krankenhaus, Unfall. Die Körperbereiche stehen als Nachschlagewerk unter *Beschwerden*.
8. **Redundanz ist erlaubt.** Eine Aussage darf an zwei Stellen stehen, wenn man sie an beiden natürlich sucht.
   Beispiele:
   - „Wann kommt …“ unter *Familie & Freunde* und *Alltag & Termine*,
   - „Ich brauche ein Schmerzmittel.“ auf der ersten Ebene von *Schmerzen & Gesundheit* und unter *Medikamente*,
   - „Mehr, bitte.“ auf der ersten Ebene von *Essen & Trinken* und unter *Beim Essen*.
9. **Generisch und erweiterbar.** Der Standard deckt den Alltag ab. Lieblingsgetränke, Sendungen und Orte kommen im
   Admin-Modus dazu und stehen dann vorn in ihrer Ebene.
10. **Personen nur einmal anlegen.** Familie, Freunde und Haustiere werden im Optionsmenü einmal angelegt (ADR 0016).
    - Der Standard enthält an allen passenden Stellen Platzhalter. Dort erscheinen **immer alle** Personen
      automatisch mit Foto.
    - Das Standardpaket bringt zwölf Platzhalter-Personen mit Kürzeln mit (5.12).
    - Ohne Personen bleiben diese Stellen unsichtbar.

## 2. Kachelarten und Sprachregeln

| Art | Wirkung | Beispiel |
|---|---|---|
| **Thema** | öffnet die nächste Ebene, wird nicht gesprochen (`speak: false`, ADR 0015) | *Essen & Trinken* |
| **Aussage** | Ende des Pfads, der Text ist ein ganzer Satz | „Ich habe Durst.“ |
| **Satzanfang** | öffnet Ergänzungen, der Text ist der Anfang des Satzes | „Ich habe Schmerzen“ → „im Rücken.“ |
| **Ding + Ergänzung** | erst der Gegenstand, dann der Wunsch | „Kaffee“ → „mit Milch, bitte.“ |
| **Abweichende Beschriftung** | `label` zeigt eine Kurzform, `text` spricht den vollen Baustein (ADR 0017) | „Schmerzmittel“ spricht „Ich brauche ein Schmerzmittel.“ |
| **Ganzer Satz** (`sentence`) | gesprochen wird nur dieser Satz, der Pfad davor entfällt | „Pfefferminz“ unter „Tee …“ spricht „Einen Pfefferminztee, bitte.“ |
| **Thema im Satz** | gliedert lange Ergänzungslisten. Der Satz läuft über das Thema hinweg | „Bitte gib mir“ → *Bei Tisch* → „einen Löffel.“ ergibt „Bitte gib mir einen Löffel.“ |
| **Joker** | offenes Ende, Gegenüber fragt nach | „das da, ich zeige es dir.“ |
| **Personen-Platzhalter** | erscheint einmal je Person, mit Foto und passendem Fall (ADR 0016) | „Wie geht es“ → „{dative}?“ ergibt „Wie geht es Oma?“ |

**Sprachregeln für Bausteine**

- Jede Kachel hat ein `label` (Anzeige) und einen `text` (Sprache), ADR 0017.
  - Im Überblick unten steht der gesprochene `text`.
  - Das `label` ist gleich, außer wo `Label → „Text“` notiert ist. Ohne eigene Notation fehlt im `label` nur das „bitte“
    der Wünsche (siehe Höflichkeit unten).
- Die App fügt die `text`-Bausteine mit einem Leerzeichen zusammen und schreibt den ersten Buchstaben groß.
  Themenkacheln im Pfad werden übersprungen. **Jede erreichbare Kombination muss ein korrekter Satz sein**, ohne weitere
  Hilfe der App.
- Nur die letzte Kachel trägt das Satzzeichen (`.` `?` `!`). Satzanfänge tragen kein Endzeichen.
  - Ein Komma, das die Ergänzung verlangt, gehört in den Satzanfang. Ein Beispiel ist „Ich habe Angst,“ → „zu fallen.“.
    Deshalb haben Infinitivgruppen eigene Satzanfänge.
  - Kacheln mit Unterkacheln zeigt die App automatisch mit „…“ an (ADR 0018). Im `label` steht es nicht.
- Ergänzungen beginnen klein, außer bei Nomen.
- Ding-Kacheln bekommen als erste Ergänzungen den schlichten Abschluss: „bitte.“ und „wie immer, bitte.“
  („Kaffee wie immer, bitte.“). „Wie immer“ lässt sich persönlich deuten, ohne dass es im Repository steht.
- **Höflichkeit:** Jeder Wunsch an das Gegenüber enthält **genau einmal „bitte“**, und zwar nur im gesprochenen
  `text`. Das `label` bleibt kurz: Die Kachel zeigt „mit Milch“, gesprochen wird „Kaffee mit Milch, bitte.“
  - Steht „bitte“ schon im Satzanfang („Bitte gib mir …“, „Ich möchte bitte …“), wiederholt die Ergänzung es nicht.
  - Sonst endet die letzte Kachel auf „, bitte.“. Steht der ganze Satz auf einer Kachel, steht „bitte“ dort, wo es
    natürlich klingt („Ein Glas Wasser, bitte.“, „Grüß Oma bitte von mir.“).
  - Wünsche sind Bitten, etwas zu geben, zu bringen, zu holen, zu machen oder zu verstellen, und Bitten um Hilfe.
    Das gilt auch in der Form „Ich möchte …“, „Ich hätte gern …“ und „Ich brauche …“.
  - **Ohne „bitte“** bleiben:
    - Aussagen über sich und Gefühle, Schmerzen und Beschwerden,
    - alles Dringende („Ich muss auf die Toilette.“, „Stopp, das tut weh.“, „Ruf den Rettungsdienst!“),
    - Fragen, Grüße und Meinungen,
    - Einladungen und Gesprächsanstöße („Erzähl mal!“),
    - Grenzen und Selbstbestimmung,
    - Sätze, in denen „bitte“ unnatürlich klingt („Ich habe Lust auf Kuchen.“).
- **Beschriftungen haben höchstens 25 Zeichen.** Ist der gesprochene Text länger, bekommt die Kachel ein kürzeres
  `label` („Schmerzmittel“, „Nicht raten“). Ein Platzhalter zählt dabei wie ein Name mit sechs Buchstaben.
- **Personen** stehen nie fest im Baum, sondern als Platzhalter: `{name}` (Nominativ), `{dative}` (Dativ), `{accusative}` (Akkusativ).
  - Jeder Satz mit Platzhalter muss für eine einzelne Person oder ein einzelnes Tier stimmen (Einzahl).
  - Sätze, die nur für Menschen oder nur für Tiere passen, tragen `only: humans` bzw. `only: animals`.
  - Platzhalter stehen auch außerhalb von *Familie & Freunde* als Ergänzung, etwa „Wann kommt“ → „{name}?“ in
    *Alltag & Termine*. Die Person wählt man dort mit dem letzten Klick.
- **Reihenfolge in Listen mit Platzhalter:** Die Position des Platzhalters in der YAML legt fest, wo die Personen
  erscheinen (ADR 0017).
  - Im Standard kommt zuerst die Anrede an das Gegenüber („dir?“, „euch?“), dann die Personen, dann die Gruppen
    („der Familie?“, „den Kindern?“ …), dann die übrigen festen Kacheln.
  - Bei vielen Personen rücken die Gruppen auf spätere Seiten.
  - Ausnahme sind Listen, in denen Wichtigeres vorgeht, etwa „Bitte ruf“ unter *Schmerzen & Gesundheit*: Dort stehen
    Hausarztpraxis, Pflegedienst und Rettungsdienst vor den Personen.
- **Anrede:** **du** für Familie, Freunde und vertraute Pflege. In **Sie-Form** stehen die Bereiche, in denen man
  Fremde oder Fachleute anspricht:
  - *Plaudern › Mit Fremden*,
  - *Freizeit › Ausflug & Café › Mit Bedienung*,
  - *Alltag & Termine › Haustür & Handwerker › An der Tür*,
  - in *Schmerzen & Gesundheit* die Themen *Arzt kommt*, *Therapie*, *Praxis & Termine* und *Krankenhaus*.
- Der Text ist in der Ich-Form ohne grammatisches Geschlecht formuliert („Ich bin müde.“), damit er für alle passt.
  Berufe sind neutral benannt („Hausarztpraxis“, „Ärztin oder Arzt“, „Pflegedienst“).

## 3. Bedarfssammlung mit Fundort

Die Sammlung zeigt, was eine ältere, geistig fitte Person im Alltag typischerweise sagen möchte, und wo es im Baum
liegt. Sie dient auch als Nachschlagetabelle „Wo finde ich …?“ für Bezugspersonen.

| Bereich | Typische Anliegen | Fundort |
|---|---|---|
| Kurze Antworten | Danke, weiß nicht, vielleicht, genau, toll, schade, später, jetzt nicht, Ausrufe | Kurz gesagt |
| Gespräch steuern | ich tippe noch, etwas sagen wollen, ausreden lassen, noch einmal, falsch verstanden, Ja/Nein-Fragen, nicht raten | Gesprächshilfe |
| Die eigene Lage erklären | „verstehe alles“, Sprechen ist mühsam, Tablet erklären, Tablet zu weit weg oder stumm | Gesprächshilfe › Meine Lage erklären, Das Tablet |
| Toilette | muss, dringend, auf der Toilette, Missgeschick, Katheter | Hilfe & Pflege (erste Ebene, › Toilette) |
| Lage und Bewegung | sitze oder liege nicht gut, etwas drückt, aufstehen, umsetzen, Rollstuhl | Hilfe & Pflege › Liegen & Sitzen, Aufstehen & Umsetzen |
| Bei der Pflege | Stopp, langsam, vorsichtig, vorher sagen, nicht so fest, Intimsphäre | Hilfe & Pflege › Bei der Pflege |
| Waschen, Kleidung | waschen, Zähne, Rasur, Nägel, eincremen, an- und ausziehen | Hilfe & Pflege › Waschen, Anziehen |
| Dinge reichen | Brille, Taschentuch, Handy, Fernbedienung, Besteck, Lesesachen | Hilfe & Pflege › Bitte gib mir |
| Zimmer und Geräte | Licht, Fenster, Heizung, Rollladen, Tür, Fernseher, Radio | Hilfe & Pflege › Zimmer & Licht |
| Hilfsmittel, Suchen, Pannen | Brille, Hörgerät, Zahnprothese, Rollstuhl; wo ist …; etwas runtergefallen | Hilfe & Pflege › Hilfsmittel, Suchen & Aufräumen, Kleine Pannen |
| Schmerzen | wo und auf welcher Seite, wie stark (Wort oder 0–10), wie, seit wann, was hilft | Schmerzen & Gesundheit (erste Ebene, › Mehr zu Schmerzen) |
| Warnzeichen | plötzlich schwach, Gesicht taub, Brustschmerz, keine Luft, Blut, seit wann | Schmerzen & Gesundheit › Warnzeichen |
| Beschwerden | nach Körperbereichen: Fieber, Kopf, Atmung, Herz, Magen, Blase, Haut, Schwindel | Schmerzen & Gesundheit › Beschwerden |
| Medikamente | einnehmen, schlucken, Wirkung, bei Bedarf, Salben, Rezept | Schmerzen & Gesundheit › Medikamente |
| Arzt, Praxis, Klinik, Therapie | Fragen stellen, erklären lassen, Untersuchung, Station, Entlassung, Übungen | Schmerzen & Gesundheit › Arzt kommt, Praxis & Termine, Krankenhaus, Therapie |
| Unfall | gestürzt, verschluckt, Wunde, Blutung | Schmerzen & Gesundheit › Unfall |
| Mitbestimmen | erklären lassen, Bedenkzeit, Begleitung, Würde, Beschwerde, Schutz | Schmerzen & Gesundheit › Mitbestimmen |
| Trinken | Durst, Wasser, Kaffee, Tee, Saft, warm/kalt, Bier, Wein, nachfüllen, Strohhalm | Essen & Trinken (› Andere Getränke, Beim Trinken) |
| Essen | Hunger, Lust auf …, Brot und Belag, Ei, Obst, Süßes, Mahlzeiten, kochen | Essen & Trinken |
| Beim Essen | schneiden, mehr, langsamer, Besteck, schmeckt, zu heiß, satt, verträgt nicht | Essen & Trinken › Beim Essen, Wie schmeckt es?, Appetit & Gewicht |
| Befinden | gut, schlecht, es geht so, besser als gestern, müde | Befinden & Gefühle › Mir geht es, Wie es mir geht |
| Gefühle | froh, traurig, wütend, einsam, freue mich, vermisse, Ärger | Befinden & Gefühle |
| Angst und schwere Gedanken | Angst vor …, Sorgen, Gedanken an den Tod | Befinden & Gefühle › Angst & Sorgen |
| Nähe | Hand halten, in den Arm nehmen, bleib bei mir, allein sein | Befinden & Gefühle › Nähe & Gesellschaft |
| Ruhe und Schlaf | schlafen, nicht schlafen können, wecken, abends, nachts, morgens | Befinden & Gefühle › Ruhe & Schlaf |
| Begrüßen | Hallo, Guten Morgen, Tschüss, Gute Nacht, komm gut heim | Plaudern › Hallo & Tschüss |
| Plaudern | wie geht es, wie war …, Neues, Alltag, Wetter, Humor, zuhören | Plaudern |
| Meinung, Rat, Selbstbestimmung | gut finden, anderer Meinung, an deiner Stelle, selbst entscheiden | Plaudern › Meine Meinung |
| Mitfühlen | mitfreuen, loben, trösten, danken, verzeihen | Plaudern › Mitfreuen & loben, Trösten & Sorgen, Danke & Verzeihung |
| Fremde | Sie-Form, sich vorstellen, Geduld | Plaudern › Mit Fremden |
| Ernste Gespräche | über Wichtiges reden, Abschied, Wünsche | Plaudern › Ernste Gespräche |
| Familie, Freunde | Personenseite, wie geht es, wann kommt, anrufen, grüßen, vermissen | Familie & Freunde |
| Besuch | schön, dass du da bist, bleib noch, bewirten, gemeinsam essen | Familie & Freunde › Besuch |
| Telefon und Nachrichten | anrufen, Videoanruf, Nachricht schreiben, Karten | Familie & Freunde › Telefon & Nachrichten |
| Kinder und Enkel | Schule, spielen, malen, „das Tablet spricht für mich“ | Familie & Freunde › Kinder & Enkel |
| Anlässe | Geburtstag, Feiertage, Geschenke, Trauer | Familie & Freunde › Anlässe & Feste |
| Haustiere | füttern, streicheln, Tierarzt | Familie & Freunde (Personenseite der Tiere, › Haustiere) |
| Spielen | ich bin dran, Karten halten, würfeln, Brett, Quiz, Regeln, Punkte, Revanche | Spielen |
| Fernsehen, Musik, Lesen | an/aus, lauter, Sendung, Lieblingsmusik, vorlesen | Freizeit › Fernsehen, Musik & Radio, Lesen & Vorlesen |
| Draußen und unterwegs | spazieren, Garten, im Rollstuhl, im Auto, Ausflug, Café | Freizeit › Nach draußen, Ausflug & Café |
| Erinnerungen | Fotos, Kindheit, Arbeit, Reisen, erzählen | Freizeit › Fotos, Erinnerungen |
| Interessen | Nachrichten, Sport, Garten, Kochen, Glaube, Technik | Freizeit › Interessen |
| Zeit und Termine | Uhrzeit, Tag, was steht an, erinnern, Termin machen | Alltag & Termine (erste Ebene, › Zeit & Datum, Termine) |
| Pflegedienst | wann kommt, Übergabe, Bescheid sagen | Alltag & Termine › Pflegedienst |
| Haushalt, Einkauf | Wäsche, putzen, Blumen, Müll, Einkaufszettel | Alltag & Termine › Haushalt, Einkaufen |
| Post und Geld | Post vorlesen, Papierkram, Überweisung, Geld | Alltag & Termine › Post & Geld |
| Haustür und Haus | es klingelt, Fremde an der Tür, etwas kaputt, Handwerker, Gefahr im Haus | Alltag & Termine › Haustür & Handwerker |

## 4. Startseite

Elf Themen, ausschließlich Themenkacheln. Reihenfolge von oben links nach unten rechts, bei 4×2:

```
Seite 1
┌──────────────────┬──────────────────┬──────────────────┬──────────────────┐
│  Kurz gesagt     │  Gesprächshilfe  │  Hilfe & Pflege  │  Schmerzen &     │
│                  │                  │                  │  Gesundheit      │
├──────────────────┼──────────────────┼──────────────────┼──────────────────┤
│  Essen & Trinken │  Befinden &      │  Plaudern        │  Familie &       │
│                  │  Gefühle         │                  │  Freunde         │
└──────────────────┴──────────────────┴──────────────────┴──────────────────┘
Seite 2
┌──────────────────┬──────────────────┬──────────────────┐
│  Spielen         │  Freizeit        │  Alltag &        │
│                  │                  │  Termine         │
└──────────────────┴──────────────────┴──────────────────┘
```

| Nr. | Thema | Emoji | Farbe | Inhalt in Kürze |
|---|---|---|---|---|
| 1 | Kurz gesagt | 💬 | `#607D8B` Grau-Blau | Antworten, Höflichkeit, Ausrufe |
| 2 | Gesprächshilfe | 🗣️ | `#00ACC1` Cyan | Rederecht, klären, raten lassen, die eigene Lage, das Tablet |
| 3 | Hilfe & Pflege | 🤲 | `#1E88E5` Blau | Toilette, Lage, Pflege, Waschen, Anziehen, Dinge, Zimmer, Hilfsmittel |
| 4 | Schmerzen & Gesundheit | 🤕 | `#FB8C00` Orange (Rot bleibt dem Notfall vorbehalten) | Schmerzen, Warnzeichen, Beschwerden, Medikamente, Arzt, Klinik, Unfall |
| 5 | Essen & Trinken | 🍽️ | `#43A047` Grün | Durst, Hunger, Getränke, Mahlzeiten, beim Essen, Geschmack |
| 6 | Befinden & Gefühle | 🙂 | `#F9A825` Gelb | Mir geht es, Ich bin, Angst, Ärger, Nähe, Ruhe & Schlaf |
| 7 | Plaudern | ☕ | `#8E24AA` Violett | Begrüßen, Fragen, Meinung, mitfühlen, Alltag, Wetter, Humor, Fremde |
| 8 | Familie & Freunde | 👨‍👩‍👧 | `#D81B60` Rosa | Personenseiten, Besuch, Telefon, Kinder, Anlässe, Haustiere |
| 9 | Spielen | 🎲 | `#3949AB` Indigo | dran sein, Hilfe beim Spielen, Karten, Würfel, Quiz, Regeln, Punkte |
| 10 | Freizeit | 📺 | `#00897B` Türkis | Fernsehen, Musik, Lesen, draußen, Fotos, Erinnerungen, Interessen |
| 11 | Alltag & Termine | 🗓️ | `#6D4C41` Braun | Uhrzeit, Termine, Pflegedienst, Haushalt, Einkauf, Post, Haustür |

**Warum elf Themen** (statt acht wie im ersten Entwurf):

- **Gesprächshilfe** ist ein eigenes Thema, weil man sie in jedem Gespräch braucht. Bei Sprachausgabe hält
  „Bitte warte, ich tippe noch.“ das Gespräch offen. Bisher lag sie eine Ebene tief unter *Kurz gesagt*.
- **Plaudern** und **Familie & Freunde** sind getrennt. Plaudern sammelt die Gesprächsformen: begrüßen, fragen,
  Meinung sagen, mitfühlen, vom Tag erzählen, Wetter, Humor. Familie & Freunde ordnet nach Menschen.
  Das soziale Gespräch ist der größte Zuwachs der Überarbeitung.
- **Spielen** ist ein eigenes Thema. Beim Spielen fallen dieselben kurzen Sätze in schneller Folge, dazu kommen die
  Bitten um Hilfe beim Halten, Ziehen und Würfeln. Unter *Freizeit* lägen sie einen Klick tiefer.
- **Alltag & Termine** bündelt das Organisatorische: Uhrzeit, Termine, Pflegedienst, Haushalt, Post, Haustür.
  Es war bisher auf *Gespräch & Fragen* verteilt.
- **Schmerzen & Gesundheit** (vorher *Schmerzen & Beschwerden*) umfasst jetzt auch Arzt, Praxis, Krankenhaus,
  Therapie und Unfall.

**Reihenfolge**

- Seite 1 beginnt mit den Antworten und der Gesprächshilfe, die in jedem Gespräch vorkommen.
- Danach folgen die Anliegen, die nicht warten können: Pflege, Gesundheit, Essen.
- Den Abschluss von Seite 1 bilden Befinden und die sozialen Themen.
- *Spielen*, *Freizeit* und *Alltag & Termine* liegen bei 4×2 auf Seite 2, bei 3×2 kommen *Plaudern* und
  *Familie & Freunde* dazu.
- Ob die Reihenfolge stimmt, wird mit der Person geprüft. Im Admin-Modus lässt sie sich ändern.

Weitere Hinweise zur Startseite:

- Unterkacheln tragen die Farbe ihres Themas (im Paket ausdrücklich gesetzt). Die Farbe erscheint als Rand oder
  Streifen auf einer hellen Kachel (ADR 0020). Die Farbwerte sind Vorschläge und werden im Prototyp festgelegt.
- Warum Themen und nicht Satzanfänge („Ich möchte …“, „Ich habe …“) auf der Startseite stehen, begründet ADR 0015.

**Beispiel für einen Ablauf**

1. Die Person tippt *Essen & Trinken*. Nichts wird gesprochen, die Kopfleiste zeigt das Thema zur Orientierung.
2. Sie tippt „Kaffee“. Gesprochen wird „Kaffee“.
3. Sie tippt „mit Milch“. Gesprochen wird „Kaffee mit Milch, bitte.“

Danach kehrt die App zur Startseite zurück.

## 5. Die Themen im Überblick

Der Standard umfasst rund 5000 Kacheln und gut 4500 verschiedene Sätze. Die vollständige Fassung ist die YAML-Datei.
Hier steht je Thema die erste Ebene. Bei Themenkacheln stehen in Klammern die Zahl der Kacheln darunter und ihre
Unterthemen.

**Notation**

```
Name [T]            Themenkachel (speak: false): öffnet die nächste Ebene, wird nicht gesprochen
Satzanfang          öffnet Ergänzungen, ist Teil des Satzes ("…" zeigt die App automatisch, ADR 0018)
Aussage.            Ende des Pfads: der Satz aus allen Bausteinen wird gesprochen
Label → „Text“      Kachel zeigt „Label“, gesprochen wird „Text“ (label und text verschieden)
{name} {dative} {accusative}
                    Personen-Platzhalter: an dieser Stelle erscheint je Person eine Kachel (ADR 0016)
-- Seite 2 --       ab hier nächste Seite (bei 4×2, also 8 Kacheln pro Seite)
```

Seitenumbrüche sind **ohne Personen** gezählt. Jede Person verschiebt die Kacheln hinter ihrem Platzhalter um einen
Platz. Mit den zwölf Standardpersonen (5.12) kommen an jedem Platzhalter 12 Kacheln dazu, bei `only: humans` 10.

### 5.1 Kurz gesagt 💬

Antworten zwischen Ja und Nein (die im Panel liegen), Höflichkeit und Ausrufe. Seltene Antworten und Ausrufe stehen
gesammelt auf Seite 3.

```
   🙏 Danke.
   🤷 Ich weiß es nicht.
   🤔 Vielleicht.
   👍 Genau.
   😮 Wirklich?
   🤩 Toll!
   😱 Oh nein!
   😕 Schade.
   -- Seite 2 --
   😂 Haha! → „Haha, das ist lustig!“
   ✔️ Stimmt.
   🤏 Fast.
   💡 Ach so.
   🙇 Entschuldigung.
   👌 So ist es gut.
   🆗 In Ordnung.
   😊 Gern.
   -- Seite 3 --
   ✅ Ja, bitte → „Ja, bitte.“
   🚫 Nein, danke.
   🕐 Später.
   ⛔ Jetzt nicht.
   🚨 Es ist dringend!
   🗨️ Weitere Antworten [T]  (23 Kacheln)
   😲 Ausrufe [T]  (23 Kacheln)
```

### 5.2 Gesprächshilfe 🗣️

Alles, was ein Gespräch mit Sprachausgabe flüssig hält:

- Zeit zum Tippen, Rederecht, Wiederholen, Missverständnisse klären,
- dem Gegenüber erklären, wie man mit dem Tablet spricht,
- Hilfe, wenn das Tablet selbst Probleme macht.

```
   ⏳ Bitte warte, ich tippe noch.
   ☝️ Ich möchte etwas sagen.
   ✋ Bitte lass mich ausreden.
   🔁 Bitte sag das noch einmal.
   🙅 Das meine ich nicht → „Nein, das meine ich nicht.“
   ↩️ Falsch gedrückt → „Falsch gedrückt, Entschuldigung.“
   👍👎 Frag mit Ja oder Nein → „Bitte frag mich so, dass ich mit Ja oder Nein antworten kann.“
   ⌨️ Nicht raten → „Bitte nicht raten, ich tippe es.“
   -- Seite 2 --
   🗣️ Bitte sprich
   👂 Nicht verstanden → „Das habe ich nicht verstanden.“
   🔀 Falsch verstanden → „Du hast mich falsch verstanden.“
   🎯 Du bist ganz nah dran.
   ✅ Genau das meine ich.
   💭 Ich muss kurz nachdenken.
   ⏪ Zurück zu vorhin.
   🔀 Anderes Thema → „Lass uns über etwas anderes reden.“
   -- Seite 3 --
   ⏸️ Ich brauche eine Pause.
   🧠 Ich verstehe alles → „Ich verstehe alles, ich kann nur schlecht sprechen.“
   ⏳ Rederecht & Zeit [T]  (22 Kacheln)
   🧩 Klären & raten [T]  (23 Kacheln)
   👥 Thema & Runde [T]  (22 Kacheln)
   🧠 Meine Lage erklären [T]  (11 Kacheln)
   📱 Das Tablet [T]  (20 Kacheln)
```

### 5.3 Hilfe & Pflege 🤲

Alles, wobei das Gegenüber anpacken soll.

- Seite 1 enthält die dringenden Anliegen: Toilette, Schmerz bei der Pflege, Lage und Temperatur, dazu „Bitte gib mir“.
  Unter „Bitte gib mir“ stehen die acht häufigsten Dinge direkt, der Rest in Gruppen wie *Bei Tisch*.
- *Bei der Pflege* beginnt mit Sofortsignalen: Stopp, langsam, warte, Pause, weiter, so ist es gut.

```
   🚽 Ich muss auf die Toilette.
   🛑 Stopp, das tut weh.
   🪑 Ich sitze nicht gut.
   🤲 Bitte gib mir
   🥶 Mir ist kalt.
   🥵 Mir ist zu warm.
   🛏️ Ich liege nicht gut.
   🙋 Kannst du mir bitte helfen?
   -- Seite 2 --
   🚻 Toilette [T]  (53 Kacheln: Auf der Toilette, Missgeschick, Intimpflege & Katheter)
   🛋️ Liegen & Sitzen [T]  (57 Kacheln: Etwas drückt)
   🧍 Aufstehen & Umsetzen [T]  (60 Kacheln)
   🧑‍⚕️ Bei der Pflege [T]  (44 Kacheln: Würde & Intimsphäre)
   🧼 Waschen [T]  (61 Kacheln: Zähne & Mund, Nägel & Rasur)
   👕 Anziehen [T]  (54 Kacheln)
   💡 Zimmer & Licht [T]  (53 Kacheln)
   👓 Hilfsmittel [T]  (56 Kacheln: Brille, Hörgerät, Zahnprothese, Rollstuhl & Rollator, Bett & Schiene)
   -- Seite 3 --
   🔍 Suchen & Aufräumen [T]  (52 Kacheln)
   🫳 Kleine Pannen [T]  (22 Kacheln)
   🙋 Bitte hol
   🤝 Bitte bleib kurz bei mir.
   🚪 Bitte lass mich kurz allein.
   🐢 Bitte langsam.
   👌 So ist es gut.
```

### 5.4 Schmerzen & Gesundheit 🤕

Schmerzen werden in zwei kurzen Äußerungen beschrieben:

1. Zuerst die Stelle mit Seite: „Ich habe Schmerzen“ → „im Knie“ → „links.“
2. Dann die Stärke: „Die Schmerzen sind“ → „stark.“. Die Zahl von 0 bis 10 steht eine Ebene tiefer.

Weitere Inhalte:

- *Warnzeichen* stehen auf Seite 1 und beginnen mit der Zeitangabe („Es hat vor wenigen Minuten angefangen.“),
  weil sie für den Rettungsdienst zählt.
- Die Situationen mit Fachleuten (*Arzt kommt*, *Therapie*, *Praxis & Termine*, *Krankenhaus*) sind in Sie-Form.
- *Krankenhaus* beginnt mit den Sätzen, die das Personal über das Tablet aufklären.
- Unter „Bitte ruf“ stehen Hausarztpraxis, Pflegedienst, Bereitschaftsdienst und Rettungsdienst vor den Personen.

```
   🤕 Ich habe Schmerzen
   📊 Die Schmerzen sind
   🤢 Mir ist übel.
   😮‍💨 Ich bekomme schlecht Luft.
   😵‍💫 Mir ist schwindelig.
   ⚠️ Warnzeichen [T]  (28 Kacheln)
   💊 Schmerzmittel → „Ich brauche ein Schmerzmittel.“
   🥣 Schnell eine Schüssel → „Ich brauche schnell eine Schüssel.“
   -- Seite 2 --
   😵 Ich habe mich verschluckt.
   🤒 Vielleicht Fieber → „Ich glaube, ich habe Fieber.“
   🤒 Ich fühle mich krank.
   📈 Es geht schon besser.
   🩹 Mehr zu Schmerzen [T]  (111 Kacheln: Was hilft)
   🩺 Beschwerden [T]  (227 Kacheln: Allgemein & Fieber, Kopf, Augen, Ohren, Mund & Hals, Atmung, Herz & Kreislauf, Magen & Darm, Blase, Haut, Muskeln & Nerven, Schwindel)
   💊 Medikamente [T]  (146 Kacheln: Beim Einnehmen, Schlucken, Wirkung, Bei Bedarf, Salben & Spritzen, Rezept & Vorrat)
   🩺 Werte & Wunden [T]  (37 Kacheln: Wunde & Verband)
   -- Seite 3 --
   🩺 Arzt kommt [T]  (120 Kacheln: Fragen an die Praxis, Antworten)
   🤸 Therapie [T]  (45 Kacheln: Über die Übungen)
   🏥 Praxis & Termine [T]  (79 Kacheln: In der Praxis, Untersuchung)
   🏥 Krankenhaus [T]  (66 Kacheln: Auf Station, Nachts, Eingriff, Entlassung)
   🤕 Unfall [T]  (103 Kacheln: Sturz, Verschluckt, Wunde & Blutung, Danach)
   ⚖️ Mitbestimmen [T]  (48 Kacheln: Begleitung & Familie, Würde, Beschwerde & Schutz)
   📞 Bitte ruf
```

### 5.5 Essen & Trinken 🍽️

Durst und Hunger, die Standardgetränke und die häufigsten Bitten bei Tisch stehen auf Seite 1.

- Kaffee und Tee sind Ding-Kacheln mit Ergänzungen.
- Getränke, Brot und Obst stehen gesammelt in Themen.
- Neu sind *Beim Trinken*, *Mahlzeiten* (mit „Bitte koch heute“), *Wie schmeckt es?* und *Appetit & Gewicht*.

```
   🥤 Ich habe Durst.
   🍽️ Ich habe Hunger.
   💧 Ein Glas Wasser, bitte.
   ☕ Kaffee
   🍵 Tee
   🔪 Bitte schneid es mir klein.
   ➕ Mehr, bitte.
   🧃 Andere Getränke [T]  (17 Kacheln)
   -- Seite 2 --
   🥤 Beim Trinken [T]  (15 Kacheln)
   🍴 Beim Essen [T]  (30 Kacheln)
   😋 Ich habe Lust auf
   🥐 Frühstück & Brot [T]  (39 Kacheln)
   🍎 Obst & Süßes [T]  (16 Kacheln)
   🕛 Mahlzeiten [T]  (23 Kacheln)
   😋 Wie schmeckt es? [T]  (30 Kacheln)
   ⚖️ Appetit & Gewicht [T]  (12 Kacheln)
   -- Seite 3 --
   🍲 Was gibt es zu essen?
   🕛 Wann gibt es Essen?
   🙅 Ich habe keinen Appetit.
   😌 Ich bin satt.
   😋 Das war lecker.
   🍽️ Guten Appetit!
```

### 5.6 Befinden & Gefühle 🙂

Satzanfänge für Zustand und Gefühle stehen auf Seite 1. Gefühle wie Angst, Ärger und Nähe sowie Ruhe und Schlaf mit
Tageszeiten haben eigene Themen. Unter *Angst & Sorgen* liegt *Schwere Gedanken* (Abschnitt 8).

```
   🙂 Mir geht es
   😌 Ich bin
   😴 Ich bin müde.
   🥳 Ich freue mich
   😟 Ich habe
   🫶 Ich fühle mich
   😐 Es geht so.
   🥱 Mir ist langweilig.
   -- Seite 2 --
   🤫 Ich brauche Ruhe.
   👥 Ich möchte Gesellschaft.
   💭 Ich vermisse
   😄 Das macht mir Spaß.
   🌡️ Wie es mir geht [T]  (14 Kacheln)
   😟 Angst & Sorgen [T]  (37 Kacheln: Schwere Gedanken)
   😤 Ärger & Frust [T]  (16 Kacheln)
   🤗 Nähe & Gesellschaft [T]  (21 Kacheln)
   -- Seite 3 --
   😴 Ruhe & Schlaf [T]  (93 Kacheln: Abends, Nachts, Morgens, Mittagsruhe)
   🗣️ Über Gefühle reden [T]  (13 Kacheln)
```

### 5.7 Plaudern ☕

Die Gesprächsformen des sozialen Alltags:

- begrüßen und verabschieden, nachfragen, Meinung sagen und Rat geben, sich mitfreuen, trösten, danken,
- vom eigenen Tag erzählen, über Alltag und Wetter reden, scherzen, zuhören,
- Fremde in Sie-Form ansprechen, ernste Gespräche führen.

```
   ❓ Wie geht es dir?
   💬 Erzähl mal!
   ➡️ Und dann?
   💬 Wie war
   📰 Was gibt es Neues?
   👋 Hallo & Tschüss [T]  (36 Kacheln)
   ❓ Fragen [T]  (23 Kacheln)
   💡 Meine Meinung [T]  (118 Kacheln: Mehr zur Meinung, Rat geben, Selbst bestimmen)
   -- Seite 2 --
   🥳 Mitfreuen & loben [T]  (29 Kacheln)
   🫂 Trösten & Sorgen [T]  (28 Kacheln)
   🙏 Danke & Verzeihung [T]  (28 Kacheln)
   🏙️ Über den Alltag [T]  (36 Kacheln)
   🏠 Von meinem Tag [T]  (26 Kacheln)
   🌦️ Wetter [T]  (23 Kacheln)
   😂 Humor [T]  (23 Kacheln)
   👂 Zuhören [T]  (11 Kacheln)
   -- Seite 3 --
   🤝 Mit Fremden [T]  (50 Kacheln: Kennenlernen)
   🕯️ Ernste Gespräche [T]  (16 Kacheln)
```

### 5.8 Familie & Freunde 👨‍👩‍👧

Vorn stehen die Personen. Jede Fotokachel öffnet ihre Personenseite, auf der alle Sätze für diese Person gesammelt sind.

- Für Menschen: anrufen, grüßen, einladen, „Wann hat … Geburtstag?“ und mehr.
- Für Tiere: füttern, streicheln, rauslassen, Tierarzt und mehr.

Dahinter folgen dieselben Sätze als Listen, in denen man die Person zuletzt wählt, und die Themen rund um Besuch,
Telefon, Kinder, Feste und Familienleben.

```
   👤 {name} [T]  (37 Kacheln)
   💬 Wie geht es
   🚪 Wann kommt
   🏠 Besuch [T]  (72 Kacheln: Gemeinsam essen)
   📞 Bitte ruf
   💌 Grüß bitte
   📖 Erzähl mir
   📞 Telefon & Nachrichten [T]  (96 Kacheln: Videoanruf, Nachrichten & Karten, Mehr zum Telefon)
   🧒 Kinder & Enkel [T]  (59 Kacheln: Mehr für Kinder)
   -- Seite 2 --
   🎉 Anlässe & Feste [T]  (115 Kacheln: Geburtstag, Feiertage, Geschenke, Trauer)
   ❓ Was macht
   💭 Ich vermisse
   ☎️ Hat jemand angerufen?
   ❤️ Ich hab dich lieb.
   🏡 Familienleben [T]  (50 Kacheln: Mehr aus der Familie)
   🏘️ Freunde & Nachbarn [T]  (23 Kacheln)
   🐾 Haustiere [T]  (31 Kacheln: Mit dem Tier sprechen)
   -- Seite 3 --
   💭 Ich denke oft an
```

### 5.9 Spielen 🎲

Die häufigsten Spielzüge stehen auf Seite 1: „Ich bin dran.“, „Du bist dran.“, Glück, Pech, gewonnen, noch eine Runde.

- *Hilfe beim Spielen* bittet ums Halten und Zeigen der Karten, um das Spielen einer bestimmten Karte („die zweite
  Karte von links“) und um Handreichungen wie den Würfelbecher.
- Die Themen dahinter decken Karten, Würfel, Brettspiele, Quiz, Kommentare, Spielwahl, Regeln und Punkte ab, ohne
  Markennamen.

```
   ☝️ Ich bin dran.
   👉 Du bist dran.
   🤲 Hilfe beim Spielen [T]  (57 Kacheln)
   🍀 Glück gehabt!
   😬 Pech gehabt!
   😅 Das war knapp!
   🏆 Ich habe gewonnen!
   🔁 Noch eine Runde!
   -- Seite 2 --
   🃏 Karten [T]  (48 Kacheln: Mehr zum Kartenspiel)
   🎲 Würfeln [T]  (51 Kacheln: Punkteblock)
   ♟️ Brett & Domino [T]  (23 Kacheln)
   ❓ Quiz & Rätsel [T]  (46 Kacheln: Mehr Ratespiele)
   💬 Kommentieren [T]  (37 Kacheln: Mehr Sprüche)
   🎲 Spiel aussuchen [T]  (44 Kacheln)
   📜 Regeln & Anfang [T]  (44 Kacheln: Mehr zu den Regeln)
   🏁 Punkte & Ende [T]  (31 Kacheln: Mehr zum Spielende)
   -- Seite 3 --
   ❓ Wer ist dran?
   🏁 Wer fängt an?
   👏 Gut gespielt!
   🎉 Du hast gewonnen → „Glückwunsch, du hast gewonnen!“
   📊 Wie steht es?
   ⚔️ Revanche!
   😄 Das hat Spaß gemacht.
```

### 5.10 Freizeit 📺

Fernsehen, Musik, Lesen, draußen und Fotos stehen vorn.

- *Erinnerungen* hilft beim Erzählen von früher: Kindheit, Arbeit, Familie, Reisen.
- *Interessen* bietet Gesprächsstoff über Nachrichten, Sport, Garten, Kochen, Glaube und Technik.

```
   📺 Fernsehen [T]  (49 Kacheln)
   🎵 Musik & Radio [T]  (35 Kacheln)
   📰 Lesen & Vorlesen [T]  (35 Kacheln)
   🌳 Nach draußen [T]  (88 Kacheln: Im Rollstuhl, Im Auto)
   📷 Fotos [T]  (39 Kacheln)
   🕰️ Erinnerungen [T]  (145 Kacheln: Kindheit & Jugend, Arbeit & Familie, Reisen & Wünsche, Erzählen)
   🌍 Interessen [T]  (132 Kacheln: Nachrichten & Politik, Sport, Garten & Natur, Kochen & Backen, Glaube, Technik)
   🥱 Mir ist langweilig.
   -- Seite 2 --
   ☕ Ausflug & Café [T]  (49 Kacheln: Mit Bedienung (Sie))
   🧶 Beschäftigung [T]  (17 Kacheln)
   🤝 Lass uns zusammen
   💡 Ideen? → „Hast du eine Idee, was wir machen können?“
   💬 Erzähl mir etwas.
   🙋 Ich möchte dabei sein.
   🚗 Bitte nehmt mich mit.
```

### 5.11 Alltag & Termine 🗓️

Orientierung in der Zeit und Organisatorisches.

- Auf Seite 1 steht unter anderem der Übergabesatz „Bevor du gehst: bitte Tablet, Getränk und Klingel in meine
  Reichweite.“.
- *An der Tür* ist in Sie-Form.
- *Gefahr im Haus* meldet Gasgeruch, Brandgeruch, auslaufendes Wasser und Stromausfall.

```
   🕒 Wie spät ist es?
   📅 Welcher Tag ist heute?
   📋 Was steht heute an?
   🚪 Wann kommt
   🙂 Es ist nicht dringend.
   ⏳ Es kann warten.
   📱 Reichweite vor dem Gehen → „Bevor du gehst: bitte Tablet, Getränk und Klingel in meine Reichweite.“
   🔙 Wann kommst du wieder?
   -- Seite 2 --
   🕒 Zeit & Datum [T]  (27 Kacheln: Wann?)
   📅 Termine [T]  (46 Kacheln: Friseur & Fußpflege)
   🧑‍⚕️ Pflegedienst [T]  (51 Kacheln: Übergabe, Mehr zum Pflegedienst)
   🧹 Haushalt [T]  (79 Kacheln: Wäsche, Großputz, Blumen & Balkon, Müll)
   🛒 Einkaufen [T]  (33 Kacheln)
   ✉️ Post & Geld [T]  (51 Kacheln: Papierkram, Geld)
   🚪 Haustür & Handwerker [T]  (68 Kacheln: An der Tür (Sie), Kaputt, Handwerker, Gefahr im Haus)
   🔍 Wo ist
   -- Seite 3 --
   ⏰ Bitte erinnere mich daran.
   ✍️ Bitte schreib das auf.
   🔔 Es klingelt an der Tür.
   📬 Ist Post gekommen?
```

### 5.12 Personen im Standardpaket

(ADR 0016 verweist auf diesen Abschnitt noch unter seiner früheren Nummer 5.9.)

Das Standardpaket enthält zwölf Platzhalter-Personen mit **Kürzeln statt Namen** und ohne Fotos (ADR 0016).
Bezugspersonen ersetzen sie im Optionsmenü durch Namen und Fotos, ergänzen weitere oder löschen sie. Kürzel bleiben
wie Namen in allen Fällen gleich, deshalb braucht kein Eintrag `dative` oder `accusative`. „Standardinhalt
wiederherstellen“ lässt die Personen unverändert (ADR 0031).

| Nr. | Kürzel | `id` | Art | Motiv (bis ein Foto da ist) |
|---|---|---|---|---|
| 1 | An | `an` | Mensch | 👤 |
| 2 | Sa | `sa` | Mensch | 👤 |
| 3 | In | `in` | Mensch | 👤 |
| 4 | Mi | `mi` | Mensch | 👤 |
| 5 | Ad | `ad` | Mensch | 👤 |
| 6 | Ke | `ke` | Mensch | 👤 |
| 7 | Se | `se` | Mensch | 👤 |
| 8 | Mc | `mc` | Mensch | 👤 |
| 9 | Em | `em` | Mensch | 👤 |
| 10 | He | `he` | Mensch | 👤 |
| 11 | Fr | `fr` | Tier (`animal: true`) | 🐾 |
| 12 | Sa | `sa-animal` | Tier (`animal: true`) | 🐾 |

```yaml
people:
  - id: an
    name: An
    emoji: "👤"
  # … weitere Menschen wie oben …
  - id: fr
    name: Fr
    animal: true
    emoji: "🐾"
  - id: sa-animal
    name: Sa
    animal: true
    emoji: "🐾"
```

- Die Reihenfolge ist die der Tabelle. Sie gilt in allen Listen und lässt sich im Optionsmenü ändern.
- „Sa“ kommt zweimal vor, einmal als Mensch und einmal als Tier. Die Einträge unterscheiden sich durch `id` und Motiv.
  In Listen mit `only: humans` oder `only: animals` erscheint jeweils nur einer davon, in den übrigen beide.
- Mit zwölf Personen beginnt *Familie & Freunde* mit zwölf Fotokacheln (eineinhalb Seiten bei 4×2). Die festen
  Kacheln wie „Wie geht es …“ folgen dahinter.

## 6. Klickbilanz

Gezählt bei 4×2 (8 Kacheln pro Seite), jeder Blätter-Klick zählt mit. Bei Wegen über Personen ist mit den zwölf
Standardpersonen gezählt.

| Aussage | Weg | Klicks |
|---|---|---|
| Ja / Nein / Klingel / Notfall | Panel | 1 |
| Danke. | Kurz gesagt › Danke | 2 |
| Bitte warte, ich tippe noch. | Gesprächshilfe › … | 2 |
| Ich muss auf die Toilette. | Hilfe & Pflege › … | 2 |
| Mir ist kalt. | Hilfe & Pflege › … | 2 |
| Ich habe Durst. | Essen & Trinken › … | 2 |
| Wie geht es dir? | Plaudern › … | 2 |
| Ich bin dran. | ▼ › Spielen › … | 3 |
| Wie spät ist es? | ▼ › Alltag & Termine › … | 3 |
| Ich habe Schmerzen im Rücken. | Schmerzen & Gesundheit › Ich habe Schmerzen › im Rücken | 3 |
| Die Schmerzen sind stark. | Schmerzen & Gesundheit › Die Schmerzen sind › stark | 3 |
| Kaffee mit Milch, bitte. | Essen & Trinken › Kaffee › mit Milch | 3 |
| Einen Pfefferminztee, bitte. | Essen & Trinken › Tee › Pfefferminz | 3 |
| Mir geht es schlecht. | Befinden & Gefühle › Mir geht es › schlecht | 3 |
| Bitte gib mir meine Brille. | Hilfe & Pflege › Bitte gib mir › meine Brille | 3 |
| Wie geht es <Person>? | Familie & Freunde › Fotokachel › Wie geht es …? | 3 (Person 1–8), 4 (ab Person 9) |
| Bitte ruf <Person> an. | Familie & Freunde › Fotokachel › Bitte ruf … an | 3 (Person 1–8), 4 (ab Person 9) |
| Die Schmerzen sind bei sechs von zehn. | Schmerzen & Gesundheit › Die Schmerzen sind › Von 0 bis 10 › sechs von zehn | 4 |
| Ich habe Druck auf der Brust. | Schmerzen & Gesundheit › Warnzeichen › ▼ › Druck auf der Brust | 4 |
| Ich möchte bitte fernsehen. | ▼ › Freizeit › Fernsehen › … | 4 |
| Wie geht es den Kindern? | Familie & Freunde › ▼ › Wie geht es › ▼ › den Kindern? | 5 |
| Bitte mach das Licht aus. | Hilfe & Pflege › ▼ › Zimmer & Licht › Licht › aus | 5 |
| Können Sie mir bitte helfen? | Plaudern › ▼ › ▼ › Mit Fremden › … | 5 |
| Ein Brot mit Käse, bitte. | Essen & Trinken › ▼ › Frühstück & Brot › Ein Brot › mit Käse | 5 |
| Ich habe Schmerzen in der Hüfte links. | Schmerzen & Gesundheit › Ich habe Schmerzen › ▼ › Beine & Füße › in der Hüfte › links | 6 |

Über den **Verlauf** im Panel lässt sich jeder schon gesprochene Satz mit zwei Klicks wiederholen.

## 7. Persönliche Ergänzungen (Vorlagen für den Admin-Modus)

Der Standard bleibt generisch. Diese Muster zeigen, wie Bezugspersonen ihn persönlich machen. Die Beispiele verwenden
Platzhalter in spitzen Klammern.

**Personen (Optionsmenü › Personen, ADR 0016).** Jede Person und jedes Haustier wird einmal angelegt: Name, Foto, bei
Bedarf die Fälle, Mensch oder Tier. Für den Anfang stehen zwölf Kürzel bereit (5.12), bei denen nur Name und Foto
nachzutragen sind. Danach erscheint der Eintrag automatisch an allen Stellen mit Platzhalter:

- als Fotokachel vorn in *Familie & Freunde*. Sie öffnet die Personenseite mit je 23 Sätzen für Menschen
  bzw. für Tiere,
- in *Familie & Freunde*: „Wie geht es …“, „Wann kommt …“, „Bitte ruf … an“, „Grüß bitte … von mir“,
  „Erzähl mir von …“, „Was macht …“, „Ich vermisse …“, „Ich denke oft an …“, „Ich möchte bitte mit … telefonieren“,
  „Bitte schreib …:“, „Hast du … getroffen?“, „Bitte bring beim nächsten Mal … mit“,
- in *Befinden & Gefühle*: „Ich vermisse …“, „Ich freue mich auf …“,
- in *Plaudern*: „Das freut mich für …“, „Ich bin stolz auf …“, „Ich mache mir Sorgen um …“, „Heute war … da“,
  „Heute hat … angerufen“, „An deiner Stelle würde ich mit … reden“,
- in *Hilfe & Pflege*: „Bitte hol …“,
- in *Schmerzen & Gesundheit*: „Bitte ruf … an“,
- in *Freizeit*: „Ich möchte bitte mit … spazieren gehen“, „Bitte zeig mir Fotos von …“, „Das ist …“,
  „Ich möchte dir von … erzählen“, „Erinnerst du dich an …“, „Ich möchte noch einmal … sehen“, „Ich bete für …“,
- in *Alltag & Termine*: „Wann kommt …“, „Wo ist …“, „Bitte erinnere mich an den Geburtstag von …“,
  „Bitte sag … Bescheid“, „Bitte bleib, bis … kommt“, „Futter für …“ auf dem Einkaufszettel (nur Tiere).

| Name | Dativ `{dative}` | Akkusativ `{accusative}` | Art | Hinweis |
|---|---|---|---|---|
| Oma | Oma | Oma | Mensch | Namen und Rufnamen bleiben gleich, die Fälle muss man nicht eintragen |
| unser Hund | unserem Hund | unseren Hund | Tier | Bezeichnungen mit Artikel brauchen die Fälle |

Die Reihenfolge der Personenliste gilt überall. Die wichtigsten Personen stehen zuerst, weil jede Person die Listen
um einen Platz verlängert.

**Weitere Muster**

- *Lieblingsgetränk:* unter „Kaffee …“ oder „Tee …“ eine Ergänzung vorn einfügen (z. B. eine bestimmte Sorte).
  „wie immer, bitte.“ bleibt als Abkürzung.
- *Sendungen, Lieder, Hörbücher:* unter „Ich möchte …“ in *Freizeit › Fernsehen* bzw. *Musik & Radio* vorn einfügen,
  z. B. „<Sendung> sehen.“
- *Orte:* unter *Freizeit › Nach draußen* oder *Ausflug & Café*.
- *Gegenstände:* unter *Hilfe & Pflege* › „Bitte gib mir …“ und *Suchen & Aufräumen* › „Wo ist …“.
- *Spiele:* unter *Spielen › Spiel aussuchen* die Spiele vorn einfügen, die tatsächlich gespielt werden.
- *Weitere Sätze über Personen:* einmal auf der Personenseite (`{name}` unter *Familie & Freunde*) ergänzen. Sie gelten
  dann für alle Personen.
- *Häufiges nach vorn:* Was im Alltag oft gebraucht wird, rückt auf die ersten sechs Plätze seiner Ebene.
  Was nie gebraucht wird, darf gelöscht werden. Löschen ist leichter als Anlegen.

## 8. Heikle Inhalte, bewusst enthalten

Einige Kacheln betreffen ernste Lagen. Sie stehen im Standard, weil die Person sie sonst nicht äußern könnte. Sie sind
so einsortiert, dass man sie nicht versehentlich auslöst. Jede davon lässt sich im Admin-Modus entfernen.

- **Warnzeichen** (*Schmerzen & Gesundheit › Warnzeichen*): plötzliche Schwäche, Sprach- und Sehstörungen,
  Brustschmerz, Atemnot, Blut. Die Kacheln beschreiben, was die Person bemerkt, und stellen keine Diagnose.
  Den Notruf löst weiterhin der Notfall-Knopf im Panel aus.
- **Sofortsignale bei der Pflege** (*Hilfe & Pflege*, erste Ebene und *Bei der Pflege*): „Stopp, das tut weh.“,
  „Bitte langsam.“, „Bitte warte kurz.“
- **Beschwerde und Schutz** (*Schmerzen & Gesundheit › Mitbestimmen › Beschwerde & Schutz*): „Ich wurde nicht gefragt.“,
  „Jemand hat mir wehgetan.“, „Ich habe Angst vor einer bestimmten Person.“, „Ich möchte von dieser Person nicht mehr
  gepflegt werden.“
- **Schwere Gedanken** (*Befinden & Gefühle › Angst & Sorgen › Schwere Gedanken*): „Ich denke oft an den Tod.“ und
  „Manchmal möchte ich nicht mehr leben.“ Daneben stehen „Ich brauche jemanden zum Reden.“ und „Ich möchte psychologische
  Unterstützung.“
  - Wer nicht sprechen kann, soll auch solche Gedanken mitteilen können.
  - Die Kacheln liegen vier Ebenen tief (sechs Klicks). Ein Fehlgriff ist dadurch unwahrscheinlich.
  - Bezugspersonen sollten wissen, dass es sie gibt, und können sie entfernen, wenn sie nicht passen.

## 9. Bewusst nicht im Standardinhalt

- Namen, Fotos und Beziehungen konkreter Personen (öffentliches Repository). Das Standardpaket enthält nur Kürzel
  als Platzhalter (5.12).
- Konkrete Diagnosen, Medikamentennamen, Hilfsmittel einer bestimmten Person.
- **Aussagen mit großer Tragweite:**
  - Wiederbelebung, Patientenverfügung, „nicht ins Krankenhaus“, Ablehnung einer bestimmten Behandlung.
  - Sie gehören, wenn gewünscht, in die persönliche Konfiguration und werden mit der Person selbst formuliert.
  - *Mitbestimmen* enthält nur Allgemeines wie „Ich möchte wissen, was gemacht wird.“ und „Ich brauche Bedenkzeit.“.
- Markennamen (Sender, Produkte, Spiele).
- Eine vollständige Sie-Form. Sie steht nur dort, wo man Fremde oder Fachleute anspricht (Abschnitt 2).
- Eine Buchstabentafel. Freitext läuft über „anderes…“ und die Tastatur (ADR 0028).

## 10. Entscheidungen zum Entwurf

Themenkacheln, `sentence` auf tieferen Ebenen ([ADR 0015](adr/0015-kacheln-ohne-sprachausgabe.md)) und Personen
([ADR 0016](adr/0016-personen-und-platzhalter.md)) sind entschieden, ebenso getrennte Felder für Anzeige und
Sprache ([ADR 0017](adr/0017-yaml-schema-label-text-englisch.md)). Die übrigen Fragen des ersten Entwurfs sind so
entschieden:

1. **Markierung „führt weiter“:** Die App zeigt an jeder Kachel mit Unterkacheln automatisch „…“
   ([ADR 0018](adr/0018-weiterfuehrende-kacheln-auslassungspunkte.md)).
2. **Höflichkeit:** Jeder Wunsch enthält genau einmal „bitte“, nur im gesprochenen `text` (Sprachregeln in Abschnitt 2).
3. **Ganzer Satz am Ende:** Am Pfadende wird der ganze Satz statt des letzten Bausteins gesprochen
   ([ADR 0019](adr/0019-ganzer-satz-am-pfadende.md)).
4. **Rückkehr zur Startseite:** Es bleibt bei ADR 0012, nach jedem Satz geht es zurück zur Startseite.
   - Denselben Satz wiederholt „Nochmal sagen“ mit einem Klick, frühere Sätze holt der Verlauf mit zwei.
   - Mögliche spätere Erweiterung, falls der Alltag es zeigt: ein Feld (etwa `stay: true`) an einzelnen Themen wie
     *Spielen* oder *Beim Essen*, nach dem die App dort in der Ebene bleibt.
5. **Umfang:** Der Standard ist umfangreich. Der erste Entwurf hatte rund 950 Kacheln, nach der Überarbeitung sind es
   rund 5000.
   - Löschen ist im Admin-Modus leichter als Anlegen.
   - Häufiges steht vorn, höchstens drei Seiten pro Ebene.
6. **Startseite:** elf Themen in der Reihenfolge aus Abschnitt 4. Mit der Person wird geprüft, ob sie die Themen auf
   Anhieb findet und ob die ersten Plätze stimmen.
7. **Editor-Komfort:** Gleiche Ergänzungslisten stehen im Paket als vollständige Kopien, ohne Verweise (ADR 0017).
   Eine Funktion „Kachel duplizieren“ im Editor gibt es vorerst nicht. Sie bleibt eine mögliche spätere Erweiterung.
8. **Farben:** helle, neutrale Kacheln, die Themenfarbe erscheint als Rand oder Streifen
   ([ADR 0020](adr/0020-helle-kacheln-farbiger-rand.md)). Die Farbwerte sind weiter Vorschläge bis zum Prototyp.
