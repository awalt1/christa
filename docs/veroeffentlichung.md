# Veröffentlichung im Play Store

Schritte für den Play Store nach [ADR 0034](adr/0034-verteilung-ueber-app-stores.md). Hochgeladen wird die Variante
`store` (ohne Update-Funktion, ohne Internet). Die GitHub-Releases laufen unverändert weiter.

## Was im Repository liegt

| Was | Wo |
|---|---|
| Store-Texte Deutsch (Standardsprache) | `fastlane/metadata/android/de-DE/` |
| Store-Texte Englisch | `fastlane/metadata/android/en-US/` |
| Screenshots 10" Englisch | `fastlane/metadata/android/en-US/images/tenInchScreenshots/` |
| Datenschutzerklärung (zweisprachig) | [`PRIVACY.md`](../PRIVACY.md), URL: `https://github.com/awalt1/christa/blob/main/PRIVACY.md` |
| App Bundle | `dist/christa-X.Y.Z-store.aab`, entsteht mit `tools\release.ps1` (oder `gradlew :androidApp:bundleStoreRelease`) |

Grenzen von Google: Titel höchstens 30 Zeichen, Kurzbeschreibung 80, Beschreibung 4000. Die Texte halten sie ein.

## Noch zu erstellen

- [ ] Deutsche Screenshots (mindestens 2, im Querformat, gleiche Motive wie die englischen) nach
      `fastlane/metadata/android/de-DE/images/tenInchScreenshots/`. Nur generische Inhalte, keine echten Namen.
- [ ] Optional Screenshots für 7"-Tablets (`sevenInchScreenshots/`) und Smartphones (`phoneScreenshots/`).
      Ohne Smartphone-Screenshots verlangt die Console mindestens zwei, notfalls dieselben Bilder.
- [ ] App-Icon 512 × 512 PNG (`images/icon.png`) aus dem Vektor-Icon der App.
- [ ] Feature-Grafik 1024 × 500 PNG (`images/featureGraphic.png`), je Sprache.

## Einmalig in der Play Console

1. **Entwicklerkonto** anlegen (einmalige Gebühr, Identitätsprüfung). Der Entwicklername und eine Kontakt-E-Mail
   sind öffentlich sichtbar.
2. **App erstellen:** Name „Christa - Kommunikationshilfe“, Standardsprache Deutsch, App (nicht Spiel), kostenlos.
3. **Play App Signing mit dem vorhandenen Schlüssel** einrichten: „Use existing app signing key“ wählen, den
   Schlüssel mit dem PEPK-Tool von Google verschlüsselt exportieren und hochladen. Dann sind GitHub-APK und
   Play-Version gleich signiert (ADR 0010). Diese Wahl ist **nur beim ersten Upload** möglich, also vor dem ersten AAB.
   Als Upload-Schlüssel kann derselbe Schlüssel dienen.
4. **App-Inhalte** ausfüllen:
   - Datenschutzerklärung: URL oben.
   - Datensicherheit: keine Daten erhoben, keine Daten geteilt.
   - Werbung: keine.
   - App-Zugriff: alle Funktionen ohne Anmeldung zugänglich. Hinweis für die Prüfer: Der Admin-Bereich öffnet sich
     durch langes Drücken (etwa 3 Sekunden) auf das Zahnrad.
   - Altersfreigabe: Fragebogen, Kategorie „Referenz, Nachrichten oder Bildung“ bzw. „Sonstiges“, keine
     problematischen Inhalte. Der Wortschatz enthält ernste Aussagen zu Gesundheit und schweren Gedanken, aber
     keine Gewalt- oder Sexualdarstellungen.
   - Zielgruppe: ab 18 (Erwachsene). Das vermeidet die Auflagen für Kinder-Apps.
   - Gesundheits-Apps: Falls abgefragt, angeben, dass die App kein Medizinprodukt ist und keine Gesundheitsdaten
     erhebt.
   - Kategorie: Medizin oder Lifestyle. Tags z. B. Barrierefreiheit, Kommunikation.
5. **Store-Eintrag** für Deutsch und Englisch: Texte aus `fastlane/metadata/android/` kopieren, Grafiken hochladen.
6. **Länder:** z. B. alle oder zunächst Deutschland, Österreich, Schweiz und englischsprachige Länder.

## Geschlossener Test (Pflicht bei neuen privaten Konten)

1. Track „Geschlossener Test“ anlegen, AAB hochladen, Testerliste (E-Mail-Adressen von Google-Konten) eintragen.
2. Mindestens **12 Tester** müssen den Test annehmen, die App installieren und **14 Tage am Stück** dabeibleiben.
3. Danach in der Console den Zugang zur Produktion beantragen (Fragen zum Test beantworten).
4. Produktions-Release mit demselben oder einem neueren AAB anlegen und zur Prüfung senden.

## Bei jedem weiteren Release

1. `versionName` und `versionCode` in `androidApp/build.gradle.kts` erhöhen und committen.
2. `tools\release.ps1` ausführen: Es veröffentlicht das GitHub-Release und legt `dist/christa-X.Y.Z-store.aab` ab.
3. Das AAB in der Play Console hochladen, Versionshinweise in Deutsch und Englisch eintragen, zur Prüfung senden.
4. Einmal im Jahr verlangt Google ein höheres `targetSdk` (`gradle/libs.versions.toml`).

## Nach der ersten Veröffentlichung

- README ergänzen: Link zum Play Store neben der APK-Installation.
- Status von ADR 0034 auf `Akzeptiert` setzen und die Rahmenbedingung „kein Play Store“ in `CLAUDE.md` streichen.
