# 0003: Kotlin Multiplatform mit Compose Multiplatform

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Die App läuft zunächst nur auf einem Android-Tablet (Android 10, API 29). Später soll ein Wechsel auf iOS möglich sein.
Entwickelt wird unter Windows. Ein schneller Entwicklungszyklus am PC ist erwünscht: Oberfläche am PC starten
bzw. emulieren, erst am Ende die APK aufs Gerät bringen.

## Betrachtete Optionen

1. **Reines Android mit Jetpack Compose**
   - Vorteile: einfachster Aufbau, kein Multiplattform-Overhead.
   - Nachteile: Ein späterer iOS-Wechsel bedeutet im Wesentlichen eine Neuentwicklung.
2. **Kotlin Multiplatform (KMP) mit Compose Multiplatform**
   - Vorteile: Oberfläche, Datenmodell und Logik liegen in einem gemeinsamen Modul. Ein Desktop-Target (JVM)
     erlaubt das Starten der Oberfläche direkt am Windows-PC. Der iOS-Wechsel bleibt offen.
   - Nachteile: Mehr Projektstruktur. Plattformspezifisches (Sprachausgabe, Dateizugriff, Ton) braucht `expect`/`actual`.

## Entscheidung

Wir nutzen **Kotlin Multiplatform mit Compose Multiplatform**.

- Ziele: `commonMain` (Datenmodell, Logik, Oberfläche), `androidMain` (Zielplattform), `desktopMain` (JVM, für schnelle
  Entwicklung und Tests am PC). `iosMain` kommt erst bei Bedarf dazu.
- Plattformabhängiges wird hinter Schnittstellen in `commonMain` gekapselt: Sprachausgabe, Tonwiedergabe (Klingel),
  Dateizugriff, Einstellungen. Am Desktop genügen einfache Ersatzimplementierungen.

## Konsequenzen

- Positiv: Schnelle Iteration am PC, gemeinsamer Code, offener Weg zu iOS.
- In Kauf genommen: Ein iOS-Build braucht einen Mac (oder Mac-CI) und für die Verteilung ein Apple-Developer-Konto.
  GPL-3.0 ([ADR 0002](0002-lizenz-gpl-3.md)) ist mit den Bedingungen des App Stores schwer vereinbar. Das ist vor einem
  iOS-Schritt zu klären, spricht aber nicht gegen die jetzige Entscheidung.
- Abhängigkeiten sind weiterhin auf GPL-3.0-Kompatibilität zu prüfen.
- Folgearbeiten: Projektgerüst mit Gradle anlegen; Voraussetzung ist ein installiertes JDK und Android SDK samt Emulator.
