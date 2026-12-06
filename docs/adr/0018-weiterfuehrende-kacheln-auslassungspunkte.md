# 0018: Weiterführende Kacheln zeigen automatisch „…“

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Manche Kacheln sprechen einen fertigen Satz („Ich habe Durst.“), andere öffnen eine weitere Ebene: Themen
(„Essen & Trinken“, [ADR 0015](0015-kacheln-ohne-sprachausgabe.md)), Satzanfänge („Kaffee“,
[ADR 0004](0004-satzbausteine-als-pfad.md)) und Personenseiten ([ADR 0016](0016-personen-und-platzhalter.md)).
Sieht die Person den Unterschied nicht, zögert sie vor jeder Kachel oder wundert sich, dass nach dem Tippen noch etwas
kommt. Seit [ADR 0017](0017-yaml-schema-label-text-englisch.md) wird das `label` nie gesprochen, eine Markierung im
Text der Kachel ist also möglich.

## Betrachtete Optionen

1. **„…“ automatisch an jeder Kachel mit Unterkacheln:** eine einzige Regel für Themen, Satzanfänge und Personen.
2. **„…“ automatisch nur an Satzanfängen:** sprachlich am natürlichsten, Themen bleiben unmarkiert.
   Die Person muss aber zwei Kachelarten unterscheiden.
3. **„…“ von Hand im `label`:** volle Kontrolle, wird aber leicht vergessen oder uneinheitlich gesetzt und muss
   angepasst werden, wenn eine Kachel Unterkacheln bekommt oder verliert.
4. **Symbol oder Form statt Text** (Pfeil, Kartenstapel): Ein kleines Symbol übersieht man leicht, ein Stapel kostet
   Platz.

## Entscheidung

Wir nutzen **Option 1**.

- Die App zeigt hinter dem `label` jeder Kachel, die **sichtbare Unterkacheln** hat, ein „…“. Das gilt für Themen,
  Satzanfänge und Personenseiten gleichermaßen. Kacheln ohne „…“ sprechen beim Antippen einen fertigen Satz.
- „Sichtbar“ heißt: nach dem Einsetzen der Personen und nach dem Filter `only` (ADR 0016). Eine Kachel, deren
  Unterkacheln alle wegfallen, wird ohnehin ausgeblendet.
- Das „…“ steht **nicht in der Datei**. Labels werden ohne „…“ geschrieben. Endet ein `label` trotzdem auf „…“ oder
  „...“, entfernt die App es vor der Anzeige, damit es nicht doppelt erscheint (Warnung beim Import).
- Beim Umbruch bleibt das „…“ mit dem letzten Wort zusammen (geschütztes Leerzeichen).
- Gesprochen wird es nie, denn das `label` wird nie gesprochen (ADR 0017). Die Kopfleiste zeigt weiterhin den
  gesprochenen Satz.
- Der Editor zeigt das `label` ohne „…“, die Vorschau der Kachel mit.

## Konsequenzen

- Positiv: Eine Regel, die man einmal lernt. Sie stimmt immer, auch wenn Bezugspersonen Kacheln umbauen. Sie kostet
  keinen Platz und kein Symbol. Für Satzanfänge wirkt sie sprachlich natürlich („Kaffee …“).
- Negativ / in Kauf genommen: Auch Themen und Personen tragen „…“ („Essen & Trinken …“, „Oma …“). Das „…“ verbraucht
  etwas Breite in der Beschriftung.
- Folgearbeiten:
  - Im Prototyp prüfen, ob das „…“ auf dem Tablet bei Blendung und aus Sitzhöhe gut zu erkennen ist (Größe, Kontrast).
  - Die Prüfung beim Import um die Warnung für „…“ am Ende eines `label` ergänzen.
  - Die Folgearbeit „Markierung testen“ aus ADR 0015 ist damit entschieden.
