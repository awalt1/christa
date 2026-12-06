# 0002: Lizenz GPL-3.0

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Das Projekt wird in einem öffentlichen GitHub-Repository entwickelt und soll Open Source sein.
Die App richtet sich an Menschen, die auf Unterstützte Kommunikation angewiesen sind. Sie soll frei nutzbar
bleiben, auch wenn andere sie weiterentwickeln.

## Betrachtete Optionen

1. **MIT:** sehr kurz und freizügig.
   - Vorteil: maximale Freiheit für Weiterverwendung. Nachteil: Ableitungen dürfen geschlossen und verkauft werden.
2. **Apache-2.0:** freizügig, mit Patentklausel, im Android-Umfeld verbreitet.
   - Vorteil: rechtlich ausführlich. Nachteil: wie bei MIT sind geschlossene Ableitungen möglich.
3. **GPL-3.0:** Copyleft.
   - Vorteil: Wer die App verändert weitergibt, muss den Quellcode unter derselben Lizenz offenlegen.
     Verbesserungen bleiben so der Gemeinschaft erhalten.
   - Nachteil: Abhängigkeiten müssen GPL-3.0-kompatibel sein. Proprietäre Weiterverwendung ist ausgeschlossen.

## Entscheidung

Das Projekt steht unter der **GNU General Public License v3.0** (Datei [`LICENSE`](../../LICENSE)).

## Konsequenzen

- Positiv: Die App und alle weitergegebenen Ableitungen bleiben frei.
- In Kauf genommen: Bei jeder Bibliothek und jedem Asset (Icons, Bilder, Töne) prüfen wir die Lizenz-Kompatibilität.
  Unproblematisch sind z. B. Apache-2.0, MIT, BSD, LGPL und CC0. Inkompatibel sind z. B. proprietäre Lizenzen
  und Assets mit „Non-Commercial“-Klauseln.
- Folgearbeiten: Den Rechteinhaber für Copyright-Hinweise (README, ggf. Dateiköpfe) festlegen, sobald der Projektname steht.
  *Klarstellung (2026-12-06):* Rechteinhaber ist allein der GitHub-Account `awalt1`.
  Hinweis: `Copyright (C) 2026 awalt1`.
