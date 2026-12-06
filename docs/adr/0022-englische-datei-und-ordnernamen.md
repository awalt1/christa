# 0022: Englische Datei- und Ordnernamen

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

[ADR 0017](0017-yaml-schema-label-text-englisch.md) hat englische Schlüssel in allen YAML-Dateien festgelegt.
Die Datei- und Ordnernamen blieben vorerst deutsch, wie in [ADR 0006](0006-export-import-paket-zip.md),
[ADR 0011](0011-persistenz-dateibasiert.md) und [ADR 0014](0014-robustheit.md) (`inhalt.yaml`, `bilder/`,
`einstellungen.yaml`, `verlauf.yaml` usw.). Die Frage stand als Folgearbeit in ADR 0017.

Sie muss vor dem ersten Code entschieden werden. Sobald ein Paket exportiert oder ein Stand auf einem Gerät
gespeichert ist, ginge eine Umbenennung nur noch mit Migration.

## Betrachtete Optionen

1. **Deutsch lassen:** wie bisher.
   - Vorteile: passt zur deutschen Doku und zur Oberfläche.
   - Nachteile: Mischung aus englischen Schlüsseln und deutschen Dateinamen. Für Mitwirkende außerhalb des
     deutschen Sprachraums schwer zu lesen.
2. **Englisch:** alle Datei- und Ordnernamen der App englisch.
   - Vorteile: einheitlich mit den Schlüsseln (ADR 0017) und dem Code, international verständlich.
   - Nachteile: Bezugspersonen sehen beim Öffnen eines Pakets am PC englische Namen.

## Entscheidung

Wir nutzen **Option 2**. Alle festen Datei- und Ordnernamen der App sind englisch:

| bisher | neu | Ort |
|---|---|---|
| `inhalt.yaml` | `content.yaml` | Paket und App-Speicher |
| `bilder/` | `images/` | Paket und App-Speicher |
| `inhalt/` | `content/` | App-Speicher |
| `inhalt.neu/` | `content.new/` | App-Speicher (Import) |
| `inhalt.alt/` | `content.old/` | App-Speicher (Import) |
| `inhalt.defekt/` | `content.broken/` | App-Speicher (Robustheit) |
| `einstellungen.yaml` | `settings.yaml` | App-Speicher |
| `verlauf.yaml` | `history.yaml` | App-Speicher |
| `<name>.defekt` | `<name>.broken` | App-Speicher (Robustheit) |

Damit sieht der Datenordner so aus:

```
<Datenordner>/
  content/
    content.yaml
    images/...
  settings.yaml
  history.yaml
```

Ein Bildpfad in der YAML lautet entsprechend z. B. `image: images/gruppe/beispiel.png`.
Unterordner in `images/` und die Namen der Bilddateien bleiben frei wählbar, auch auf Deutsch.

Alles andere aus ADR 0006, 0011, 0014 und 0017 gilt unverändert, nur die Namen ändern sich.

## Konsequenzen

- Positiv: Schlüssel, Dateinamen und Code sind einheitlich englisch. Keine Migration nötig, weil es noch keine
  Pakete und keine gespeicherten Stände gibt.
- Negativ / in Kauf genommen: Die Doku ist deutsch, die Dateinamen englisch. Die älteren ADRs nennen noch die
  deutschen Namen, dort weist ein Hinweis auf dieses ADR.
- Folgearbeiten: keine über die Umsetzung hinaus.
