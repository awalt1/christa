# 0001: Architekturentscheidungen mit ADRs dokumentieren

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Das Projekt startet gerade. Viele grundlegende Entscheidungen (Technologie, Struktur, Rahmenbedingungen)
werden in den nächsten Wochen getroffen. Ohne Dokumentation geht später verloren, warum etwas so entschieden wurde.
Das gilt für Menschen ebenso wie für KI-Assistenten, die im Repository mitarbeiten.

## Betrachtete Optionen

1. **Keine formale Dokumentation:** Entscheidungen stehen höchstens in Commits oder Chats.
   - Vorteil: kein Aufwand. Nachteil: Begründungen sind schwer zu finden und gehen verloren.
2. **Wiki oder externes Dokument:**
   - Vorteil: leicht zu bearbeiten. Nachteil: liegt nicht neben dem Code und wird nicht mitversioniert.
3. **ADRs als Markdown-Dateien im Repository:**
   - Vorteil: versioniert, im Review sichtbar, für Assistenten lesbar. Nachteil: ein wenig Disziplin nötig.

## Entscheidung

Wir dokumentieren wesentliche Entscheidungen als ADRs in `docs/adr/`, nach dem Ablauf in
[`README.md`](README.md) und mit der Vorlage [`template.md`](template.md).

## Konsequenzen

- Positiv: Entscheidungen und ihre Begründung bleiben nachvollziehbar.
- Negativ: Für jede größere Entscheidung kommt ein kurzer Schreibaufwand hinzu.
- Folgearbeiten: Offene Punkte aus der `CLAUDE.md` werden nach ihrer Klärung als ADRs festgehalten.
