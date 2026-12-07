# Standardinhalt: Struktur und Vokabular

> Umgesetzt in `shared/src/commonMain/resources/default-content/de/content.yaml`. Eine englische Übersetzung mit
> demselben Baum liegt in `default-content/en/content.yaml` ([ADR 0025](adr/0025-zweisprachigkeit.md)); sie wird
> nicht automatisch nachgezogen, wenn sich der deutsche Inhalt ändert.
>
> **Status: Entwurf zur Abstimmung.** Grundlage für das mitgelieferte Standardpaket ([ADR 0011](adr/0011-persistenz-dateibasiert.md)).
> Der Inhalt ist generisch: keine Namen, keine Diagnosen, keine Personenbezüge. Personen sind nur als Kürzel
> vorbereitet (5.9). Persönliches ergänzen Bezugspersonen
> im Admin-Modus (Abschnitt 7). Die Gliederung setzt Themenkacheln voraus, also Kacheln
> mit dem Feld `speak: false` ([ADR 0015](adr/0015-kacheln-ohne-sprachausgabe.md)).
> Personen werden zentral im Optionsmenü angelegt und über Platzhalter eingesetzt
> ([ADR 0016](adr/0016-personen-und-platzhalter.md)). Feldnamen und Schema: [ADR 0017](adr/0017-yaml-schema-label-text-englisch.md).

## 1. Leitlinien

1. **Finden geht vor Sparen.** Die Startseite gliedert nach Themen, die man ohne Nachdenken zuordnet
   („Durst? → Essen & Trinken“). Erst darunter werden Sätze aus Bausteinen gebaut.
2. **Klickbudget**
   - **1 Klick:** Ja, Nein, Klingel, Notfall, Verlauf, Startseite (Panel, [ADR 0013](adr/0013-bildschirmaufbau.md)). Sie kommen im Baum nicht vor.
   - **2 Klicks:** die häufigsten Aussagen (Thema → Aussage).
   - **3 Klicks:** Kombinationen (Thema → Satzanfang → Ergänzung).
   - **4–5 Klicks:** Spezielles (Seite des Körpers, Teesorte, Brotbelag, Sie-Form).
   - Ein Blätter-Klick (▼) zählt mit. Deshalb stehen Themen möglichst auf Seite 1 ihrer Ebene.
3. **Reihenfolge nach Häufigkeit.** Die ersten **6** Kacheln jeder Ebene sind die wichtigsten (passt auch bei 3×2),
   Kachel 7 und 8 die nächsten (4×2). Seltenes kommt auf Seite 2 und 3. Mehr als drei Seiten pro Ebene gibt es nicht.
4. **Teilschritte tragen schon die Botschaft.** Teilschritte werden gesprochen ([ADR 0012](adr/0012-bedienung-und-sprachausgabe.md)).
   Nach „Kaffee …“ weiß das Gegenüber schon Bescheid, die letzte Ebene präzisiert nur noch.
5. **Joker statt Vollständigkeit.** Viele Listen enden mit „etwas anderes“ oder „ich zeige es dir“. Dann fragt das
   Gegenüber nach, und die Antwort kommt per Ja/Nein aus dem Panel. Der Baum muss nicht jede Sorte kennen.
6. **Selbstbestimmung und Würde.** Aussagen wie „Ich möchte das selbst entscheiden.“, „Ich verstehe alles, ich kann
   nur schwer sprechen.“ und „Lass mir bitte Zeit.“ gehören zum Standard. Pflegethemen sind knapp und sachlich formuliert.
7. **Redundanz ist erlaubt.** Eine Aussage darf an zwei Stellen stehen, wenn man sie an beiden natürlich sucht
   (z. B. „Wann kommt …“ unter *Gespräch & Fragen* und unter *Familie & Menschen*).
8. **Generisch und erweiterbar.** Der Standard deckt den Alltag ab. Lieblingsgetränke, Sendungen und Orte kommen im
   Admin-Modus dazu und stehen dann vorn in ihrer Ebene.
9. **Personen nur einmal anlegen.** Familie, Freunde und Haustiere werden im Optionsmenü einmal angelegt (ADR 0016).
   Der Standard enthält an allen passenden Stellen Platzhalter, dort erscheinen **immer alle** Personen automatisch
   mit Foto. Das Standardpaket bringt zwölf Platzhalter-Personen mit Kürzeln mit (5.9). Ohne Personen bleiben diese
   Stellen unsichtbar.

## 2. Kachelarten und Sprachregeln

| Art | Wirkung | Beispiel |
|---|---|---|
| **Thema** | öffnet die nächste Ebene, wird nicht gesprochen (`speak: false`, ADR 0015) | *Essen & Trinken* |
| **Aussage** | Ende des Pfads, der Text ist ein ganzer Satz | „Ich habe Durst.“ |
| **Satzanfang** | öffnet Ergänzungen, der Text ist der Anfang des Satzes | „Ich habe Schmerzen“ → „im Rücken.“ |
| **Ding + Ergänzung** | erst der Gegenstand, dann der Wunsch | „Kaffee“ → „mit Milch, bitte.“ |
| **Abweichende Beschriftung** | `label` zeigt eine Kurzform, `text` spricht den vollen Baustein (ADR 0017) | „Kaffee …“ spricht „eine Tasse Kaffee“ |
| **Ganzer Satz** (`sentence`) | gesprochen wird nur dieser Satz, der Pfad davor entfällt | „Pfefferminz“ unter „Tee …“ spricht „Einen Pfefferminztee, bitte.“ |
| **Joker** | offenes Ende, Gegenüber fragt nach | „etwas anderes.“, „hier, ich zeige es dir.“ |
| **Personen-Platzhalter** | erscheint einmal je Person, mit Foto und passendem Fall (ADR 0016) | „Wie geht es“ → „{dative}?“ ergibt „Wie geht es Oma?“ |

**Sprachregeln für Bausteine**

- Jede Kachel hat ein `label` (Anzeige) und einen `text` (Sprache), ADR 0017. Im Baum unten steht der gesprochene
  `text`. Das `label` ist gleich, außer wo `Label → „Text“` notiert ist, und ohne das „bitte“ der Wünsche
  (siehe Höflichkeit unten). Weitere Kurzformen für Labels legen wir beim Anlegen des Pakets fest.
- Die App fügt die `text`-Bausteine mit einem Leerzeichen zusammen und schreibt den ersten Buchstaben groß.
  **Jede erreichbare Kombination muss ein korrekter Satz sein**, ohne weitere Hilfe der App.
- Nur die letzte Kachel trägt das Satzzeichen (`.` `?` `!`). Satzanfänge tragen im `text` kein Satzzeichen.
  Kacheln mit Unterkacheln zeigt die App automatisch mit „…“ an (ADR 0018). Im `label` steht es nicht.
- Ergänzungen beginnen klein, außer bei Nomen.
- Ding-Kacheln bekommen als erste Ergänzungen den schlichten Abschluss: „bitte.“ und „wie immer, bitte.“
  („Kaffee wie immer, bitte.“). „Wie immer“ lässt sich persönlich deuten, ohne dass es im Repository steht.
- **Höflichkeit:** Jeder Wunsch an das Gegenüber enthält **genau einmal „bitte“**, und zwar nur im gesprochenen
  `text`. Das `label` bleibt kurz: Die Kachel zeigt „mit Milch“, gesprochen wird „Kaffee mit Milch, bitte.“
  - Steht „bitte“ schon im Satzanfang („Bitte gib mir …“, „Kannst du mir bitte …“, „Zeig mir bitte …“), wiederholt
    die Ergänzung es nicht.
  - Sonst endet die letzte Kachel auf „, bitte.“. Steht der ganze Satz auf einer Kachel, steht „bitte“ dort, wo es
    natürlich klingt („Ein Glas Wasser, bitte.“, „Grüß Oma bitte von mir.“).
  - Wünsche sind Bitten, etwas zu geben, zu bringen, zu holen, zu machen oder zu verstellen, und Bitten um Hilfe.
    Das gilt auch in der Form „Ich möchte …“, „Ich hätte gern …“ und „Ich brauche …“. Sie stehen vor allem in
    *Hilfe & Pflege*, *Essen & Trinken* und *Freizeit*.
  - **Ohne „bitte“** bleiben: Aussagen über sich und Gefühle (*Befinden & Gefühle*), Schmerzen und Beschwerden,
    alles Dringende („Ich muss auf die Toilette.“, „den Notarzt!“, der Bereich *Toilette*), Fragen, Grüße, Meinungen,
    Einladungen und Gesprächsanstöße („Setz dich zu mir.“, „Erzähl mal!“), Grenzen und Selbstbestimmung
    („Ich möchte allein sein.“, „Ich möchte das selbst machen.“) sowie Sätze, in denen „bitte“ unnatürlich klingt
    („Ich habe Lust auf Kuchen.“).
- Beschriftungen sind kurz: Richtwert höchstens etwa 25 Zeichen beziehungsweise zwei Zeilen. Ist der gesprochene Text
  länger, bekommt die Kachel ein kürzeres `label`.
- Personen stehen nie fest im Baum, sondern als Platzhalter: `{name}` (Nominativ), `{dative}` (Dativ), `{accusative}` (Akkusativ).
  Jeder Satz mit Platzhalter muss für eine einzelne Person oder ein einzelnes Tier stimmen (Einzahl). Sätze, die nur
  für Menschen oder nur für Tiere passen, tragen `only: humans` bzw. `only: animals`.
- **Reihenfolge in Listen mit Platzhalter:** Die Position des Platzhalters in der YAML legt fest, wo die Personen
  erscheinen (ADR 0017). Im Standard gilt: zuerst die Anrede an das Gegenüber („dir?“, „euch?“), dann die Personen,
  dann die Gruppen („der Familie?“, „den Kindern?“ …), dann die übrigen festen Kacheln. Bei vielen Personen rücken
  die Gruppen auf spätere Seiten. Ausnahme sind Listen, in denen Wichtigeres vorgeht (z. B. „den Notarzt!“ unter
  *Arzt & Medikamente*).
- Anrede: **du** (Familie, vertraute Pflege). Für Fremde gibt es eine kleine Sammlung in Sie-Form (5.6).
- Der Text ist in der Ich-Form ohne grammatisches Geschlecht formuliert („Ich bin müde.“), damit er für alle passt.

## 3. Bedarfssammlung mit Fundort

Die Sammlung zeigt, was eine ältere, geistig fitte Person im Alltag typischerweise sagen möchte, und wo es im Baum
liegt. Sie dient auch als Nachschlagetabelle „Wo finde ich …?“ für Bezugspersonen.

| Bereich | Typische Anliegen | Fundort |
|---|---|---|
| Kurze Antworten | Moment, Danke, weiß nicht, vielleicht, genau, nochmal, falsch gedrückt, später | Kurz gesagt |
| Gesprächssteuerung | etwas sagen wollen, noch nicht fertig, Zeit lassen, Ja/Nein-Fragen, „verstehe alles“ | Kurz gesagt › Gesprächshilfe |
| Trinken | Durst, Wasser, Kaffee, Tee, Saft, Milch, warm/kalt, Bier, Wein | Essen & Trinken |
| Essen | Hunger, Lust auf …, Brot und Belag, Ei, Obst, Süßes, warme Gerichte | Essen & Trinken |
| Beim Essen | schmeckt, mehr/weniger, zu heiß, schneiden, Besteck, Salz, verschluckt, satt | Essen & Trinken › Beim Essen |
| Toilette | muss, dringend, fertig, Hilfe, frische Wäsche, Missgeschick | Hilfe & Pflege (und › Körperpflege › Toilette) |
| Lage und Bewegung | aufstehen, hinlegen, umdrehen, Kissen, Kopfteil, unbequem, etwas drückt | Hilfe & Pflege › Liegen & Sitzen |
| Temperatur | kalt, warm, Decke, Jacke, Socken, Fenster, Heizung, es zieht | Hilfe & Pflege |
| Körperpflege, Kleidung | waschen, Zähne, Haare, Nase, eincremen, an- und ausziehen, „selbst machen“ | Hilfe & Pflege › Körperpflege |
| Dinge reichen | Brille, Taschentuch, Telefon, Fernbedienung, Zeitung, Decke | Hilfe & Pflege › Bitte gib mir |
| Zimmer und Geräte | Licht, Fenster, Heizung, Vorhang, Tür, Fernseher, Tablet, zu hell, zu laut | Hilfe & Pflege › Zimmer & Licht |
| Schmerzen | wo, wie stark, wie (stechend, drückend …), Skala 1–10, besser/schlimmer | Schmerzen & Beschwerden |
| Beschwerden | übel, schwindelig, schlecht Luft, Husten, verschluckt, juckt, schwach, Fieber | Schmerzen & Beschwerden |
| Arzt und Medikamente | Medikamente, schon genommen?, Arzt anrufen, erklären lassen | Schmerzen & Beschwerden › Arzt & Medikamente |
| Befinden | gut, schlecht, besser als gestern | Befinden & Gefühle › Mir geht es |
| Gefühle | froh, traurig, wütend, Angst, Sorgen, Spaß, Langeweile, einsam, freue mich, vermisse | Befinden & Gefühle |
| Ruhe und Schlaf | müde, schlafen, nicht schlafen können, wecken, Licht und Tür in der Nacht | Befinden & Gefühle › Ruhe & Schlaf |
| Nähe | Hand halten, in den Arm nehmen, bleib bei mir, allein sein, hab dich lieb | Befinden & Gefühle › Über Gefühle reden |
| Begrüßen | Hallo, Guten Morgen, Tschüss, Gute Nacht, komm gut nach Hause | Gespräch & Fragen › Hallo & Tschüss |
| Plaudern | Neues, Tag, Wetter, Wochenende, Gäste bewirten | Gespräch & Fragen › Plaudern |
| Fragen | was ist los, warum, wer, wohin, erklären | Gespräch & Fragen › Fragen |
| Zeit und Termine | Uhrzeit, Tag, Datum, Termine, „Wann kommt …“, „Denk an …“ | Gespräch & Fragen › Zeit & Termine |
| Suchen | Wo ist meine Brille, mein Telefon … | Gespräch & Fragen › Wo ist |
| Meinung, Selbstbestimmung | gut finden, anderer Meinung, selbst entscheiden, umentschieden | Gespräch & Fragen › Meine Meinung |
| Anlässe | Geburtstag, Feiertage, Gute Besserung, Beileid, Prost | Gespräch & Fragen › Glückwünsche |
| Fremde | Sie-Form, Geduld, „Sprechen Sie mit mir“ | Gespräch & Fragen › Mit Fremden |
| Familie, Freunde | Wie geht es …, Wann kommt …, anrufen, grüßen, holen, vermissen, erzählen lassen | Familie & Menschen (Personenseite und Listen), dazu Platzhalter in anderen Themen |
| Haustiere | wie geht es, Futter, streicheln, zu mir bringen | Familie & Menschen (Personen mit `animal: true`) |
| Besuch | schön, dass du da bist, bleib noch, wann kommst du wieder, kein Besuch | Familie & Menschen › Besuch |
| Fernsehen | an/aus, laut/leise, Art der Sendung, Untertitel | Freizeit › Fernsehen |
| Musik und Radio | Musikrichtung, Hörbuch, lauter/leiser, singen | Freizeit › Musik & Radio |
| Lesen | vorlesen, Zeitung, Post, umblättern, Schrift zu klein | Freizeit › Lesen |
| Draußen | spazieren, Garten, Café, Kirche, Kleidung, die Sonne blendet | Freizeit › Nach draußen |
| Spiele | Karten, Brettspiel, du bist dran, noch eine Runde | Freizeit › Spiele |
| Erinnerungen | Fotos, früher, weißt du noch | Freizeit › Fotos & Erinnerungen |
| Telefon | anrufen, Videoanruf, Nachricht vorlesen | Freizeit › Telefon (und Familie & Menschen) |
| Gesellschaft | setz dich zu mir, Langeweile, gemeinsam etwas tun | Freizeit |

## 4. Startseite

Acht Themen, ausschließlich Themenkacheln. Reihenfolge von oben links nach unten rechts:

```
┌──────────────────┬──────────────────┬──────────────────┬──────────────────┐
│  Kurz gesagt     │  Hilfe & Pflege  │  Schmerzen &     │  Essen & Trinken │
│                  │                  │  Beschwerden     │                  │
├──────────────────┼──────────────────┼──────────────────┼──────────────────┤
│  Befinden &      │  Gespräch &      │  Familie &       │  Freizeit        │
│  Gefühle         │  Fragen          │  Menschen        │                  │
└──────────────────┴──────────────────┴──────────────────┴──────────────────┘
```

| Nr. | Thema | Emoji | Farbe (Vorschlag) | Inhalt in Kürze |
|---|---|---|---|---|
| 1 | Kurz gesagt | 💬 | Grau-Blau | Antworten, Höflichkeit, Gesprächshilfe |
| 2 | Hilfe & Pflege | 🤲 | Blau | Toilette, Lage, Temperatur, Pflege, Dinge, Zimmer |
| 3 | Schmerzen & Beschwerden | 🤕 | Orange (Rot bleibt dem Notfall vorbehalten) | Schmerzort, Stärke, Beschwerden, Arzt |
| 4 | Essen & Trinken | 🍽️ | Grün | Durst, Hunger, Getränke, Essen, beim Essen |
| 5 | Befinden & Gefühle | 🙂 | Gelb | Mir geht es, Ich bin, Gefühle, Ruhe & Schlaf |
| 6 | Gespräch & Fragen | 🗨️ | Violett | Begrüßen, Plaudern, Fragen, Zeit, Meinung, Anlässe |
| 7 | Familie & Menschen | 👨‍👩‍👧 | Rosa | Wie geht es …, anrufen, grüßen, Besuch |
| 8 | Freizeit | 📺 | Türkis | Fernsehen, Musik, Lesen, draußen, Spiele, Fotos |

- Bei 3×2 liegen *Familie & Menschen* und *Freizeit* auf Seite 2. Die Reihenfolge lässt sich im Admin-Modus ändern.
- Unterkacheln tragen die Farbe ihres Themas (im Paket ausdrücklich gesetzt). Die Farbe erscheint als Rand oder
  Streifen auf einer hellen Kachel (ADR 0020). Die endgültigen Farbwerte werden im Prototyp festgelegt.
- Warum Themen und nicht Satzanfänge („Ich möchte …“, „Ich habe …“) auf der Startseite: siehe ADR 0015.

**Beispiel für einen Ablauf:** Die Person tippt *Essen & Trinken* (nichts wird gesprochen, die Kopfleiste zeigt das
Thema zur Orientierung), dann „Kaffee“ (gesprochen: „Kaffee“), dann „mit Milch“ (gesprochen: „Kaffee mit Milch, bitte.“).
Danach kehrt die App zur Startseite zurück.

## 5. Die Themen im Detail

**Notation**

```
Name [T]            Themenkachel (speak: false): öffnet die nächste Ebene, wird nicht gesprochen
Satzanfang …        öffnet Ergänzungen, ist Teil des Satzes ("…" zeigt die App automatisch, ADR 0018)
Aussage.            Ende des Pfads: der Satz aus allen Bausteinen wird gesprochen
Label → „Text“      Kachel zeigt „Label“, gesprochen wird „Text“ (label und text verschieden)
Label ⇒ „Satz.“     gesprochen wird nur dieser ganze Satz, der Pfad davor entfällt (Feld sentence)
{name} {dative} {accusative}
                    Personen-Platzhalter: an dieser Stelle erscheint je Person eine Kachel (ADR 0016)
[nur Menschen]      Kachel erscheint nur für Menschen (only: humans), entsprechend [nur Tiere] (only: animals)
-- Seite 2 --       ab hier nächste Seite (bei 4×2, also 8 Kacheln pro Seite)
```

Seitenumbrüche sind **ohne Personen** gezählt. Jede Person verschiebt die Kacheln hinter ihrem Platzhalter um einen
Platz. Mit den zwölf Standardpersonen (5.9) kommen an jedem Platzhalter 12 Kacheln dazu, bei [nur Menschen] 10.

Emojis sind Vorschläge für die ersten beiden Ebenen und werden beim Anlegen gegen OpenMoji geprüft
([ADR 0008](adr/0008-openmoji-als-emoji-grafiken.md)). Tiefere Ebenen bekommen ihre Motive erst im Paket.

### 5.1 Kurz gesagt 💬

Das häufigste Thema im Gespräch. Ja und Nein liegen im Panel. Hier stehen die Antworten dazwischen und die Hilfen,
die ein Gespräch mit Sprachausgabe flüssiger machen.

```
Kurz gesagt [T]
   ⏳ Moment, bitte.
   🙏 Danke.
   🤷 Ich weiß nicht.
   🤔 Vielleicht.
   👍 Genau.
   🔁 Sag das bitte noch einmal.
   ↩️ Falsch gedrückt, Entschuldigung.
   🗣️ Gesprächshilfe [T]
      Ich möchte etwas sagen.
      Warte, ich bin noch nicht fertig.
      Lass mir bitte Zeit.
      Frag mich bitte mit Ja oder Nein.
      Das meine ich nicht.
      Fast richtig.
      Ich zeige es dir.
      Ich verstehe alles → „Ich verstehe alles, ich kann nur schwer sprechen.“
      -- Seite 2 --
      Ich habe dich nicht verstanden.
      Bitte sprich lauter.
      Bitte sprich langsamer.
      Es geht um etwas anderes.
      Lass uns über etwas anderes reden.
      Rate mal.
      Es ist wichtig.
      Es ist nicht so wichtig.
   -- Seite 2 --
   Ja, bitte.
   Nein, danke.
   Gern.
   Es ist dringend!
   So ist es gut.
   Entschuldigung.
   In Ordnung.
   Später.
   -- Seite 3 --
   Jetzt nicht.
   Das stimmt nicht.
   Wirklich?
   Ach so.
   Toll!
   Schade.
   Oh nein!
   Das ist lustig!
```

### 5.2 Hilfe & Pflege 🤲

Alles, wobei das Gegenüber anpacken soll. Die zwei dringendsten Anliegen (Toilette, Hilfe) und die Temperatur stehen
direkt auf Seite 1.

```
Hilfe & Pflege [T]
   🚽 Ich muss auf die Toilette.
   🙋 Kannst du mir bitte helfen?
   🥶 Mir ist kalt.
   🥵 Mir ist zu warm.
   🛋️ Liegen & Sitzen [T]
      Ich möchte …
         aufstehen, bitte.
         mich hinsetzen, bitte.
         mich hinlegen, bitte.
         aufrecht sitzen, bitte.
         ins Bett, bitte.
         in den Sessel, bitte.
         an den Tisch, bitte.
         mich etwas bewegen, bitte.
         -- Seite 2 --
         in den Rollstuhl, bitte.
         ans Fenster, bitte.
         ein paar Schritte gehen, bitte.
         die Beine hochlegen, bitte.
      Ich sitze unbequem.
      Ich liege unbequem.
      Etwas drückt.
      Bitte dreh mich …
         auf die linke Seite.
         auf die rechte Seite.
         auf den Rücken.
      Ich bin heruntergerutscht.
      Bitte rück das Kissen zurecht.
      Das Kopfteil …
         höher, bitte.
         tiefer, bitte.
      -- Seite 2 --
      Das Bett …
         höher, bitte.
         tiefer, bitte.
      Bitte deck mich zu.
      Bitte deck mich auf.
      So ist es gut.
   👓 Bitte gib mir …
      meine Brille.
      ein Taschentuch.
      etwas zu trinken.
      das Telefon.
      die Fernbedienung.
      die Decke.
      das Kissen.
      die Zeitung.
      -- Seite 2 --
      mein Buch.
      meine Tasche.
      mein Hörgerät.
      einen Kamm.
      die Creme.
      meine Uhr.
      meine Jacke.
      das da, ich zeige es dir.
   💡 Zimmer & Licht [T]
      Das Licht an, bitte.
      Das Licht aus, bitte.
      Das Fenster …
         auf, bitte.
         zu, bitte.
         kippen, bitte.
      Die Heizung …
         an, bitte.
         aus, bitte.
         wärmer, bitte.
         kälter, bitte.
      Den Vorhang …
         auf, bitte.
         zu, bitte.
      Die Tür …
         auf, bitte.
         zu, bitte.
         einen Spalt offen, bitte.
      Das Tablet …
         näher, bitte.
         weiter weg, bitte.
         lauter, bitte.
         leiser, bitte.
         aufladen, bitte.
      Es ist zu hell.
      -- Seite 2 --
      Den Fernseher …
         an, bitte.
         aus, bitte.
         lauter, bitte.
         leiser, bitte.
      Die Rollläden …
         hoch, bitte.
         runter, bitte.
      Das Licht …
         heller, bitte.
         dunkler, bitte.
      Es ist zu dunkel.
      Es ist zu laut.
      Es zieht.
      Mir ist etwas heruntergefallen.
   🧼 Körperpflege [T]
      Ich möchte …
         mich waschen, bitte.
         duschen, bitte.
         baden, bitte.
         mir die Zähne putzen, bitte.
         mich frisch machen, bitte.
         mich umziehen, bitte.
         mich eincremen, bitte.
         mich rasieren, bitte.
      Kannst du mir bitte …
         die Nase putzen?
         den Mund abwischen?
         die Haare kämmen?
         die Brille putzen?
         beim Anziehen helfen?
         die Lippen eincremen?
         die Nägel schneiden?
         die Zähne putzen?
      Bitte zieh mir …
         eine Jacke an.
         Socken an.
         die Schuhe an.
         die Schuhe aus.
         etwas Warmes an.
         die Jacke aus.
      Toilette [T]
         Ich muss auf die Toilette.
         Es ist dringend.
         Ich bin fertig.
         Ich brauche Hilfe auf der Toilette.
         Bitte lass mich kurz allein.
         Bitte mach die Tür zu.
         Ich brauche frische Wäsche.
         Mir ist ein Missgeschick passiert.
      Das Wasser ist …
         zu heiß.
         zu kalt.
         gut so.
      Ich möchte das selbst machen.
      Bitte vorsichtig.
      Das tut weh.
      -- Seite 2 --
      Das kratzt.
      Das ist zu eng.
      So ist es gut.
   -- Seite 2 --
   Ich hätte gern …
      eine Decke, bitte.
      eine Jacke, bitte.
      warme Socken, bitte.
      eine Wärmflasche, bitte.
      einen Schal, bitte.
      etwas Leichteres zum Anziehen, bitte.
   Bitte hol …
      {accusative}.                      [nur Menschen]
      jemanden.
   Bitte bleib kurz bei mir.
   Bitte lass mich kurz allein.
   Mir ist etwas heruntergefallen.
   So ist es gut.
```

### 5.3 Schmerzen & Beschwerden 🤕

Getrennt von *Hilfe & Pflege*, damit Schmerzen immer in 3 Klicks benannt sind. Der Notfall-Button im Panel bleibt
der schnellste Weg in einer akuten Lage. Hier geht es ums **Beschreiben**.

```
Schmerzen & Beschwerden [T]
   🤕 Ich habe Schmerzen …
      im Kopf.
      im Bauch.
      im Rücken.
      in der Brust.
      im Bein …
         links.
         rechts.
         links und rechts.
      im Arm …
         links.
         rechts.
         links und rechts.
      im Nacken.
      hier, ich zeige es dir.
      -- Seite 2 --
      in der Hüfte …              (links. / rechts. / links und rechts.)
      im Knie …                   (dto.)
      im Fuß …                    (dto.)
      in der Hand …               (dto.)
      in der Schulter …           (dto.)
      im Hals.
      im Mund.
      beim Schlucken.
      -- Seite 3 --
      beim Atmen.
      an den Zähnen.
      in den Augen.
      in den Ohren.
      beim Liegen.
      beim Sitzen.
      beim Bewegen.
      überall.
   📊 Die Schmerzen sind …
      leicht.
      stark.
      sehr stark.
      besser.
      schlimmer.
      wieder da.
      weg.
      bei …
         eins von zehn.
         zwei von zehn.
         … (bis)
         zehn von zehn.
      -- Seite 2 --
      stechend.
      drückend.
      brennend.
      ziehend.
      pochend.
      dumpf.
      wie vorhin.
      kaum auszuhalten.
   🤢 Mir ist übel.
   😵 Mir ist schwindelig.
   😮‍💨 Ich bekomme schlecht Luft.
   🤮 Ich muss mich übergeben.
   🩹 Weitere Beschwerden [T]
      Ich habe Husten.
      Ich habe mich verschluckt.
      Ich kann schlecht schlucken.
      Ich fühle mich schwach.
      Ich habe Druck auf der Brust.
      Ich habe Herzklopfen.
      Ich habe einen Krampf.
      Mein Mund ist trocken.
      -- Seite 2 --
      Ich glaube, ich habe Fieber.
      Ich habe Durchfall.
      Ich habe Verstopfung.
      Ich sehe schlecht.
      Ich höre schlecht.
      Meine Augen brennen.
      Ich habe mich gestoßen.
      Ich bin gestürzt.
      -- Seite 3 --
      Es juckt …
         am Rücken.
         am Kopf.
         an den Armen.
         an den Beinen.
         am Bauch.
         im Gesicht.
         überall.
      Etwas drückt.
   💊 Arzt & Medikamente [T]
      Ich brauche meine Medikamente.
      Habe ich meine Medikamente schon genommen?
      Ich brauche ein Schmerzmittel.
      Ich kann die Tablette nicht schlucken.
      Bitte ruf …
         den Arzt an.
         den Pflegedienst an.
         den Notarzt!
         {accusative} an.                [nur Menschen]
         die Familie an.
      Wann kommt der Arzt?
      Was hat der Arzt gesagt?
      Bitte erklär mir das.
      -- Seite 2 --
      Ich möchte zum Arzt.
      Muss ich heute zum Arzt?
   -- Seite 2 --
   Es geht schon besser.
   Ich fühle mich krank.
```

### 5.4 Essen & Trinken 🍽️

Durst und Hunger sind Aussagen (2 Klicks). Die häufigsten Getränke sind Ding-Kacheln mit Ergänzungen.
„Ich habe Lust auf …“ deckt Essenswünsche ab, ohne Mahlzeiten nachzubilden.

```
Essen & Trinken [T]
   🥤 Ich habe Durst.
   🍽️ Ich habe Hunger.
   💧 Ein Glas Wasser, bitte.
   ☕ Kaffee …
      bitte.
      wie immer, bitte.
      mit Milch, bitte.
      mit Milch und Zucker, bitte.
      mit Zucker, bitte.
      schwarz, bitte.
      koffeinfrei, bitte.
      nur eine halbe Tasse, bitte.
   🍵 Tee …
      bitte.
      wie immer, bitte.
      mit Zitrone, bitte.
      mit Honig, bitte.
      mit Zucker, bitte.
      mit Milch, bitte.
      Pfefferminz ⇒ „Einen Pfefferminztee, bitte.“
      Kamille ⇒ „Einen Kamillentee, bitte.“
      -- Seite 2 --
      Früchte ⇒ „Einen Früchtetee, bitte.“
      Kräuter ⇒ „Einen Kräutertee, bitte.“
      Schwarz ⇒ „Einen schwarzen Tee, bitte.“
      Grün ⇒ „Einen grünen Tee, bitte.“
   🧃 Andere Getränke [T]
      Sprudelwasser, bitte.
      Stilles Wasser, bitte.
      Apfelsaft, bitte.
      Orangensaft, bitte.
      Eine Saftschorle, bitte.
      Milch, bitte.
      Kakao, bitte.
      Eine warme Brühe, bitte.
      -- Seite 2 --
      Ein Bier, bitte.
      Ein alkoholfreies Bier, bitte.
      Ein Glas Wein, bitte.
      Eine Limonade, bitte.
      Etwas Warmes zu trinken, bitte.
      Etwas Kaltes zu trinken, bitte.
      Bitte nachschenken.
      Ich möchte etwas anderes trinken, bitte.
   😋 Ich habe Lust auf …
      ein Brot.
      eine Suppe.
      Obst.
      etwas Süßes.
      Kuchen.
      etwas Warmes.
      etwas Herzhaftes.
      einen Joghurt.
      -- Seite 2 --
      Kartoffeln.
      Nudeln.
      Reis.
      Gemüse.
      Salat.
      Fisch.
      Fleisch.
      ein Ei.
      -- Seite 3 --
      Pfannkuchen.
      Eintopf.
      Pudding.
      Eis.
      Schokolade.
      Kekse.
      ein Brötchen.
      etwas anderes.
   🍴 Beim Essen [T]
      Das schmeckt gut.
      Das schmeckt mir nicht.
      Mehr, bitte.
      Nur ein bisschen, bitte.
      Ich bin satt.
      Es ist zu heiß.
      Bitte kleiner schneiden.
      Bitte hilf mir beim Essen.
      -- Seite 2 --
      Ich brauche …
         einen Löffel, bitte.
         eine Gabel, bitte.
         ein Messer, bitte.
         eine Serviette, bitte.
         einen Strohhalm, bitte.
         einen anderen Becher, bitte.
         Salz, bitte.
         Zucker, bitte.
      Es ist kalt geworden.
      Es ist zu salzig.
      Es ist zu scharf.
      Langsamer, bitte.
      Ich mache eine Pause.
      Ich habe mich verschluckt.
      Du kannst abräumen.
   -- Seite 2 --
   🥐 Frühstück & Brot [T]
      Ein Brot …
         wie immer, bitte.
         mit Butter, bitte.
         mit Käse, bitte.
         mit Wurst, bitte.
         mit Marmelade, bitte.
         mit Honig, bitte.
         mit Frischkäse, bitte.
         mit Schinken, bitte.
         -- Seite 2 --
         mit Quark, bitte.
         mit Tomate, bitte.
         mit Ei, bitte.
         mit Nussnougatcreme, bitte.
         ohne Rinde, bitte.
      Ein Brötchen …              (gleiche Ergänzungen wie „Ein Brot“)
      Ein Ei …
         weich gekocht, bitte.
         hart gekocht, bitte.
         als Rührei, bitte.
         als Spiegelei, bitte.
      Müsli, bitte.
      Einen Joghurt, bitte.
      Haferbrei, bitte.
      Ein Croissant, bitte.
   🍎 Obst & Süßes [T]
      Einen Apfel, bitte.
      Eine Banane, bitte.
      Weintrauben, bitte.
      Erdbeeren, bitte.
      Ein Stück Kuchen, bitte.
      Kekse, bitte.
      Schokolade, bitte.
      Ein Eis, bitte.
      -- Seite 2 --
      Eine Birne, bitte.
      Eine Mandarine, bitte.
      Kompott, bitte.
      Pudding, bitte.
   Was gibt es zu essen?
   Wann gibt es Essen?
   Ich habe keinen Appetit.
   Ich bin satt.
   Das war lecker.
   Guten Appetit!
```

### 5.5 Befinden & Gefühle 🙂

Drei natürliche Satzanfänge („Mir geht es“, „Ich bin“, „Ich habe“) decken die meisten Zustände ab. Wer deutsch denkt,
weiß, ob es „Ich habe Angst“ oder „Ich bin traurig“ heißt.

```
Befinden & Gefühle [T]
   🙂 Mir geht es …
      gut.
      sehr gut.
      ganz gut.
      nicht so gut.
      schlecht.
      besser als gestern.
      schlechter als gestern.
      wie immer.
   😌 Ich bin …
      müde.
      froh.
      zufrieden.
      traurig.
      wütend.
      ungeduldig.
      nervös.
      erschöpft.
      -- Seite 2 --
      einsam.
      gelangweilt.
      glücklich.
      erleichtert.
      enttäuscht.
      dankbar.
      überrascht.
      verwirrt.
      -- Seite 3 --
      gut gelaunt.
      schlecht gelaunt.
      aufgeregt.
      gespannt.
      stolz.
      genervt.
      ruhig.
      unruhig.
   😟 Ich habe …
      Angst.
      Sorgen.
      Langeweile.
      Spaß.
      Heimweh.
      gute Laune.
      schlechte Laune.
      Sehnsucht.
   🫶 Ich fühle mich …
      wohl.
      nicht wohl.
      allein.
      sicher.
      unsicher.
      gut aufgehoben.
      schwach.
      fit.
   🥳 Ich freue mich …
      auf {accusative}.
      auf den Besuch.
      über den Besuch.
      auf das Essen.
      auf morgen.
      auf das Wochenende.
      für dich.
      darüber.
      sehr.
   💭 Ich vermisse …
      dich.
      euch.
      {accusative}.
      die Familie.
      meine Freunde.
      mein Zuhause.
      die alten Zeiten.
      die Natur.
   😴 Ruhe & Schlaf [T]
      Ich bin müde.
      Ich möchte schlafen.
      Ich möchte mich ausruhen.
      Ich kann nicht schlafen.
      Bitte weck mich …
         in einer Stunde.
         zum Essen.
         bei Besuch.
         morgen früh.
         nachher.
      Bitte lass das Licht an.
      Bitte lass die Tür offen.
      Ich habe gut geschlafen.
      -- Seite 2 --
      Ich habe schlecht geschlafen.
      Ich hatte einen schlechten Traum.
      Ich möchte meine Ruhe.
      Es ist zu laut.
      Gute Nacht.
   🤗 Über Gefühle reden [T]
      Ich möchte darüber reden.
      Ich möchte nicht darüber reden.
      Bleib bitte bei mir.
      Ich möchte allein sein.
      Nimm mich bitte in den Arm.
      Halt bitte meine Hand.
      Ich brauche einen Moment.
      Das tut mir gut.
      -- Seite 2 --
      Ich hab dich lieb.
      Danke, dass du da bist.
      Mach dir keine Sorgen.
      Es tut mir leid.
      Das ist mir peinlich.
      Sprechen fällt schwer → „Es ärgert mich, dass mir das Sprechen so schwerfällt.“
      Ich möchte das selbst entscheiden.
      Ich bin froh, dass es dich gibt.
   -- Seite 2 --
   Das macht mir Spaß.
   Mir ist langweilig.
```

### 5.6 Gespräch & Fragen 🗨️

Alles, was ein Gespräch ausmacht: begrüßen, plaudern, fragen, meinen, gratulieren.

```
Gespräch & Fragen [T]
   ❓ Wie geht es dir?
   👋 Hallo & Tschüss [T]
      Hallo!
      Guten Morgen!
      Guten Tag!
      Guten Abend!
      Gute Nacht!
      Schön, dass du da bist.
      Tschüss!
      Bis bald!
      -- Seite 2 --
      Bis morgen!
      Komm gut nach Hause.
      Pass auf dich auf.
      Schlaf gut.
      Schönen Tag noch!
   ☕ Plaudern [T]
      Was gibt es Neues?
      Wie war dein Tag?
      Erzähl mal!
      Was hast du heute gemacht?
      Hast du gut geschlafen?
      Wie ist das Wetter?
      Schönes Wetter heute!
      Was machst du am Wochenende?
      -- Seite 2 --
      Wie war der Urlaub?
      Wie läuft es bei der Arbeit?
      Was gibt es Neues in der Nachbarschaft?
      Was kommt in den Nachrichten?
      Möchtest du etwas trinken?
      Hast du Hunger?
      Setz dich doch.
      Mach es dir bequem.
   🤨 Fragen [T]
      Was ist los?
      Was ist passiert?
      Warum?
      Wer war das?
      Was machst du da?
      Wohin gehen wir?
      Kannst du mir das erklären?
      Was meinst du?
      -- Seite 2 --
      Stimmt das?
      Hast du kurz Zeit?
      Wer ist das?
      Wie heißt das?
      Was kostet das?
      Was soll ich tun?
      Darf ich mitkommen?
      Ist alles in Ordnung?
   🕒 Zeit & Termine [T]
      Wie spät ist es?
      Welcher Tag ist heute?
      Was steht heute an?
      Wann gibt es Essen?
      Wann kommst du wieder?
      Wie lange dauert es noch?
      Wann ist der nächste Termin?
      Wann kommt …
         {name}?
         die Familie?
         jemand?
         Besuch?
         der Pflegedienst?
         der Arzt?
         die Post?
         das Essen?
         die Fußpflege?
      -- Seite 2 --
      Welches Datum haben wir?
      Muss ich heute irgendwohin?
      Bitte denk an …
         den Termin.
         den Geburtstag.
         meine Medikamente.
         die Einkäufe.
         die Rechnung.
      Bitte schreib das auf.
      Bitte erinnere mich daran.
   🔍 Wo ist …
      meine Brille?
      mein Telefon?
      die Fernbedienung?
      meine Tasche?
      mein Geldbeutel?
      der Schlüssel?
      die Zeitung?
      mein Buch?
      -- Seite 2 --
      {name}?
      mein Hörgerät?
      die Post?
      meine Jacke?
      meine Uhr?
   💡 Meine Meinung [T]
      Das finde ich gut.
      Das gefällt mir.
      Das gefällt mir nicht.
      Da hast du recht.
      Da bin ich anderer Meinung.
      Das ist eine gute Idee.
      Ich möchte das selbst entscheiden.
      Lass mich darüber nachdenken.
      -- Seite 2 --
      Das ist mir wichtig.
      Das ist mir egal.
      Das finde ich nicht gut.
      Ich bin einverstanden.
      Ich habe es mir anders überlegt.
      Lass uns darüber reden.
      Das sehe ich auch so.
      Mach, wie du denkst.
   🎉 Glückwünsche [T]
      Alles Gute zum Geburtstag!
      Herzlichen Glückwunsch!
      Gute Besserung!
      Viel Glück!
      Viel Spaß!
      Gute Reise!
      Schönes Wochenende!
      Ich bin stolz auf dich.
      -- Seite 2 --
      Frohe Weihnachten!
      Frohe Ostern!
      Ein gutes neues Jahr!
      Mein herzliches Beileid.
      Danke für das Geschenk.
      Das hast du toll gemacht.
      Zum Wohl!
      Guten Appetit!
   -- Seite 2 --
   🤝 Mit Fremden [T]
      Guten Tag.
      Können Sie mir bitte helfen?
      Ich verstehe alles → „Ich verstehe alles, ich kann nur schwer sprechen.“
      Sprechen Sie mit mir → „Bitte sprechen Sie mit mir, nicht über mich.“
      Bitte haben Sie etwas Geduld.
      Bitte fragen Sie mich mit Ja oder Nein.
      Wie heißen Sie?
      Vielen Dank für Ihre Hilfe.
      -- Seite 2 --
      Entschuldigen Sie bitte.
      Das habe ich nicht verstanden.
      Können Sie das bitte wiederholen?
      Auf Wiedersehen.
```

### 5.7 Familie & Menschen 👨‍👩‍👧

Personen werden einmal im Optionsmenü angelegt (ADR 0016) und erscheinen hier auf zwei Wegen:

- **Gesicht zuerst:** Ganz vorn steht je Person eine Kachel mit Foto. Sie öffnet die **Personenseite** mit den
  üblichen Sätzen über diese Person. Die Seite ist nur einmal angelegt und gilt für alle Personen.
- **Satz zuerst:** In den Listen wie „Wie geht es …“ oder „Bitte ruf …“ stehen die Personen vorn, die allgemeinen
  Gruppen direkt dahinter.

Gruppen (Familie, Kinder, Enkel, Freunde, Nachbarn) bleiben feste Kacheln, weil Personeneinträge immer Einzahl sind.
Mit vielen Personen rücken sie auf spätere Seiten, bleiben aber erreichbar. Ohne angelegte Personen sieht man nur
die Gruppen.

```
Familie & Menschen [T]
   {name} [T]                      je Person eine Kachel mit Foto: die Personenseite
      Wie geht es {dative}?
      Wann kommt {name}?
      Bitte ruf {accusative} an.          [nur Menschen]
      Grüß {accusative} bitte von mir.
      Ich vermisse {accusative}.
      Hat {name} angerufen?         [nur Menschen]
      Erzähl mir von {dative}.
      Bitte hol {accusative}.             [nur Menschen]
      -- Seite 2 --
      Wo ist {name}?
      Ich möchte {accusative} sehen, bitte.
      Ich freue mich auf {accusative}.
      Zeig mir bitte Fotos von {dative}.
      Ich möchte mit {dative} telefonieren, bitte.     [nur Menschen]
      Ich möchte mit {dative} spazieren gehen, bitte.
      Sag {dative} bitte danke von mir.     [nur Menschen]
      Wann war {name} zuletzt hier? [nur Menschen]
      -- Seite 3 --
      Ich möchte {accusative} streicheln, bitte. [nur Tiere]
      Hat {name} schon Futter bekommen?       [nur Tiere]
      Bring {accusative} bitte zu mir.    [nur Tiere]
   💬 Wie geht es …
      dir?
      euch?
      {dative}?
      der Familie?
      den Kindern?
      den Enkeln?
      den Nachbarn?
      meinen Freunden?
      deiner Familie?
      -- Seite 2 --
      deinen Eltern?
      deinem Partner?
      deiner Partnerin?
   🚪 Wann kommt …
      {name}?
      die Familie?
      jemand?
      Besuch?
      der Pflegedienst?
      der Arzt?
      die Post?
   📞 Bitte ruf …
      {accusative} an.                   [nur Menschen]
      die Familie an.
      die Kinder an.
      die Enkel an.
      meine Freunde an.
      die Nachbarn an.
      den Arzt an.
      den Pflegedienst an.
      jemanden für mich an.
   💌 Grüß bitte …
      {accusative} von mir.
      alle von mir.
      die Familie von mir.
      die Kinder von mir.
      die Enkel von mir.
      die Nachbarn von mir.
      meine Freunde von mir.
      deine Familie von mir.
   📖 Erzähl mir …
      von dir.
      von {dative}.
      von der Familie.
      von den Kindern.
      von den Enkeln.
      von deiner Arbeit.
      von deinem Urlaub.
      von früher.
      das Neueste.
   🏠 Besuch [T]
      Schön, dass du da bist.
      Wer kommt heute?
      Bleib noch ein bisschen.
      Setz dich zu mir.
      Danke für deinen Besuch.
      Wann kommst du wieder?
      Komm gut nach Hause.
      Ich möchte jetzt keinen Besuch.
      -- Seite 2 --
      Ich bin müde, ich möchte mich ausruhen.
      Bring doch mal die Kinder mit.
      Wer war heute da?
   ☎️ Hat jemand angerufen?
   ❤️ Ich hab dich lieb.
   -- Seite 2 --
   Ich möchte mit …
      dir allein reden, bitte.
      {dative} telefonieren, bitte.         [nur Menschen]
      der Familie telefonieren, bitte.
      den Kindern telefonieren, bitte.
      den Enkeln telefonieren, bitte.
      der Familie videotelefonieren, bitte.
      jemandem reden, bitte.
   Wann kommst du wieder?
   Ich vermisse …                 (wie in 5.5, mit {accusative}.)
   Ist Post gekommen?
```

Die Seitenumbrüche der Personenseite sind für Menschen gezählt. Bei Tieren fallen die Sätze mit [nur Menschen] weg,
die Sätze für Tiere rücken dann nach vorn.

### 5.8 Freizeit 📺

Jede Freizeitart ist ein eigenes Thema mit Wunsch, Bedienung und Kommentar. Darunter steht oft
„Ich möchte …“ mit konkreten Ergänzungen.

```
Freizeit [T]
   📺 Fernsehen [T]
      Ich möchte fernsehen, bitte.
      Den Fernseher …
         an, bitte.
         aus, bitte.
         lauter, bitte.
         leiser, bitte.
      Ich möchte …
         die Nachrichten sehen, bitte.
         einen Film sehen, bitte.
         einen Krimi sehen, bitte.
         eine Quizsendung sehen, bitte.
         Sport sehen, bitte.
         eine Tiersendung sehen, bitte.
         eine Musiksendung sehen, bitte.
         etwas Lustiges sehen, bitte.
         -- Seite 2 --
         den Wetterbericht sehen, bitte.
         eine Serie sehen, bitte.
         eine Dokumentation sehen, bitte.
         eine Kochsendung sehen, bitte.
         eine Reisesendung sehen, bitte.
         einen Gottesdienst sehen, bitte.
         das zu Ende sehen, bitte.
         etwas anderes sehen, bitte.
      Was kommt heute?
      Bitte ein anderes Programm.
      Bitte die Untertitel an.
      Das gefällt mir.
      Das gefällt mir nicht.
   🎵 Musik & Radio [T]
      Ich möchte Musik hören, bitte.
      Ich möchte Radio hören, bitte.
      Ich möchte …
         Schlager hören, bitte.
         Volksmusik hören, bitte.
         klassische Musik hören, bitte.
         alte Lieder hören, bitte.
         Oldies hören, bitte.
         Kirchenlieder hören, bitte.
         ein Hörbuch hören, bitte.
         Nachrichten hören, bitte.
      Die Musik …
         lauter, bitte.
         leiser, bitte.
         aus, bitte.
      Das Lied gefällt mir.
      Bitte etwas anderes.
      Lass uns zusammen singen.
      Ich möchte Ruhe.
   📰 Lesen [T]
      Bitte lies mir vor.
      Bitte lies mir …
         die Zeitung vor.
         die Post vor.
         aus dem Buch vor.
         die Nachricht vor.
         das Rätsel vor.
      Ich möchte …
         die Zeitung lesen, bitte.
         ein Buch lesen, bitte.
         eine Zeitschrift lesen, bitte.
         ein Rätsel lösen, bitte.
      Bitte blättere um.
      Bitte gib mir meine Brille.
      Die Schrift ist zu klein.
      Ist Post gekommen?
   🌳 Nach draußen [T]
      Ich möchte nach draußen, bitte.
      Ich möchte …
         spazieren gehen, bitte.
         in den Garten, bitte.
         auf den Balkon, bitte.
         in die Sonne, bitte.
         in den Schatten, bitte.
         ins Café, bitte.
         einkaufen, bitte.
         eine Ausfahrt machen, bitte.
         -- Seite 2 --
         in den Park, bitte.
         ans Wasser, bitte.
         in die Kirche, bitte.
         auf den Friedhof, bitte.
         zum Friseur, bitte.
         Freunde besuchen, bitte.
         Eis essen gehen, bitte.
         wieder hinein, bitte.
      Wie ist das Wetter?
      Ich brauche …
         eine Jacke, bitte.
         einen Hut, bitte.
         eine Sonnenbrille, bitte.
         eine Decke für die Beine, bitte.
         Sonnencreme, bitte.
         einen Schirm, bitte.
      Die Sonne blendet.
      Es ist zu kalt draußen.
      Es ist zu warm draußen.
      Ich möchte mit …
         dir spazieren gehen, bitte.
         {dative} spazieren gehen, bitte.
         jemandem spazieren gehen, bitte.
   🎲 Spiele [T]
      Spielst du mit mir?
      Ich möchte …
         Karten spielen, bitte.
         ein Brettspiel spielen, bitte.
         Memory spielen, bitte.
         ein Rätsel machen, bitte.
         ein Quiz machen, bitte.
         würfeln, bitte.
         puzzeln, bitte.
         malen, bitte.
         -- Seite 2 --
         mit {dative} spielen, bitte.
      Du bist dran.
      Ich bin dran.
      Ich habe gewonnen!
      Noch eine Runde?
      Ich möchte aufhören.
      Gut gespielt!
   📷 Fotos & Erinnerungen [T]
      Ich möchte Fotos anschauen, bitte.
      Zeig mir bitte …
         Fotos von {dative}.
         Fotos von der Familie.
         Fotos von früher.
         Fotos vom Urlaub.
         die neuen Fotos.
         ein Video.
      Wer ist das?
      Wann war das?
      Weißt du noch?
      Erzähl mir von früher.
      Das war eine schöne Zeit.
      Das erinnert mich an etwas.
      -- Seite 2 --
      Früher war das anders.
   📞 Telefon [T]
      Ich möchte telefonieren, bitte.
      Bitte ruf …
         {accusative} an.                [nur Menschen]
         jemanden für mich an.
      Ich möchte einen Videoanruf machen, bitte.
      Wer hat angerufen?
      Bitte lies mir die Nachricht vor.
      Bitte schreib eine Antwort.
      Bitte ruf zurück.
      Bitte stell das Telefon laut.
      -- Seite 2 --
      Ich möchte jetzt nicht telefonieren.
   🥱 Mir ist langweilig.
   -- Seite 2 --
   Gesellschaft [T]
      Setz dich zu mir.
      Lass uns etwas zusammen machen.
      Erzähl mir etwas.
      Hast du eine Idee, was wir machen können?
      Ich möchte allein sein.
      Ich möchte meine Ruhe.
   Hobbys [T]
      Ich möchte …
         stricken, bitte.
         Blumen gießen, bitte.
         beim Kochen helfen, bitte.
         backen, bitte.
         etwas basteln, bitte.
         Vögel beobachten, bitte.
```

### 5.9 Personen im Standardpaket

Das Standardpaket enthält zwölf Platzhalter-Personen mit **Kürzeln statt Namen** und ohne Fotos (ADR 0016).
Bezugspersonen ersetzen sie im Optionsmenü durch Namen und Fotos, ergänzen weitere oder löschen sie. Kürzel bleiben
wie Namen in allen Fällen gleich, deshalb braucht kein Eintrag `dative` oder `accusative`.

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
  In Listen mit [nur Menschen] oder [nur Tiere] erscheint jeweils nur einer davon, in den übrigen beide.
- Mit zwölf Personen beginnt *Familie & Menschen* mit zwölf Fotokacheln (eineinhalb Seiten bei 4×2). Die festen
  Kacheln wie „Wie geht es …“ folgen dahinter.

## 6. Klickbilanz

| Aussage | Weg | Klicks |
|---|---|---|
| Ja / Nein / Klingel / Notfall | Panel | 1 |
| Moment, bitte. | Kurz gesagt › Moment, bitte. | 2 |
| Ich habe Durst. | Essen & Trinken › Ich habe Durst. | 2 |
| Ich muss auf die Toilette. | Hilfe & Pflege › … | 2 |
| Mir ist kalt. | Hilfe & Pflege › … | 2 |
| Wie geht es dir? | Gespräch & Fragen › … | 2 |
| Kaffee mit Milch, bitte. | Essen & Trinken › Kaffee › mit Milch, bitte. | 3 |
| Einen Pfefferminztee, bitte. | Essen & Trinken › Tee › Pfefferminz | 3 |
| Ich habe Schmerzen im Rücken. | Schmerzen & Beschwerden › Ich habe Schmerzen › im Rücken. | 3 |
| Mir geht es schlecht. | Befinden & Gefühle › Mir geht es › schlecht. | 3 |
| Ich habe Spaß. | Befinden & Gefühle › Ich habe › Spaß. | 3 |
| Wie geht es <Person>? | Familie & Menschen › Fotokachel › Wie geht es …? | 3 (Person 1–8), 4 (ab Person 9) |
| Bitte ruf <Person> an. | Familie & Menschen › Fotokachel › Bitte ruf … an. | 3 (Person 1–8), 4 (ab Person 9) |
| Wie geht es den Kindern? | Familie & Menschen › ▼ › Wie geht es › ▼ › den Kindern? | 5 (mit zwölf Personen) |
| Bitte gib mir meine Brille. | Hilfe & Pflege › Bitte gib mir › meine Brille. | 3 |
| Das Licht aus, bitte. | Hilfe & Pflege › Zimmer & Licht › Das Licht aus, bitte. | 3 |
| Ich möchte fernsehen, bitte. | Freizeit › Fernsehen › Ich möchte fernsehen, bitte. | 3 |
| Ich habe Schmerzen im Bein links. | Schmerzen › Ich habe Schmerzen › im Bein › links. | 4 |
| Ich möchte die Nachrichten sehen, bitte. | Freizeit › Fernsehen › Ich möchte › die Nachrichten sehen, bitte. | 4 |
| Die Schmerzen sind bei sechs von zehn. | Schmerzen › Die Schmerzen sind › bei › sechs von zehn. | 4 |
| Können Sie mir bitte helfen? | Gespräch & Fragen › ▼ › Mit Fremden › … | 4 |
| Ein Brot mit Käse, bitte. | Essen & Trinken › ▼ › Frühstück & Brot › Ein Brot › mit Käse, bitte. | 5 |

Über den **Verlauf** im Panel lässt sich jeder schon gesprochene Satz mit zwei Klicks wiederholen.

## 7. Persönliche Ergänzungen (Vorlagen für den Admin-Modus)

Der Standard bleibt generisch. Diese Muster zeigen, wie Bezugspersonen ihn persönlich machen. Die Beispiele verwenden
Platzhalter in spitzen Klammern.

**Personen (Optionsmenü › Personen, ADR 0016).** Jede Person und jedes Haustier wird einmal angelegt: Name, Foto, bei
Bedarf die Fälle, Mensch oder Tier. Für den Anfang stehen zwölf Kürzel bereit (5.9), bei denen nur Name und Foto
nachzutragen sind. Danach erscheint der Eintrag automatisch an allen Stellen mit Platzhalter:

- als Kachel mit Foto vorn in *Familie & Menschen*, die die Personenseite öffnet,
- in „Wie geht es …“, „Wann kommt …“, „Bitte ruf … an“, „Grüß … bitte von mir“, „Erzähl mir von …“,
  „Ich möchte mit … telefonieren“ (*Familie & Menschen*),
- in „Ich vermisse …“ und „Ich freue mich auf …“ (*Befinden & Gefühle*),
- in „Wann kommt …“ und „Wo ist …“ (*Gespräch & Fragen*),
- in „Bitte hol …“ (*Hilfe & Pflege*),
- in „Zeig mir bitte Fotos von …“, „Ich möchte mit … spazieren gehen“, „mit … spielen“ und „Bitte ruf … an“ (*Freizeit*).

| Name | Dativ `{dative}` | Akkusativ `{accusative}` | Art | Hinweis |
|---|---|---|---|---|
| Oma | Oma | Oma | Mensch | Namen und Rufnamen bleiben gleich, die Fälle muss man nicht eintragen |
| unser Hund | unserem Hund | unseren Hund | Tier | Bezeichnungen mit Artikel brauchen die Fälle |

Die Reihenfolge der Personenliste gilt überall. Die wichtigsten Personen stehen zuerst, weil jede Person die Listen
um einen Platz verlängert.

**Weitere Muster**

- *Lieblingsgetränk:* unter „Kaffee …“ oder „Tee …“ eine Ergänzung vorn einfügen (z. B. eine bestimmte Sorte).
  „wie immer, bitte.“ bleibt als Abkürzung.
- *Sendungen, Lieder, Hörbücher:* unter „Ich möchte …“ in *Fernsehen* bzw. *Musik & Radio* vorn einfügen,
  z. B. „<Sendung> sehen, bitte.“
- *Orte:* unter *Nach draußen* › „Ich möchte …“, z. B. „zu <Ort>, bitte.“
- *Gegenstände:* unter „Bitte gib mir …“ und „Wo ist …“.
- *Weitere Sätze über Personen:* einmal auf der Personenseite (`{name}` unter *Familie & Menschen*) ergänzen. Sie gelten
  dann für alle Personen.
- *Häufiges nach vorn:* Was im Alltag oft gebraucht wird, rückt auf die ersten sechs Plätze seiner Ebene.

## 8. Bewusst nicht im Standardinhalt

- Namen, Fotos und Beziehungen konkreter Personen (öffentliches Repository). Das Standardpaket enthält nur Kürzel
  als Platzhalter (5.9).
- Konkrete Diagnosen, Medikamentennamen, Hilfsmittel einer bestimmten Person.
- Aussagen mit großer Tragweite (Krankenhaus, Behandlungswünsche, Verfügungen). Sie gehören, wenn gewünscht,
  in die persönliche Konfiguration und werden mit der Person selbst formuliert.
- Markennamen (Sender, Produkte, Spiele).
- Eine vollständige Sie-Form. Es gibt nur die Grundausstattung unter *Mit Fremden*.
- Eine Buchstabentafel (CLAUDE.md, Offene Punkte 0).

## 9. Offene Fragen

Themenkacheln, `sentence` auf tieferen Ebenen ([ADR 0015](adr/0015-kacheln-ohne-sprachausgabe.md)) und Personen
([ADR 0016](adr/0016-personen-und-platzhalter.md)) sind entschieden, ebenso getrennte Felder für Anzeige und
Sprache ([ADR 0017](adr/0017-yaml-schema-label-text-englisch.md)). Offen sind noch:

1. ~~**Markierung „führt weiter“**~~ Entschieden: Die App zeigt an jeder Kachel mit Unterkacheln automatisch „…“
   ([ADR 0018](adr/0018-weiterfuehrende-kacheln-auslassungspunkte.md)).
2. ~~**Höflichkeit**~~ Entschieden: Jeder Wunsch enthält genau einmal „bitte“, nur im gesprochenen `text`
   (Sprachregeln in Abschnitt 2).
3. ~~**Ganzer Satz am Ende**~~ Entschieden: Am Pfadende wird der ganze Satz statt des letzten Bausteins gesprochen
   ([ADR 0019](adr/0019-ganzer-satz-am-pfadende.md)).
4. ~~**Rückkehr zur Startseite**~~ Entschieden: Es bleibt bei ADR 0012, nach jedem Satz geht es zurück zur
   Startseite. Denselben Satz wiederholt „Nochmal sagen“ mit einem Klick, frühere Sätze holt der Verlauf mit zwei.
   Mögliche spätere Erweiterung, falls der Alltag es zeigt: ein Feld (etwa `stay: true`) an einzelnen Themen wie
   *Spiele* oder *Beim Essen*, nach dem die App dort in der Ebene bleibt.
5. ~~**Umfang**~~ Entschieden: Der Standard bleibt umfangreich (rund 950 Kacheln). Löschen ist im Admin-Modus
   leichter als Anlegen. Häufiges steht vorn, höchstens drei Seiten pro Ebene.
6. ~~**Reihenfolge der Startseite**~~ Entschieden: Die Reihenfolge aus Abschnitt 4 bleibt vorerst. Im Klick-Prototyp
   mit der Person prüfen, ob sie die Themen auf Anhieb findet und ob die ersten sechs Plätze stimmen.
7. ~~**Editor-Komfort**~~ Entschieden: Gleiche Ergänzungslisten stehen im Paket als vollständige Kopien, ohne Verweise
   (ADR 0017). Notationen wie „(gleiche Ergänzungen wie …)“ oder „(dto.)“ in diesem Dokument bedeuten also Kopien.
   Eine Funktion „Kachel duplizieren“ im Editor gibt es vorerst nicht, sie bleibt eine mögliche spätere Erweiterung.
8. ~~**Farben**~~ Entschieden: helle, neutrale Kacheln, die Themenfarbe erscheint als Rand oder Streifen
   ([ADR 0020](adr/0020-helle-kacheln-farbiger-rand.md)). Die Farbwerte sind weiter Platzhalter bis zum Prototyp.
