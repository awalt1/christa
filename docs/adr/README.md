# Architecture Decision Records (ADR)

In diesem Ordner halten wir wichtige Entscheidungen zu Architektur und Projekt fest.
Ein ADR beschreibt **eine** Entscheidung: den Kontext, die Entscheidung selbst und ihre Konsequenzen.
Ziel ist, dass später nachvollziehbar bleibt, *warum* etwas so ist, wie es ist.

## Wann schreibe ich ein ADR?

Immer dann, wenn eine Entscheidung

- schwer oder teuer rückgängig zu machen ist (z. B. Programmiersprache, Framework, Datenbank, Hosting),
- die Struktur des Systems oder die Zusammenarbeit prägt (z. B. Schnittstellen, Datenmodell, Konventionen),
- zwischen mehreren ernsthaften Alternativen getroffen wurde,
- später wahrscheinlich hinterfragt wird ("Warum haben wir eigentlich …?").

Kleinigkeiten, die sich mit einem Commit wieder ändern lassen, brauchen kein ADR.

## Ablauf

1. **Nummer vergeben:** die nächste freie, vierstellige Nummer (`0001`, `0002`, …).
2. **Datei anlegen:** `docs/adr/NNNN-kurzer-titel-in-kebab-case.md`, als Kopie von [`template.md`](template.md).
3. **Ausfüllen:** Kontext, betrachtete Optionen, Entscheidung, Konsequenzen. Kurz und konkret.
4. **Status setzen:** neu angelegte ADRs stehen auf `Vorgeschlagen`.
5. **Abstimmen:** das ADR besprechen, gern in einem Pull Request.
6. **Annehmen:** steht die Entscheidung, den Status auf `Akzeptiert` setzen und das Datum eintragen.
7. **Index pflegen:** das ADR in die Liste unten eintragen.

## Status

| Status | Bedeutung |
|---|---|
| `Vorgeschlagen` | Entwurf, in Diskussion |
| `Akzeptiert` | Entscheidung gilt |
| `Abgelehnt` | Bewusst nicht so entschieden; bleibt zur Dokumentation stehen |
| `Veraltet` | Gilt nicht mehr, ohne direkten Nachfolger |
| `Ersetzt durch NNNN` | Durch ein neueres ADR abgelöst |

## Regeln

- **Akzeptierte ADRs werden nicht umgeschrieben.** Ändert sich die Entscheidung, entsteht ein neues ADR,
  das das alte ersetzt. Im alten ADR wird nur der Status auf `Ersetzt durch NNNN` geändert.
- Tippfehler und Klarstellungen ohne inhaltliche Änderung sind erlaubt.
- Ein ADR pro Entscheidung. Lieber zwei kurze als ein langes.
- Sprache: Deutsch.

## Index

| Nr. | Titel | Status |
|---|---|---|
| [0001](0001-architekturentscheidungen-dokumentieren.md) | Architekturentscheidungen mit ADRs dokumentieren | Akzeptiert |
| [0002](0002-lizenz-gpl-3.md) | Lizenz GPL-3.0 | Akzeptiert |
| [0003](0003-kotlin-multiplatform-compose.md) | Kotlin Multiplatform mit Compose Multiplatform | Akzeptiert |
| [0004](0004-satzbausteine-als-pfad.md) | Sätze entstehen aus Satzbausteinen entlang eines Pfads | Akzeptiert |
| [0005](0005-ausrichtung-quadratische-kacheln.md) | Quadratische Kacheln, Ausrichtung als Einstellung | Akzeptiert |
| [0006](0006-export-import-paket-zip.md) | Export/Import als ZIP-Paket aus YAML und Bildern | Akzeptiert |
| [0007](0007-kachelmotiv-bild-oder-emoji.md) | Kachelmotiv: Bild oder Emoji | Akzeptiert |
| [0008](0008-openmoji-als-emoji-grafiken.md) | OpenMoji als mitgelieferte Emoji-Grafiken | Akzeptiert |
| [0009](0009-yaml-schema.md) | YAML-Schema für die Konversationspfade | Ersetzt durch 0017 |
| [0010](0010-update-ueber-github-releases.md) | Update per APK über GitHub Releases | Akzeptiert |
| [0011](0011-persistenz-dateibasiert.md) | Persistenz: Dateien im App-Speicher, keine Datenbank | Akzeptiert |
| [0012](0012-bedienung-und-sprachausgabe.md) | Bedienung, Sprachausgabe und Signale | Akzeptiert, Blättern ersetzt durch 0026 |
| [0013](0013-bildschirmaufbau.md) | Bildschirmaufbau im Querformat | Akzeptiert, Blättern ersetzt durch 0026, Panel durch 0027 und 0029 |
| [0014](0014-robustheit.md) | Robustheit: Fehler, Absturz und Display | Akzeptiert |
| [0015](0015-kacheln-ohne-sprachausgabe.md) | Kacheln ohne Sprachausgabe (`sprechen: false`) | Akzeptiert |
| [0016](0016-personen-und-platzhalter.md) | Personen zentral verwalten, Platzhalter in Kacheln | Akzeptiert, Standardpersonen ersetzt durch 0035 |
| [0017](0017-yaml-schema-label-text-englisch.md) | YAML-Schema, Fassung 2: `label` und `text`, englische Schlüssel | Akzeptiert |
| [0018](0018-weiterfuehrende-kacheln-auslassungspunkte.md) | Weiterführende Kacheln zeigen automatisch „…“ | Akzeptiert |
| [0019](0019-ganzer-satz-am-pfadende.md) | Am Pfadende wird der ganze Satz gesprochen | Akzeptiert |
| [0020](0020-helle-kacheln-farbiger-rand.md) | Helle Kacheln mit farbigem Rand | Akzeptiert |
| [0021](0021-app-id.md) | App-ID `io.github.awalt1.christa` | Akzeptiert |
| [0022](0022-englische-datei-und-ordnernamen.md) | Englische Datei- und Ordnernamen | Akzeptiert |
| [0023](0023-bibliotheken.md) | Bibliotheken: wenige Abhängigkeiten, Eingebautes zuerst | Akzeptiert |
| [0024](0024-bilder-laden-ohne-bibliothek.md) | Bilder laden ohne Bibliothek | Akzeptiert |
| [0025](0025-zweisprachigkeit.md) | Zweisprachig: Deutsch und Englisch | Akzeptiert |
| [0026](0026-blaetterleisten-mit-vorschau.md) | Blätterleisten oben und unten mit Vorschau | Akzeptiert |
| [0027](0027-panel-immer-sichtbar.md) | Linkes Panel immer sichtbar, nicht einklappbar | Akzeptiert, auf der Tastatur ergänzt durch 0029 |
| [0028](0028-freitext-tastatur-mit-wortvorschlaegen.md) | Freitext über „anderes…“ mit großer Tastatur und Wortvorschlägen | Akzeptiert |
| [0029](0029-panel-reihenfolge-und-tastatur.md) | Panel mit Notfall oben und Startseite unten, verkürzt auf der Tastatur | Akzeptiert |
| [0030](0030-inhaltsstand-je-sprache.md) | Eigener Inhaltsstand je Sprache | Akzeptiert, ersetzt Teile von 0025 |
| [0031](0031-wiederherstellen-behaelt-personen.md) | „Standardinhalt wiederherstellen“ behält die Personen | Akzeptiert, teilweise ersetzt durch 0032 |
| [0032](0032-eigene-aenderungen-beim-neuladen.md) | Eigene Änderungen beim Neuladen des Standardinhalts übernehmen | Akzeptiert |
| [0033](0033-proportionale-skalierung.md) | Proportionale Skalierung auf andere Bildschirmgrößen | Akzeptiert |
| [0034](0034-verteilung-ueber-app-stores.md) | Verteilung über Play Store und F-Droid mit eigener Store-Variante | Akzeptiert, ergänzt 0010 |
| [0035](0035-neutrale-platzhalter-personen.md) | Neutrale Platzhalter statt Kürzel im Standardpaket | Akzeptiert |
