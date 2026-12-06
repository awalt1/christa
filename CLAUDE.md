# CLAUDE.md

Leitfaden für Claude Code (und andere Mitwirkende) in diesem Repository.

## Projektstatus

**Phase: Konzept & Planung.** Es gibt noch keinen Code, und es wird auch noch keiner geschrieben.
Zuerst werden die offenen Punkte unten geklärt und als ADRs festgehalten.

Die Ursprungsfassung der Projektidee liegt in [`docs/projektbeschreibung.md`](docs/projektbeschreibung.md).

## Öffentliches Repository & Datenschutz (verbindlich)

- Dieses Repository ist **öffentlich** und steht unter einer Open-Source-Lizenz.
- **Keine persönlichen Informationen** über die Nutzerin oder ihr Umfeld ins Repository schreiben:
  keine Namen, keine Gesundheitsdetails, keine Fotos, keine konkreten Kachelinhalte mit Personenbezug.
  Das gilt auch für Commit-Messages, ADRs, Issues und Beispieldaten.
- Persönliche Informationen stehen ausschließlich in `CLAUDE.local.md` (per `.gitignore` ausgeschlossen).
- Im Repository werden Anforderungen nur verallgemeinert formuliert (z. B. „6–8 Kacheln pro Seite“ statt Diagnose).
- Beispiel- und Testdaten sind generisch und erfunden. Echte Konfigurationen und Exporte gehören nach `/private/`
  (ignoriert) oder bleiben ganz außerhalb des Repositorys.

## Projektidee

Eine Android-App für **Unterstützte Kommunikation (AAC)** für eine ältere Person, die geistig vollständig fit ist,
sich aber motorisch stark eingeschränkt und sprachlich nur begrenzt äußern kann.
Die Person wählt über große Kacheln (Bild + Text) in einer flachen Hierarchie (höchstens 2–3 Ebenen) eine Aussage aus.
Das Tablet spricht sie dann per Sprachausgabe vor. Ziel: Jede vollständige Aussage ist nach spätestens 2–3 Klicks erreicht.

Kernelemente des Erstentwurfs (noch zu prüfen):

- **Drei Bildschirmzonen:** Kopfleiste (aktueller Satz, „Nochmal sagen“, Zurück, Startseite, Schnellzugriff,
  Verlauf, Admin-Symbol), Kachelfläche mit Blätter-Buttons sowie ein Panel für Schnellzugriff
  (Klingel, Notfall/Schmerzen, Ja/Nein/Moment) und Verlauf.
- **Motorische Ergonomie:** Kachelgröße einstellbar, Auslösung beim Berühren (Touch-Down) mit anschließender
  Sperrzeit gegen Doppelauslösung, große Blätter-Buttons statt Wischen.
- **Personalisierung:** Ein Admin-Modus direkt auf dem Gerät zum Anlegen und Bearbeiten von Kacheln,
  dazu YAML-Export und -Import für den Abgleich (mit Validierung und Backup).
- **Distribution:** APK direkt aufs Gerät, optional Update-Prüfung gegen GitHub Releases.

## Rahmenbedingungen (gesetzt)

- **Zielgerät:** Lenovo Yoga Smart Tab YT-X705F, Android 10 (API 29), 10,1", Kickstand, eingebaute Lautsprecher.
  `minSdk = 29`.
- **Vollständig offline:** Inhalte, Bilder, Konfiguration und Sprachausgabe liegen lokal. Ohne Netz darf nichts fehlen.
- **Kein Backend, kein Server, kein Play Store, kein Developer Account.**
- **Sprachausgabe:** Android-eigenes TextToSpeech mit deutschem Offline-Sprachpaket.
- **Entwicklung unter Windows**, ohne macOS oder Xcode. Kenntnisse in Kotlin und Java sind vorhanden.
- **Sprache:** Die App, die Doku (CLAUDE.md, ADRs, `docs/`) und die Kommunikation sind Deutsch.
  Nur die `README.md` ist **Englisch**, damit das Projekt international auffindbar ist.
- **Kachelgröße:** Ausgelegt auf etwa **6–8 Kacheln pro Seite** auf dem 10"-Display. Kleine Bedienelemente
  wie eine Handy-Tastatur sind nicht nutzbar.
- **Aufstellung:** Das Tablet liegt im Alltag auf dem Tisch. Daraus folgen: Blendwirkung beachten und keine
  automatische Drehung des Bildschirms.
- **Öffentliches GitHub-Repository unter GPL-3.0** ([ADR 0002](docs/adr/0002-lizenz-gpl-3.md)), Releases
  ebenfalls öffentlich. Jede Abhängigkeit und jedes Asset (Icons, Bilder, Töne) muss GPL-3.0-kompatibel sein.

## Rahmenbedingungen (vorgeschlagen, ADR ausstehend)

- **Tech-Stack:** Kotlin + Compose. Offen ist, ob Kotlin Multiplatform mit Compose Multiplatform oder reines
  Android mit Jetpack Compose (siehe offene Punkte).
- **Persistenz:** Dateibasiert (YAML/JSON im App-Speicher), keine Datenbank.

## Offene Punkte

Geklärte Punkte werden hier entfernt und als ADR in `docs/adr/` festgehalten.

### 0. Nutzerin, Umfeld, Zielsetzung (Grundlage für alles Weitere)

- **Rechteinhaber** für die Copyright-Hinweise festlegen. Der Projektname `christa` bleibt.
  Die Auffindbarkeit läuft über README, Repo-Beschreibung und GitHub-Topics.
- Auslösemodus: Touch-Down, Loslassen oder Verweildauer? Am besten am Gerät ausprobieren.
- Freie Sätze: Wird eine **Buchstabentafel** gebraucht? Bei 6–8 Kacheln pro Seite ginge das nur mehrstufig
  (erst Buchstabengruppe, dann Buchstabe) bzw. mit Wortvorschlägen.
- Ausrichtung: Hoch- oder Querformat (fest)?
- Klingel und Notfall: Wer muss die Klingel hören? Erwartet jemand von „Notfall“ eine echte Alarmierung?

### A. UX und Menüführung

- Inhalt der Kacheln: vollständige Sätze oder Satzbausteine („Kombiniere & Komplettiere“, Grammatik)?
- Hauptkategorien und Vokabular: Erstbefüllung, Kernvokabular, Personen.
- Schnellzugriff: dauerhaft sichtbar oder aufklappbar? Welche Buttons gehören dazu?
- Verlauf und „Nochmal sagen“: Verhalten im Alltag.
- Feste Kachelpositionen (motorisches Gedächtnis) oder responsives Umfließen? Feste Ausrichtung?
- Blättern statt Scrollen (seitenweise, feste Raster).
- Auslösemodus: Touch-Down, Loslassen oder Verweildauer, jeweils mit Sperrzeit. Einstellbar?
- Zusammenspiel mit Android-Bedienungshilfen (Touch-Verzögerung, Bildschirm fixieren) und Kiosk-Betrieb.
- Farben, Kontraste, Schriftgrößen, Blendwirkung; akustisches oder haptisches Feedback.
- Schutz des Admin-Zugangs gegen versehentliches Auslösen.

### B. Technik

- **KMP + Compose Multiplatform oder reines Android + Jetpack Compose** (ADR).
- TTS auf dem Zielgerät: Qualität der deutschen Offline-Stimme. Wird nur das Ergebnis vorgelesen oder auch jeder Zwischenschritt?
- Datenmodell und YAML-Schema (stabile IDs, Ebenen, Kacheln, Farben, Bildreferenzen, Einstellungen, Schema-Version).
- Abgleich zwischen Änderungen auf dem Tablet und am PC: Wer ist führend, wird ersetzt oder zusammengeführt?
- Transportweg für YAML und Bilder (Export-Paket z. B. als ZIP, Storage Access Framework, USB).
- Bild-Handling: Skalierung beim Import, Ablage, Referenzierung.
- GitHub-Update: öffentliches Repo oder separates Release-Repo, `latest.json`, Prüfung nur im Admin-Modus,
  Signierschlüssel (Verwaltung und Backup).
- Robustheit: atomares Speichern, Backups, Verhalten nach Absturz oder Neustart, Autostart, Bildschirm-Timeout.

## Nächste Schritte

1. Offene Punkte aus Abschnitt 0 klären.
2. Gerät prüfen: USB-Debugging, deutsche Offline-TTS, Bedienungshilfen, Bildschirm fixieren.
3. Papier- oder Klick-Prototyp des Layouts mit der Person testen.
4. ADRs zu Tech-Stack, Datenmodell und Update-Mechanismus.
5. Danach: technischer Durchstich (Proof of Concept) auf dem Tablet.

## Architekturentscheidungen (ADRs)

- Wesentliche Entscheidungen werden als ADR in `docs/adr/` dokumentiert.
- Anleitung und Index: [`docs/adr/README.md`](docs/adr/README.md), Vorlage: [`docs/adr/template.md`](docs/adr/template.md).
- Vor Änderungen an Architektur oder Technologie: die bestehenden ADRs lesen und beachten.
- Wird eine neue grundlegende Entscheidung getroffen, ein ADR vorschlagen (Status `Vorgeschlagen`),
  statt die Entscheidung stillschweigend im Code zu treffen.
- Akzeptierte ADRs nicht umschreiben, sondern durch ein neues ADR ersetzen.

## Arbeitsweise

- Projektsprache: Deutsch (Ausnahme: `README.md` auf Englisch).
- Branch: `main`.
- **Commits:** Claude committet selbstständig nach jedem abgeschlossenen Arbeitsschritt und formuliert die
  Commit-Message selbst (Deutsch, kurze Betreffzeile, bei Bedarf ein erklärender Text). Vor jedem Commit prüfen,
  dass keine persönlichen Informationen enthalten sind.
- Leitprinzip: **Verlässlichkeit vor Funktionsumfang.** Die App ist das Sprachrohr eines Menschen.
  Sie muss sofort starten, darf keine Daten verlieren und darf die Person nie mit Dialogen oder Fehlermeldungen blockieren.
