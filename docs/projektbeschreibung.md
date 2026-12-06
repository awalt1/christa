# Projektbeschreibung (Ursprungsfassung, 2026-12-06)

> Unveränderte Erstfassung der Projektidee als Referenz. Der aktuelle Stand (Entscheidungen, offene Punkte)
> steht in der [`CLAUDE.md`](../CLAUDE.md) und in den [ADRs](adr/README.md).

## 1. Grobe Projektbeschreibung & Zielbild

**Zweck:** Unterstützte Kommunikation (AAC – Augmentative and Alternative Communication) für eine geistig vollständig fitte, ältere Person mit starken motorischen Einschränkungen und eingeschränkter Sprachfähigkeit.

**Zielhardware & Betriebssystem:** Lenovo Yoga Smart Tab (YT-X705F) mit Android 10 (API 29) (10,1"-Display, integrierter Kickstand, Lautsprecher). Das Layout wird grundsätzlich responsive und für Hoch- und Querformat (Kachel-Struktur) ausgelegt.

### Bedienkonzept & UX-Menüführung (Erster Entwurf / Vorschlag – noch zu analysieren, zu überdenken und zu optimieren)

**„Kombiniere & Komplettiere“-Ansatz (flache Hierarchie):** Maximal 2–3 Ebenen mit variablen End-Kacheln, sodass vollständige Aussagen nach spätestens 2–3 Klicks entstehen.

**Beispielhafte Hauptkategorien (Ebene 1):** Körper & Befinden, Essen & Trinken, Fragen & Gespräche, Wünsche & Aktivitäten, Personen, Gefühle & Reaktionen – gefolgt von Aktionen/Themen (Ebene 2) und optionalen Details/Objekten (Ebene 3).

**Bildschirmaufteilung in drei Zonen:**

- **Kopfleiste (fixiert):** Aktueller Satz + „Nochmal sagen“, großer „Zurück“-Button, „Startseite“-Button, Auslöser für „Schnellzugriff“ und „Verlauf“ sowie ein kleines Werkzeugsymbol für den Admin-Modus.
- **Haupt-Kachelfläche:** Kachelraster mit Scrolling und festen „Hoch / Runter“-Blätter-Buttons, sobald mehr Buttons auf eine Ebene passen.
- **Aufklappbares Overlay / Seitenpanel:** Schnellzugriff (Aufmerksamkeitssignal/Klingel, Notfall/Hilfe/Schmerzen, Basis-Reaktionen wie Ja, Nein, Moment bitte) und Verlauf (letzte gesprochene Sätze zum schnellen Wiederholen, optional „Oft genutzt“).

### Motorische Ergonomie & Touch-Verhalten

- **Konfigurierbare Button-Größe:** Anpassbare Kachelgröße über Konfiguration/Einstellungen für optimale Treffsicherheit.
- **Touch-Down + Sperrzeit (Debouncing):** Auslösung beim Touch-Down (statt erst beim Loslassen) plus kurze Sperrzeit nach einem Klick gegen ungewollte Doppelklicks/Zittern.
- **Blätter-Buttons:** Explizite, große „Hoch / Runter“-Buttons als verlässliche Alternative/Ergänzung zum Wisch-Scrolling.

### Visuelles, Personalisierung & Offline-Betrieb

- **Button-Darstellung:** Kombination aus Icon/Bild und Text (Bilder für flüssige Performance auf der Hardware lokal herunterskaliert), hohe Kontraste und geringe Blendwirkung.
- **100 % offline nutzbar:** Alle Inhalte, Bilder, Konfigurationen und die Sprachausgabe liegen lokal auf dem Tablet.

### Distribution & Remote-Updates

- **Primär direktes APK-Deployment** (USB/ADB oder lokale Datei) ohne Store-Pflicht und ohne Developer Account.
- **Remote-Update über GitHub + Update-Popup:** Bei vorhandener Internetverbindung kann die App auf neuere Releases/Versionsinfos auf GitHub prüfen und ein Update-Popup zum Herunterladen und Installieren der APK anzeigen (auf Android 10 ohne Root/MDM bleibt eine Bestätigung im Installer erforderlich).

## 2. Technische Entscheidungen & Architektur-Ziele

### Tech-Stack – Kotlin Multiplatform (KMP) + Compose Multiplatform (minSdk = 29)

- Entwicklung direkt auf dem Windows-PC ohne macOS- oder Xcode-Abhängigkeit.
- Gemeinsame Codebasis und Benutzeroberfläche in Kotlin (keine WebView-App, keine getrennten UI-Frameworks nötig); bleibt zukunftsoffen für weitere Android- oder iOS-Ziele.
- Nutzung vorhandener Kotlin-/Java-Kenntnisse sowie KI-gestützter Entwicklung mit Fokus auf Architektur, Codequalität und Reviews.
- **Kein Backend & keine Datenbank erforderlich:** Eigenständige Offline-Anwendung ohne Server oder Datenbank.

### Sprachausgabe & Audio

Nutzung der nativen Android-Sprachausgabe (TextToSpeech mit lokalem deutschem Sprachpaket) sowie eines lokalen Aufmerksamkeitssignals (Klingel/Gong).

### Admin-Modus & YAML-Export/Import

- **Admin-Modus:** Umschaltbar über ein kleines Werkzeugsymbol in der oberen Leiste (geschützt gegen versehentliches Auslösen), um direkt in der jeweiligen Ebene Buttons hinzuzufügen (Text, Farbe, optional Bild), zu bearbeiten oder zu verwalten.
- **YAML-Export & -Import:** Lokale Speicherung im App-Zustand ohne Datenbank; manueller Abgleich mit eigenen Änderungen über YAML-Export und -Import aus dem Admin-Modus heraus (inkl. Validierung beim Import und Sicherheits-Backup vor dem Überschreiben). Bilder werden separat lokal abgelegt und über Dateinamen referenziert.

## 3. Offene Punkte & Entscheidungsfelder

### A. UX-Menüführung (Analyse & Überarbeitung des Erstentwurfs)

- **Kritische Prüfung des ersten Vorschlags:** Taugen die vorgeschlagenen Hauptkategorien, die 2–3 Ebenen und die Aufteilung in Kopfleiste, Kachelfläche und aufklappbarem Overlay für die konkrete Person und Situation?
- **Details zu Schnellzugriff & Verlauf:** Welche Sofort-Buttons (inkl. Aufmerksamkeitssignal) müssen sofort erreichbar sein vs. aufklappbar, und wie soll der Verlauf/„Nochmal sagen“ im Alltag genau greifen?
- **Android-10-Systemfunktionen & Kontraste:** Abstimmung zwischen App-eigenem Touch-Down + Sperrzeit und Android-10-Funktionen (z. B. Bildschirm fixieren, Bedienungshilfen für Touch-Verzögerung/Wiederholungen) sowie konkrete Farb-/Kontrastregeln für gute Lesbarkeit und geringe Blendwirkung.

### B. Technische Details (TTS, Performance, GitHub-Update & YAML-Schema)

- **Offline-TTS auf dem Lenovo YT-X705F:** Prüfen, ob ein gutes deutsches Offline-Sprachpaket installiert ist, und festlegen, ob nur Endergebnisse oder auch Zwischenschritte vorgelesen werden.
- **Bild-Handling & Performance:** Festlegen, wie Bilder im Admin-Modus beim Hinzufügen herunterskaliert werden und wie sie beim YAML-Export/Import referenziert bleiben.
- **GitHub-Update-Mechanismus:** Festlegen, wie die Versionsprüfung auf GitHub aufgebaut ist (z. B. Release-Asset + latest.json) und ob sie automatisch beim Start (bei Netz) oder manuell im Admin-Bereich läuft.
- **YAML-Schema:** Definieren der genauen YAML-Struktur für Ebenen, Kacheln, Farben, Bildreferenzen und Einstellungen (wie Button-Größe und Sperrzeit).

## 4. Nächste Schritte (To-Do-Liste)

1. **Gerät vorbereiten & TTS prüfen:** Auf dem Lenovo YT-X705F USB-Debugging aktivieren, deutsche Offline-Sprachausgabe testen und Bildschirm fixieren sowie Bedienungshilfen prüfen.
2. **KMP + Compose Multiplatform Projekt unter Windows aufsetzen:** Basisprojekt mit minSdk = 29 anlegen und einen ersten Test-Build per USB aufs Tablet installieren.
3. **UX-Menüführung (Erstentwurf) analysieren & optimieren:** Den vorgeschlagenen Menü- und Zonen-Entwurf gegenprüfen, verfeinern und Touch-Down + Sperrzeit, konfigurierbare Button-Größe, Hoch-/Runter-Blätter-Buttons, aufklappbare Schnellzugriffsleiste (mit Aufmerksamkeitssignal), Verlauf, Kontraste und Icon+Text im Hoch-/Querformat festlegen.
4. **Admin-Modus, YAML-Schema & GitHub-Update-Flow entwerfen:** Werkzeug-Toggle, Felder für neue/bearbeitete Buttons, YAML-Format für Export/Import sowie den Ablauf für GitHub-Check und Update-Popup skizzieren.
5. **Minimalen Durchstich (Proof of Concept) bauen:** Kleinen Prototyp mit konfigurierbar großen Kacheln, Touch-Down + Sperrzeit, Blätter-Buttons, Offline-Speicherung und Android-TTS aufsetzen und direkt auf dem Lenovo-Tablet testen.
