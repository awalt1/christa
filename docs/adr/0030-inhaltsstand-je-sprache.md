# 0030: Eigener Inhaltsstand je Sprache

- **Status:** Akzeptiert
- **Datum:** 2026-12-07
- **Beteiligte:** AW, Claude

## Kontext

[ADR 0025](0025-zweisprachigkeit.md) fragte beim Sprachwechsel in den Optionen, ob der Standardinhalt der neuen
Sprache geladen werden soll. Wer „Laden“ wählte, verlor seine eigenen Anpassungen. Gewünscht ist stattdessen, dass
Deutsch und Englisch je ihre eigene Welt samt Anpassungen haben.

## Entscheidung

- Jede Sprache hat einen eigenen Inhaltsstand (Kacheln, Personen, Bilder). Er startet mit dem Standardinhalt der
  Sprache.
- Der Stand der aktiven Sprache liegt wie bisher in `content/`. Der Stand der anderen Sprache liegt beiseite in
  `content.<code>/` (`content.de/`, `content.en/`). Beim Wechsel werden die Ordner atomar umbenannt.
  Gibt es für die Zielsprache noch keinen Stand, wird ihr Standardinhalt eingespielt.
- Der Rückfrage-Dialog entfällt. Zurück zum Standard geht nur über „Standardinhalt wiederherstellen“ und betrifft nur
  die aktuelle Sprache.
- Migration: Bestehende Installationen haben nur `content/`. Das gilt als Stand der aktuell eingestellten Sprache,
  es ist nichts zu tun.
- Abbruch mitten im Wechsel: Fehlt `content/`, aber `content.<aktuelle Sprache>/` ist da, wird es beim Start
  zurückbenannt.
- Export und Import betreffen weiterhin nur den aktiven Stand. Einstellungen, Verlauf und Gelerntes sind nicht
  getrennt.

Ersetzt den Abschnitt „Umstellen in den Optionen“ und die Inhaltsregel aus ADR 0025 (Rückfrage beim Sprachwechsel).
