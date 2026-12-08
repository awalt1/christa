# 0034: Verteilung über Play Store und F-Droid mit eigener Store-Variante

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-08
- **Beteiligte:** AW

## Kontext

Bisher wird die App nur als APK über GitHub Releases verteilt. Sie aktualisiert sich auf Wunsch selbst
([ADR 0010](0010-update-ueber-github-releases.md)). Gesetzt war: kein Play Store, kein Developer Account.

Die App soll nun auch anderen Menschen leicht zugänglich werden, in Deutsch und Englisch. Ein Eintrag im Play Store
ist dafür der übliche Weg, F-Droid der übliche Weg für freie Software.

Dabei gelten Regeln der Stores:

- **Play Store:** Apps aus dem Store dürfen sich nicht an Play vorbei aktualisieren oder fremden Code nachladen
  (Richtlinie zum Missbrauch von Geräten und Netzwerken). Die Berechtigung `REQUEST_INSTALL_PACKAGES` ist
  eingeschränkt, eine Selbstaktualisierung ist dafür kein zulässiger Grund. Hochgeladen wird ein App Bundle (AAB).
  Google signiert die ausgelieferten APKs mit dem App-Signaturschlüssel (Play App Signing). Dafür lässt sich ein
  vorhandener Schlüssel hinterlegen. Neue private Entwicklerkonten brauchen vor der ersten Veröffentlichung einen
  geschlossenen Test mit mindestens 12 Testern über 14 Tage.
- **F-Droid:** baut die App selbst aus dem Quellcode und aktualisiert sie über den eigenen Client. Eine eingebaute
  Selbstaktualisierung ist dort ebenfalls unerwünscht. Store-Texte und Bilder liest F-Droid aus
  `fastlane/metadata/android/<Sprache>/`.

## Betrachtete Optionen

1. **Nur GitHub wie bisher.**
   - Vorteile: kein Konto, keine Store-Regeln.
   - Nachteile: schwer zu finden, die Installation „aus unbekannten Quellen“ schreckt ab.
2. **Ein Build für alle Wege, Update-Funktion ganz entfernen.**
   - Vorteile: nur eine Variante.
   - Nachteile: Wer über GitHub installiert, verliert das bequeme Update aus ADR 0010.
3. **Zwei Varianten (Product Flavors) mit gleicher App-ID und gleichem Schlüssel.**
   - `github`: wie bisher, mit Update über GitHub Releases, `INTERNET` und `REQUEST_INSTALL_PACKAGES`.
   - `store`: ohne Update-Funktion und ohne diese Berechtigungen, für Play Store und F-Droid.
   - Vorteile: Jeder Weg bekommt, was er braucht. Die Store-Variante arbeitet nachweisbar vollständig offline.
     Das macht die Datenschutzangaben im Store einfach: keine Daten erhoben, keine geteilt.
   - Nachteile: zwei Varianten bauen und testen.

## Entscheidung

Wir entscheiden uns für **Option 3**.

- Die Variante `github` ist der Standard (`installGithubDebug`, `assembleGithubRelease`). Die Variante `store`
  entsteht mit `bundleStoreRelease` als AAB für die Play Console. Das Release-Skript baut beide.
  Das AAB kommt nicht ins GitHub-Release.
- Gesteuert wird nur über `BuildConfig.SELF_UPDATE` und ein Manifest je Variante (`androidApp/src/github/`).
  Ohne Updater blendet die Oberfläche den Update-Bereich ohnehin aus. Der gemeinsame Code bleibt unverändert.
- **Ein Schlüssel bleibt** (ADR 0010): In der Play Console wird beim Einrichten von Play App Signing der vorhandene
  Schlüssel hinterlegt („Use existing key“, Export mit dem PEPK-Tool von Google). Dann haben GitHub-APK und
  Play-Version dieselbe Signatur. Ein Wechsel zwischen den Wegen geht ohne Deinstallation, die Daten bleiben erhalten.
  Achtung: Eine Version aus dem Play Store kann sich danach über GitHub weiter aktualisieren und umgekehrt.
  Das ist gewollt, Play wird dann aber immer die Version aus dem Store anbieten.
- Store-Texte und Bilder liegen in Deutsch (`de-DE`, Standardsprache) und Englisch (`en-US`) versioniert unter
  `fastlane/metadata/android/`. Hochgeladen werden sie vorerst von Hand. Ein Upload-Werkzeug (z. B. Gradle Play
  Publisher) wäre eine neue Abhängigkeit und braucht nach [ADR 0023](0023-bibliotheken.md) einen eigenen Grund.
- Die Datenschutzerklärung steht zweisprachig in [`PRIVACY.md`](../../PRIVACY.md). Die Play Console verlangt sie als
  öffentliche URL.
- F-Droid ist eine Option für später. Es nutzt die Variante `store` und dieselben Metadaten.

## Konsequenzen

- Positiv: Die App ist im Store auffindbar, die Installation ist für Laien einfach. Die Store-Variante braucht keine
  Netzberechtigung.
- Negativ / in Kauf genommen: ein Google-Entwicklerkonto (Gebühr, Identitätsprüfung, öffentlicher Entwicklername),
  die Testphase vor der ersten Veröffentlichung, jährliche Anhebung des `targetSdk` nach den Vorgaben von Google.
  Updates aus dem Store kommen automatisch. Der Grundsatz „nie automatisch“ aus ADR 0010 gilt damit nur für die
  GitHub-Variante. Wer im Store das Kontrollieren behalten will, schaltet automatische Updates für die App aus.
- Ersetzt die Rahmenbedingung „kein Play Store, kein Developer Account“ in `CLAUDE.md` und ergänzt ADR 0010.
- Folgearbeiten: Konto anlegen, Play App Signing mit dem vorhandenen Schlüssel einrichten, Screenshots und
  Feature-Grafik für beide Sprachen, geschlossener Test, Datensicherheitsformular und Altersfreigabe ausfüllen
  (Schritte in [`docs/veroeffentlichung.md`](../veroeffentlichung.md)).
