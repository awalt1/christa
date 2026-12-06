# 0011: Persistenz: Dateien im App-Speicher, keine Datenbank

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Die App speichert zwei Arten von Daten: die **Inhalte** (Konversationspfade und Bilder, ADR 0004, 0006, 0009) und die
**Einstellungen** des Geräts (Ausrichtung, Auslösung, Sperrzeit, Kachelgröße, Sprachausgabe; sie stehen bewusst nicht
in der YAML, ADR 0009). Beides muss vollständig offline funktionieren, nach Absturz und Neustart wieder da sein und
sich ohne Werkzeuge zwischen Tablet und PC austauschen lassen (ZIP-Paket, ADR 0006).

Die App läuft auf Android und als Desktop-Variante (ADR 0003). Die Persistenz darf nicht an eine Plattform
gebunden sein. Leitprinzip: Verlässlichkeit vor Funktionsumfang. Die Person darf nie wegen fehlerhafter oder
halb geschriebener Daten vor einer leeren oder blockierten App stehen.

Das Verhalten bei beschädigten Daten, Autostart und Bildschirm-Timeout gehört zu einem eigenen ADR (Robustheit).
Hier geht es um Format, Ablageort und sicheres Schreiben.

## Betrachtete Optionen

1. **Datenbank (SQLite/Room oder SQLDelight):**
   - Vorteile: Transaktionen, Abfragen.
   - Nachteile: Das Paketformat (YAML und Bilder) müsste in beide Richtungen umgewandelt werden. Der Datenbestand
     ist klein (wenige hundert Kacheln), Abfragen werden nicht gebraucht. Zusätzliche Abhängigkeit, schwer von Hand
     zu prüfen oder zu reparieren.
2. **Dateien im App-Speicher, Inhalt im Paketformat entpackt:** der aktive Stand ist dieselbe Struktur wie ein
   entpacktes Paket (`inhalt.yaml` und `bilder/`).
   - Vorteile: Export ist reines Zippen, Import reines Entpacken, keine Umwandlung. Lesbar, einfach zu prüfen.
   - Nachteile: Atomarität muss selbst sichergestellt werden.
3. **Plattform-Mechanismen für Einstellungen (SharedPreferences, DataStore):** laufen nicht auf dem Desktop,
   erzwingen getrennten Code je Plattform.

## Entscheidung

Wir nutzen **Dateien im privaten App-Speicher (Option 2)**, ohne Datenbank.

**Ablageort**

- Android: `filesDir` der App (privat, keine Speicherberechtigung nötig). Desktop: ein Benutzer-Datenordner.
  Der Pfad kommt über `expect`/`actual`, die übrige Logik ist gemeinsamer Code.
- `android:allowBackup="false"`: Keine Cloud-Sicherung durch Android. Die App bleibt auch beim Speichern offline,
  und Inhalte verlassen das Gerät nur durch den bewussten Export (ADR 0006).

**Aufbau**

```
<Datenordner>/
  inhalt/                 # aktiver Stand, entspricht einem entpackten Paket
    inhalt.yaml
    bilder/...
  einstellungen.json      # Einstellungen dieses Geräts
```

- **Inhalte:** YAML und Bilder wie in ADR 0006 und 0009, unverändert. Beim Start wird `inhalt.yaml` einmal gelesen
  und im Speicher gehalten. Im Betrieb liest die App keine Dateien nach, auch nicht für Kachelbilder, die einmal
  geladen sind.
- **Einstellungen:** JSON (kotlinx.serialization, ohnehin im Projekt). Fehlende oder ungültige Werte werden durch
  Standardwerte ersetzt, unbekannte Schlüssel ignoriert. Eine Schema-Version ist nicht nötig, solange Felder nur
  ergänzt werden.
- **Verlauf („Nochmal sagen“):** wird **nicht** gespeichert, sondern nur im Arbeitsspeicher gehalten. Das schützt
  die Privatsphäre und hält die Persistenz klein. Ob das im Alltag reicht, klärt sich im Prototyp (Offener Punkt A).

**Sicheres Schreiben**

- **Einzelne Dateien** (`einstellungen.json`, `inhalt.yaml` beim Speichern im Editor): in eine temporäre Datei im
  selben Ordner schreiben, auf den Datenträger schreiben (`fsync`), dann per atomarem Umbenennen ersetzen.
  So existiert zu jedem Zeitpunkt entweder die alte oder die neue vollständige Datei.
- **Editor-Speichern:** Neue Bilder werden zuerst kopiert, danach wird die `inhalt.yaml` atomar ersetzt.
  Nicht mehr referenzierte Bilder räumt die App später auf, nie vor dem erfolgreichen Schreiben der YAML.
- **Import (ganzer Stand):** Der neue Stand wird vollständig in `inhalt.neu/` aufgebaut und geprüft (ADR 0006).
  Dann: `inhalt/` → `inhalt.alt/`, `inhalt.neu/` → `inhalt/`, danach `inhalt.alt/` löschen.
  Beim Start gilt: Fehlt `inhalt/`, aber `inhalt.alt/` ist da, wird `inhalt.alt/` zurückbenannt (Absturz mitten im
  Austausch). Übrig gebliebene `inhalt.neu/` und `inhalt.alt/` werden gelöscht, wenn `inhalt/` vollständig ist.
- Alle Schreibvorgänge laufen außerhalb des Bedienvorgangs der Person (nur im Admin-Modus bzw. beim Import) und
  blockieren nie die Oberfläche der Alltagsansicht.

**Erststart**

- Gibt es noch keinen Stand, legt die App einen **leeren, gültigen** Stand an (ADR 0009 erlaubt ihn) und startet
  normal. Fehlende Einstellungen ergeben die Standardwerte. Beispielinhalte lassen sich als Paket importieren.

## Konsequenzen

- Positiv: keine Umwandlung zwischen Speicher und Austauschformat; Datenbestand ist ohne Werkzeuge einsehbar und
  im Notfall von Hand reparierbar; identischer Code auf Android und Desktop; keine Datenbank-Abhängigkeit;
  kein Abfluss von Daten durch Cloud-Sicherung.
- Negativ / in Kauf genommen: Die Atomarität beim Austausch ganzer Ordner ist eigener Code und braucht Tests
  (Abbruch an jeder Stelle). Bei Deinstallation der App sind die Daten weg, der regelmäßige Export bleibt die
  einzige Sicherung (ADR 0006). Der Verlauf geht beim Beenden der App verloren.
- Folgearbeiten: Hilfsfunktionen für atomares Schreiben und Ordner-Austausch mit Abbruch-Tests; Pfad-`expect`/`actual`;
  Verhalten bei unlesbarer `inhalt.yaml` oder vollem Speicher im ADR zur Robustheit; Hinweis auf Export im Admin-Modus
  regelmäßig prüfen.
