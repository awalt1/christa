# CLAUDE.md

Leitfaden für Claude Code (und andere Mitwirkende) in diesem Repository.

## Projektstatus

**Phase: Umsetzung.** Die Grundsatzentscheidungen stehen in den ADRs. Es gibt **keinen separaten Klick-Prototyp**:
Die App wird direkt gebaut, im Android-Emulator unter Windows ausprobiert und ist selbst der Prototyp.
Wo ADRs „im Prototyp prüfen“ sagen, ist diese App gemeint (erst im Emulator, später auf dem Tablet mit der Person).
Werte, die dort geprüft werden sollen (Maße, Sperrzeit, Haltedauer, Farben), werden als Einstellung oder zentrale
Konstante gebaut, damit sie sich leicht nachjustieren lassen.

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
Die Person wählt über große Kacheln (Bild + Text) in einer flachen Hierarchie (in der Regel 2–3 Ebenen) eine Aussage aus.
Das Tablet spricht sie dann per Sprachausgabe vor. Ziel: Eine vollständige Aussage ist in der Regel nach 2–3 Klicks
erreicht. In besonderen Fällen dürfen es auch mehr sein, häufige Aussagen bleiben aber immer schnell erreichbar.

Kernelemente des Erstentwurfs (noch zu prüfen):

- **Drei Bildschirmzonen:** Kopfleiste (aktueller Satz, „Nochmal sagen“, Zurück, Startseite, Schnellzugriff,
  Verlauf, Admin-Symbol), Kachelfläche mit Blätter-Buttons sowie ein Panel für Schnellzugriff
  (Klingel, Notfall/Schmerzen, Ja/Nein/Moment) und Verlauf.
- **Motorische Ergonomie:** Kachelgröße einstellbar, Auslösung beim Berühren (Touch-Down) mit anschließender
  Sperrzeit gegen Doppelauslösung, große Blätter-Buttons statt Wischen.
- **Personalisierung:** Ein Admin-Modus direkt auf dem Gerät zum Anlegen und Bearbeiten von Kacheln,
  dazu Export und Import als ZIP-Paket aus YAML und Bildern für den Abgleich (mit Validierung, Import ersetzt den Stand).
- **Distribution:** APK über GitHub Releases mit Update-Prüfung in der App. Play Store und F-Droid sind vorbereitet
  mit einer eigenen Store-Variante ohne Update-Funktion ([ADR 0034](docs/adr/0034-verteilung-ueber-app-stores.md)).

## Rahmenbedingungen (gesetzt)

- **Zielgerät:** Lenovo Yoga Smart Tab YT-X705F, Android 10 (API 29), 10,1", Kickstand, eingebaute Lautsprecher.
  `minSdk = 29`.
- **Vollständig offline:** Inhalte, Bilder, Konfiguration und Sprachausgabe liegen lokal. Ohne Netz darf nichts fehlen.
- **Kein Backend, kein Server.** Verteilt wird über GitHub Releases. Der Play Store ist vorbereitet (Store-Variante,
  Texte, Grafiken), aber vorerst zurückgestellt, weil das Google-Entwicklerkonto Geld kostet
  ([ADR 0034](docs/adr/0034-verteilung-ueber-app-stores.md)).
- **Sprachausgabe:** Android-eigenes TextToSpeech mit deutschem Offline-Sprachpaket.
- **Entwicklung unter Windows**, ohne macOS oder Xcode. Kenntnisse in Kotlin und Java sind vorhanden.
  Zuerst am PC entwickeln und emulieren (Desktop-Target, Android-Emulator), die Prüfung auf dem Gerät folgt am Ende.
- **Sprache:** Die Doku (CLAUDE.md, ADRs, `docs/`) und die Kommunikation sind Deutsch. Die App ist zweisprachig
  (Deutsch und Englisch, Auswahl beim ersten Start und in den Optionen, [ADR 0025](docs/adr/0025-zweisprachigkeit.md)).
  Schwerpunkt bleibt Deutsch: Der Standardinhalt wird auf Deutsch gepflegt, der englische ist eine Übersetzung.
  Feste Texte der App stehen in `shared/.../i18n/` (`StringsDe`, `StringsEn`), nie direkt im Oberflächencode.
  Nur die `README.md` ist **Englisch**, damit das Projekt international auffindbar ist. Die **Schlüssel in YAML-Dateien**
  sind ebenfalls englisch, die Inhalte (Beschriftungen, Sätze, Namen) deutsch (ADR 0017). Auch alle festen Datei- und
  Ordnernamen der App sind englisch (`content.yaml`, `images/`, `settings.yaml`, `history.yaml`,
  [ADR 0022](docs/adr/0022-englische-datei-und-ordnernamen.md)).
- **Kachelgröße:** Ausgelegt auf etwa **6–8 Kacheln pro Seite** auf dem 10"-Display. Kleine Bedienelemente
  wie eine Handy-Tastatur sind nicht nutzbar.
- **Aufstellung:** Das Tablet liegt im Alltag auf dem Tisch. Daraus folgen: Blendwirkung beachten und keine
  automatische Drehung des Bildschirms (die Ausrichtung ist eine manuelle Einstellung, siehe ADR 0005).
- **Rechteinhaber:** `awalt1` (GitHub-Account), Hinweis `Copyright (C) 2026 awalt1`.
- **Öffentliches GitHub-Repository unter GPL-3.0** ([ADR 0002](docs/adr/0002-lizenz-gpl-3.md)), Releases
  ebenfalls öffentlich. Jede Abhängigkeit und jedes Asset (Icons, Bilder, Töne) muss GPL-3.0-kompatibel sein.

- **Tech-Stack:** Kotlin Multiplatform mit Compose Multiplatform, Ziele Android und Desktop (JVM, für schnelle
  Entwicklung am PC); iOS später ([ADR 0003](docs/adr/0003-kotlin-multiplatform-compose.md)).
- **App-ID und Paketname:** `io.github.awalt1.christa`, unveränderlich für die gesamte Lebensdauer der App
  ([ADR 0021](docs/adr/0021-app-id.md)).
- **Bibliotheken:** wenige Abhängigkeiten, Eingebautes zuerst: kaml mit kotlinx.serialization für YAML,
  `java.util.zip` und `java.nio.file`, keine Navigationsbibliothek, Lifecycle/ViewModel von JetBrains.
  Jede neue Abhängigkeit braucht einen Grund und eine GPL-3.0-kompatible Lizenz
  ([ADR 0023](docs/adr/0023-bibliotheken.md)).
- **Inhaltsmodell:** Sätze entstehen aus Satzbausteinen (ganze Wortgruppen) entlang eines Pfads
  ([ADR 0004](docs/adr/0004-satzbausteine-als-pfad.md)).
- **Bildschirmgrößen:** Die Oberfläche ist auf 1280 × 800 dp (Zieltablet quer) ausgelegt und wird auf anderen Geräten
  als Ganzes proportional skaliert, auf dem Zieltablet mit Faktor genau 1 ([ADR 0033](docs/adr/0033-proportionale-skalierung.md)).
- **Ausrichtung:** Quadratische Kacheln. Vorerst fest im Querformat. Hochformat als manuelle Admin-Einstellung
  ist für später vorgesehen, keine Auto-Drehung ([ADR 0005](docs/adr/0005-ausrichtung-quadratische-kacheln.md)).

- **Austausch:** ZIP-Paket mit `content.yaml` und `images/` (relative Pfade, JPEG/PNG), Import ersetzt den Stand atomar,
  kein automatisches Backup ([ADR 0006](docs/adr/0006-export-import-paket-zip.md), Namen nach ADR 0022).
- **Kachelmotiv:** pro Kachel entweder ein Bild oder ein bis drei Emojis ([ADR 0007](docs/adr/0007-kachelmotiv-bild-oder-emoji.md)).
  Emojis werden mit mitgelieferten OpenMoji-Grafiken gezeichnet, CC BY-SA 4.0, Namensnennung nötig
  ([ADR 0008](docs/adr/0008-openmoji-als-emoji-grafiken.md)).
- **YAML-Schema:** verschachtelter Baum aus Kacheln (`tiles`, `children`) mit `schema`-Version, englischen Schlüsseln,
  Farben als Hex, Reihenfolge von oben links nach unten rechts. Jede Kachel hat die Pflichtfelder `label` (Anzeige)
  und `text` (gesprochen) ([ADR 0017](docs/adr/0017-yaml-schema-label-text-englisch.md), ersetzt ADR 0009).
  Konfigurierbar sind nur die Hauptkonversationspfade und die Personen. Schnellzugriff, Klingel, Notfall, Admin-Menü
  und App-Einstellungen sind fest in der App und nicht in der YAML.
- **Update:** In der Variante `github` manuell im Admin-Modus über die GitHub-API des Haupt-Repositorys (`releases/latest`), APK-Download und
  Installation über den System-Dialog. Nur ein Schlüssel für alles (auch Debug), nie im Repository, zweifach gesichert, Releases lokal
  gebaut und signiert ([ADR 0010](docs/adr/0010-update-ueber-github-releases.md)).
- **Persistenz:** Dateien im privaten App-Speicher, alles YAML, keine Datenbank, keine Cloud-Sicherung. Der Verlauf
  bleibt lokal über Neustarts erhalten. Beim Erststart wird ein umfangreicher, generischer Standardinhalt aus den
  Assets eingespielt ([ADR 0011](docs/adr/0011-persistenz-dateibasiert.md)).
- **Standard neu laden:** Eigene Änderungen werden über die Kachel-ids gegen den gespeicherten Ausgangsstand
  (`base.yaml`, je Sprache) erkannt und auf den neuen Standard übertragen. Nicht Zuordenbares wird geparkt
  (`pending.yaml`), der Stand davor liegt als Sicherung in `previous/`. Im Standard die **ids stabil halten**
  ([ADR 0032](docs/adr/0032-eigene-aenderungen-beim-neuladen.md)).
- **Robustheit:** YAML wird beim Einlesen geprüft, nur Geprüftes wird gespeichert. Unlesbare Dateien werden beiseitegelegt
  und mit Standardwerten ersetzt. Bei Absturz startet die App neu, das Display bleibt an, bei Ausfall der Sprachausgabe
  bleibt der Satz sichtbar. Autostart ist zurückgestellt ([ADR 0014](docs/adr/0014-robustheit.md)).
- **Kacheln ohne Sprachausgabe:** Das Feld `speak: false` lässt eine Kachel eine Ebene öffnen, ohne dass sie
  gesprochen wird oder zum Satz gehört (Themenkacheln). `sentence` ersetzt auf jeder Ebene den Pfadsatz
  ([ADR 0015](docs/adr/0015-kacheln-ohne-sprachausgabe.md)). Jede Kachel mit Unterkacheln zeigt automatisch „…“
  hinter ihrem `label`, es steht nicht in der YAML ([ADR 0018](docs/adr/0018-weiterfuehrende-kacheln-auslassungspunkte.md)).
- **Personen:** Personen und Tiere werden einmal im Optionsmenü angelegt (`people`) und mit dem Inhalt exportiert.
  Kacheln mit `{name}`/`{dative}`/`{accusative}` erscheinen einmal je Person, darunter gilt die gewählte Person
  (Personenseite). Es werden immer alle Personen gezeigt, `only: humans`/`only: animals` filtert. Das Standardpaket
  enthält nur die neutralen Platzhalter `person1` und `animal1` ([ADR 0016](docs/adr/0016-personen-und-platzhalter.md),
  [ADR 0035](docs/adr/0035-neutrale-platzhalter-personen.md)).
- **Freitext:** Die App fügt am Ende jeder Ebene die Kachel „anderes…“ ein. Sie öffnet eine große QWERTZ-Tastatur,
  in der der bisherige Pfadsatz schon steht, mit Autovervollständigung und Vorschlag fürs nächste Wort. Die Wortliste
  kombiniert Untertitel-Häufigkeiten (FrequencyWords, CC BY-SA 4.0) mit der Schreibung aus den Leipzig-Korpora (CC BY).
  Gelerntes liegt in `learned.yaml` und lässt sich zur Auswertung getrennt vom Inhalt exportieren
  ([ADR 0028](docs/adr/0028-freitext-tastatur-mit-wortvorschlaegen.md)).

## Offene Punkte

Geklärte Punkte werden hier entfernt und als ADR in `docs/adr/` festgehalten.

### 0. Nutzerin, Umfeld, Zielsetzung (Grundlage für alles Weitere)

- Bedienung, Sprachausgabe, Klingel und Notfall: entschieden in [ADR 0012](docs/adr/0012-bedienung-und-sprachausgabe.md)
  (Status `Akzeptiert`). Auslösemodus, Haltedauer und Lautstärken werden im Prototyp mit der Person getestet.

### A. UX und Menüführung

- Hauptkategorien und Vokabular: [`docs/standardinhalt.md`](docs/standardinhalt.md), im Dezember 2026 überarbeitet
  (elf Themen auf der Startseite, darunter Satzbausteine, rund 5000 Kacheln). Grundlage sind
  [ADR 0015](docs/adr/0015-kacheln-ohne-sprachausgabe.md) und [ADR 0016](docs/adr/0016-personen-und-platzhalter.md)
  (beide `Akzeptiert`). Ob die Themen auf Anhieb gefunden werden, wird mit der Person geprüft.
- Bildschirmaufbau (Kopfleiste, festes Panel von oben nach unten Notfall, Klingel, Verlauf, Ja, Nein, Startseite,
  [ADR 0027](docs/adr/0027-panel-immer-sichtbar.md), [ADR 0029](docs/adr/0029-panel-reihenfolge-und-tastatur.md);
  auf der Tastatur nur Notfall und Startseite):
  Entschieden in [ADR 0013](docs/adr/0013-bildschirmaufbau.md) (Status `Akzeptiert`). Blättern über Leisten oben und
  unten mit angeschnittener Nachbarreihe ([ADR 0026](docs/adr/0026-blaetterleisten-mit-vorschau.md)).
- Zusammenspiel mit Android-Bedienungshilfen (Touch-Verzögerung, Bildschirm fixieren) und Kiosk-Betrieb.
- Farben: helle Kacheln mit farbigem Rand oder Streifen ([ADR 0020](docs/adr/0020-helle-kacheln-farbiger-rand.md)).
  Farbwerte, Kontraste, Schriftgrößen und Blendwirkung nach dem Prototyp.

### B. Technik

- TTS: Die deutsche Offline-Stimme auf dem Zielgerät ist geprüft und vorerst ausreichend.
  Teilschritte werden gesprochen und sind abschaltbar (ADR 0012). Am Pfadende wird der ganze Satz gesprochen
  statt des letzten Bausteins ([ADR 0019](docs/adr/0019-ganzer-satz-am-pfadende.md)).

## Projektaufbau und Bauen

Drei Gradle-Module (AGP 9 verlangt, dass die Android-App ein eigenes Modul neben dem Multiplatform-Code ist):

- `shared/`: gemeinsamer Code für Android und Desktop (`commonMain`), plattformspezifisch in `androidMain` und
  `desktopMain`. Hier entsteht fast alles: Datenmodell, Pfad und Satz, YAML, Oberfläche.
- `androidApp/`: Start-Activity, Manifest, App-ID und Signatur.
- `desktopApp/`: Fenster für die Entwicklung am PC (1280 × 800 dp, entspricht dem Zieltablet im Querformat).

Versionen stehen zentral in `gradle/libs.versions.toml`. Der Signaturschlüssel liegt außerhalb des Repositorys,
Gradle liest ihn aus `~/.gradle/gradle.properties` (`christa.signing.*`). Fehlt er, bricht der Android-Build ab (ADR 0010).

Kommandozeile (Java aus Android Studio, z. B. `JAVA_HOME=C:\Program Files\Android\Android Studio\jbr`):

- Desktop starten: `gradlew :desktopApp:run`
- Im Emulator installieren: `gradlew :androidApp:installGithubDebug` (Emulator „New_Lenovo“, Android 10, 1200 × 1920)
- Alles bauen: `gradlew :desktopApp:build :androidApp:assembleGithubDebug`
- Zwei Android-Varianten ([ADR 0034](docs/adr/0034-verteilung-ueber-app-stores.md)): `github` mit Update über
  GitHub Releases, `store` für Play Store und F-Droid ohne Update-Funktion und ohne Internet
  (`gradlew :androidApp:bundleStoreRelease` baut das AAB für die Play Console)
- Release veröffentlichen: `powershell -ExecutionPolicy Bypass -File tools\release.ps1` (vorher `versionName` und
  `versionCode` in `androidApp/build.gradle.kts` erhöhen; `-DryRun` baut nur, `-NotesFile notes.md` übergibt die
  Beschreibung, `-Yes` veröffentlicht ohne Rückfrage, etwa wenn Claude das Skript ausführt)

## Nächste Schritte

Kern, Standardinhalt, Oberfläche, Optionen und Android-Anbindung sind gebaut, der Stand steht in
[`docs/umsetzung.md`](docs/umsetzung.md) samt den getroffenen Entscheidungen.

1. Erstes Release `v0.1.0` bauen, signieren und veröffentlichen (Release-Skript), damit das Update getestet werden kann.
2. Auf dem Tablet mit der Person testen (Maße, Auslösung, Farben, Lautstärken).

Die Geräteprüfung ist erledigt: Die deutsche Offline-Stimme ist für den Anfang gut genug, USB-Debugging ist
nicht nötig (Installation per APK genügt), Bedienungshilfen sind vorerst kein Thema.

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
