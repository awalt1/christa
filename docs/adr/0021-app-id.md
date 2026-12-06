# 0021: App-ID `io.github.awalt1.christa`

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW

## Kontext

Android erkennt eine App an ihrer App-ID (`applicationId`) zusammen mit dem Signaturschlüssel
([ADR 0010](0010-update-ueber-github-releases.md)). Eine APK mit anderer App-ID ist für Android eine andere App:
Sie wird daneben installiert und sieht die Daten der bisherigen nicht. Wer die App-ID nach der ersten Installation
auf dem Tablet ändert, muss die alte App deinstallieren und verliert damit Inhalte, Personen, Einstellungen und
Verlauf (außer über Export und Import). Die App-ID muss deshalb vor dem ersten Build feststehen.

Konvention ist ein umgekehrter Domainname, den man selbst kontrolliert. Eine eigene Domain gibt es nicht,
das Projekt liegt auf GitHub unter dem Account `awalt1` (ADR 0002).

## Betrachtete Optionen

1. **`io.github.awalt1.christa`:** abgeleitet von `awalt1.github.io`, das zum GitHub-Account gehört.
   - Vorteile: kostenlos, eindeutig, übliche Konvention für Projekte auf GitHub, passt zu Repository und Releases.
   - Nachteile: hängt namentlich an GitHub. Ein Umzug des Repositorys ändert die App-ID nicht und muss es auch nicht.
2. **Eigene Domain (z. B. `de.<domain>.christa`):**
   - Vorteile: unabhängig von GitHub.
   - Nachteile: Domain müsste gekauft und dauerhaft gehalten werden. Kein Mehrwert ohne Play Store.
3. **Platzhalter wie `com.example.christa`:**
   - Nachteile: nicht eindeutig, Kollisionsgefahr, nur für Beispiele gedacht.

## Entscheidung

Wir nutzen **Option 1**. App-ID (`applicationId`) und Wurzelpaket des Kotlin-Codes (`namespace`, Paketnamen) sind
**`io.github.awalt1.christa`**, auf Android und am Desktop.

Die App-ID gilt für die gesamte Lebensdauer der App und wird nie geändert. Der angezeigte App-Name auf dem Gerät
ist davon unabhängig und lässt sich jederzeit ändern.

## Konsequenzen

- Positiv: Eindeutige, dauerhafte Identität ohne Kosten. Jede spätere Version ersetzt die installierte App,
  zusammen mit dem einen Schlüssel aus ADR 0010.
- Negativ / in Kauf genommen: Die App-ID ist öffentlich (APK, Repository) und lässt sich nicht nachträglich anpassen.
- Folgearbeiten: App-ID und Paketnamen beim Anlegen des Projektgerüsts setzen.
