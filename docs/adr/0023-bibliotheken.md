# 0023: Bibliotheken: wenige Abhängigkeiten, Eingebautes zuerst

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Vor dem ersten Code stehen die Bibliotheken für YAML, ZIP, Dateizugriff und Navigation fest.
Rahmenbedingungen:

- **Verlässlichkeit vor Funktionsumfang:** Jede Abhängigkeit kann Fehler, Updates und Größe mitbringen.
- **GPL-3.0** ([ADR 0002](0002-lizenz-gpl-3.md)): Jede Bibliothek muss lizenzrechtlich vereinbar sein.
- **Ziele Android und Desktop** ([ADR 0003](0003-kotlin-multiplatform-compose.md)): Beide laufen auf der JVM,
  Java-Bibliotheken und die eingebauten Java-Klassen funktionieren also auf beiden. iOS ist für später offen.
- Das Inhaltsmodell ist ein Pfad aus Kacheln ([ADR 0004](0004-satzbausteine-als-pfad.md)), das YAML-Schema steht in
  [ADR 0017](0017-yaml-schema-label-text-englisch.md), Prüfung beim Einlesen in [ADR 0014](0014-robustheit.md).

## Betrachtete Optionen

**YAML**

1. **kaml** (auf Basis von kotlinx.serialization): YAML wird direkt zu Kotlin-Klassen, Fehlermeldungen mit Zeile und
   Spalte, läuft auch auf iOS.
2. **snakeyaml-engine:** bewährter Java-Parser, liefert aber nur Maps und Listen, die Umwandlung ist Handarbeit.
   Kein iOS.
3. **Jackson YAML:** mächtig, aber groß, arbeitet mit Reflection, vergrößert die APK. Kein iOS.
4. **YamlKt:** ähnlich wie kaml, wird aber wenig gepflegt.

**ZIP und Dateizugriff**

1. **`java.util.zip` und `java.nio.file`:** in Android und Java eingebaut, Lesen und Schreiben von ZIP,
   atomares Umbenennen (Android ab API 26, `minSdk` ist 29). Kein iOS.
2. **Okio:** plattformübergreifender Dateizugriff, kann ZIP lesen, aber nicht schreiben.
3. **Apache Commons Compress, zip4j:** mehr Formate und Verschlüsselung, die wir nicht brauchen.

**Navigation**

1. **Keine Bibliothek:** Der Kachelpfad ist selbst der Zustand (Liste der gewählten Kacheln, daraus der Satz).
2. **Navigation 3** (Jetpack, auch für Multiplatform): Bildschirmverlauf als selbst verwaltete Liste,
   passt zum Modell, ist aber eine weitere, noch junge Abhängigkeit.
3. **Navigation Compose (klassisch):** eigenes Verlaufsmodell, das nicht zum Satzaufbau passt.
4. **Decompose, Voyager:** fremde Konzepte, Voyager wird wenig gepflegt.

## Entscheidung

Wir halten die Abhängigkeiten klein und nutzen Eingebautes, wo es reicht:

| Bereich | Entscheidung |
|---|---|
| YAML | **kaml** mit **kotlinx.serialization** |
| ZIP | **`java.util.zip`** (eingebaut) |
| Dateien, atomares Schreiben | **`java.nio.file`** (eingebaut) |
| Navigation | **keine Bibliothek**: eigener Zustand für Pfad und Bildschirme |
| Nebenläufigkeit | **kotlinx.coroutines** |
| Zustand über Neuaufbau der Ansicht | **Lifecycle/ViewModel** in der Multiplatform-Fassung von JetBrains |
| Sprachausgabe | Android **`TextToSpeech`** (eingebaut), am Desktop ein einfacher Ersatz |
| HTTP (nur Update, ADR 0010) | **`HttpURLConnection`** (eingebaut), erst mit der Update-Funktion |

ZIP- und Dateicode liegt in einem gemeinsamen Quellordner für die beiden JVM-Ziele. Kommt iOS dazu, braucht es dort
eine eigene Umsetzung (`expect`/`actual`).

Wird der Admin-Modus später umfangreich, kann dort Navigation 3 nachgerüstet werden, ohne die Kachelansicht zu ändern.

**Noch offen:** das Laden der Bilder (Coil oder eigener Code, z. B. wegen der Drehung von Handyfotos). Das wird
entschieden, wenn die Bilder umgesetzt werden.

**Regel für neue Abhängigkeiten:** Jede weitere Bibliothek braucht einen Grund, der sich nicht mit Eingebautem
lösen lässt, und eine GPL-3.0-kompatible Lizenz. Werbe-, Analyse- und Telemetrie-Bibliotheken sind ausgeschlossen
(ADR 0010).

## Konsequenzen

- Positiv: Wenige Abhängigkeiten, kleine APK, wenig Angriffsfläche und wenig Pflegeaufwand. Alle genannten
  Bibliotheken stehen unter Apache-2.0 und sind mit GPL-3.0 vereinbar. Die Logik für Pfad und Satz ist ohne
  Bibliothek vollständig testbar.
- Negativ / in Kauf genommen: ZIP und Dateizugriff sind an die JVM gebunden, iOS bräuchte eigenen Code.
  Navigation im Admin-Modus ist zunächst Handarbeit.
- Folgearbeiten: Versionen beim Anlegen des Projekts zentral festhalten (`gradle/libs.versions.toml`);
  Bildladen entscheiden, wenn die Bilder drankommen.
