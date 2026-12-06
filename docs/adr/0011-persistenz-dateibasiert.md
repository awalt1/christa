# 0011: Persistenz: Dateien im App-Speicher, keine Datenbank

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Hinweis:** Die Datei- und Ordnernamen sind englisch ([ADR 0022](0022-englische-datei-und-ordnernamen.md)),
  z. B. `content/`, `settings.yaml` und `history.yaml` statt `inhalt/`, `einstellungen.yaml` und `verlauf.yaml`.

## Kontext

Die App speichert drei Arten von Daten: die **Inhalte** (Konversationspfade und Bilder, ADR 0004, 0006, 0009),
die **Einstellungen** des Geräts (Ausrichtung, Auslösung, Sperrzeit, Kachelgröße, Sprachausgabe; sie stehen bewusst
nicht in der YAML, ADR 0009) und den **Verlauf** der gesprochenen Sätze. Alles muss vollständig offline funktionieren,
nach Absturz, Beenden und Neustart wieder da sein, und die Inhalte müssen sich ohne Werkzeuge zwischen Tablet und PC
austauschen lassen (ZIP-Paket, ADR 0006).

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

Wir nutzen **Dateien im privaten App-Speicher (Option 2)**, ohne Datenbank. Alle Dateien sind **YAML**: Das ist
für Menschen besser lesbar und kommentierbar als JSON, und die YAML-Bibliothek ist wegen ADR 0009 ohnehin
im Projekt. Für so kleine Dateien spielen die Nachteile von YAML (Einrückungsfehler, etwas langsamer) keine Rolle.

**Ablageort**

- Android: `filesDir` der App (privat, keine Speicherberechtigung nötig). Desktop: ein Benutzer-Datenordner.
  Der Pfad kommt über `expect`/`actual`, die übrige Logik ist gemeinsamer Code.
- `android:allowBackup="false"`: Keine Cloud-Sicherung durch Android. Alle Daten bleiben **lokal auf dem Gerät**,
  auch der Verlauf. Inhalte verlassen das Gerät nur durch den bewussten Export (ADR 0006).

**Aufbau**

```
<Datenordner>/
  inhalt/                 # aktiver Stand, entspricht einem entpackten Paket
    inhalt.yaml
    bilder/...
  einstellungen.yaml      # Einstellungen dieses Geräts
  verlauf.yaml            # zuletzt gesprochene Sätze
```

- **Inhalte:** YAML und Bilder wie in ADR 0006 und 0009, unverändert. Beim Start wird `inhalt.yaml` einmal gelesen
  und im Speicher gehalten. Im Betrieb liest die App keine Dateien nach, auch nicht für Kachelbilder, die einmal
  geladen sind.
- **Einstellungen:** Fehlende oder ungültige Werte werden durch Standardwerte ersetzt, unbekannte Schlüssel
  ignoriert. Eine Schema-Version ist nicht nötig, solange Felder nur ergänzt werden.
- **Verlauf („Nochmal sagen“):** bleibt **über App-Neustarts erhalten** und liegt ausschließlich lokal in
  `verlauf.yaml`. Er ist nicht Teil des Pakets, wird nie exportiert und nie übertragen.
  - Gespeichert wird der **gesprochene Satz als Text** (mit Zeitpunkt), nicht ein Verweis auf Kacheln. So bleibt der
    Verlauf nutzbar, wenn sich die Inhalte ändern oder ein Import den Stand ersetzt.
  - Die Länge ist begrenzt (Richtwert die letzten 50 Einträge, ältere fallen weg). Die genaue Zahl und die Frage,
    wie lange Einträge sinnvoll sind, klärt der Prototyp (Offener Punkt A).
  - Der Admin-Modus kann den Verlauf löschen.

**Sicheres Schreiben**

- **Einzelne Dateien** (`einstellungen.yaml`, `verlauf.yaml`, `inhalt.yaml` beim Speichern im Editor): in eine
  temporäre Datei im selben Ordner schreiben, auf den Datenträger schreiben (`fsync`), dann per atomarem
  Umbenennen ersetzen. So existiert zu jedem Zeitpunkt entweder die alte oder die neue vollständige Datei.
- **Verlauf im Alltagsbetrieb:** Der Eintrag wird nach dem Sprechen **im Hintergrund** geschrieben, nie vor oder
  während der Ausgabe und nie auf dem Oberflächen-Thread. Schlägt das Schreiben fehl (z. B. Speicher voll), bleibt das
  **ohne Meldung und ohne Folgen** für die Bedienung. Der Verlauf im Speicher bleibt gültig.
- **Editor-Speichern:** Neue Bilder werden zuerst kopiert, danach wird die `inhalt.yaml` atomar ersetzt.
  Nicht mehr referenzierte Bilder räumt die App später auf, nie vor dem erfolgreichen Schreiben der YAML.
- **Import (ganzer Stand):** Der neue Stand wird vollständig in `inhalt.neu/` aufgebaut und geprüft (ADR 0006).
  Dann: `inhalt/` → `inhalt.alt/`, `inhalt.neu/` → `inhalt/`, danach `inhalt.alt/` löschen.
  Beim Start gilt: Fehlt `inhalt/`, aber `inhalt.alt/` ist da, wird `inhalt.alt/` zurückbenannt (Absturz mitten im
  Austausch). Übrig gebliebene `inhalt.neu/` und `inhalt.alt/` werden gelöscht, wenn `inhalt/` vollständig ist.
- Schreibvorgänge im Editor und Import laufen nur im Admin-Modus und blockieren nie die Oberfläche der Alltagsansicht.

**Erststart mit Standardinhalt**

- Die App wird mit einem **umfangreichen Standardinhalt** ausgeliefert, der die üblichen Alltagsfälle abdeckt. Er liegt als
  Paket im Format von ADR 0006 in den Assets der App (also offline, ohne Download) und liegt im Repository
  neben dem Quellcode.
- **Erststart** heißt: Es gibt weder `inhalt/` noch `inhalt.alt/`. Dann wird das mitgelieferte Paket mit demselben
  Mechanismus wie ein Import (Prüfen, Aufbau in `inhalt.neu/`, atomarer Austausch) eingespielt. Dort lauten die
  Einstellungen auf Standardwerte.
- Ein später bewusst geleerter Stand (ADR 0009 erlaubt ihn) bleibt leer, denn `inhalt/` existiert dann, und der
  Standardinhalt wird **nicht** erneut eingespielt. Ein App-Update überschreibt die vorhandenen Inhalte nie.
- Der Standardinhalt ist **generisch**: keine Namen, keine Personen- oder Gesundheitsdetails (öffentliches
  Repository, siehe CLAUDE.md). Bilder und Emojis müssen GPL-3.0-kompatibel sein (ADR 0002, 0008). Der Inhalt
  selbst (Kategorien, Sätze, Reihenfolge) wird gemeinsam erarbeitet und ist nicht Teil dieses ADR.
  Persönliche Anpassungen entstehen im Admin-Modus oder per Import, nicht im Repository.

## Konsequenzen

- Positiv: keine Umwandlung zwischen Speicher und Austauschformat; Datenbestand ist ohne Werkzeuge einsehbar und
  im Notfall von Hand reparierbar; ein einziges Dateiformat (YAML) für alles; identischer Code auf Android und
  Desktop; keine Datenbank-Abhängigkeit; kein Abfluss von Daten durch Cloud-Sicherung.
  Die App ist nach der Installation sofort benutzbar.
- Negativ / in Kauf genommen: Die Atomarität beim Austausch ganzer Ordner ist eigener Code und braucht Tests
  (Abbruch an jeder Stelle). Bei Deinstallation der App sind die Daten weg, der regelmäßige Export bleibt die
  einzige Sicherung der Inhalte (ADR 0006); der Verlauf wird bewusst nicht gesichert. Der Verlauf enthält
  gesprochene Sätze und damit potenziell Privates; er bleibt auf dem Gerät und ist im Admin-Modus löschbar.
  Der APK wächst um den Standardinhalt.
- Folgearbeiten: Hilfsfunktionen für atomares Schreiben und Ordner-Austausch mit Abbruch-Tests; Pfad-`expect`/`actual`;
  Hintergrund-Schreiben des Verlaufs; Standardinhalt gemeinsam erarbeiten und als Paket ablegen;
  eventuell Admin-Funktion „Standardinhalt wiederherstellen“ (nur auf Wunsch, ersetzt den Stand wie ein Import);
  Verhalten bei unlesbarer `inhalt.yaml` oder vollem Speicher im ADR zur Robustheit.
