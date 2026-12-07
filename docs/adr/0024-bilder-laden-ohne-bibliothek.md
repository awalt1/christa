# 0024: Bilder laden ohne Bibliothek

- **Status:** Vorgeschlagen
- **Datum:** 2026-12-07
- **Beteiligte:** AW, Claude

## Kontext

[ADR 0023](0023-bibliotheken.md) hat das Laden der Bilder offengelassen: Coil oder eigener Code. Die Bilder kommen
aus dem Inhalt (Fotos von Personen, eigene Kachelbilder) und liegen im privaten App-Speicher. Beim Import und im
Editor werden sie auf höchstens 800 px verkleinert ([ADR 0006](0006-export-import-paket-zip.md)). Handyfotos tragen
ihre Drehung oft nur als EXIF-Angabe. Fehlende oder kaputte Bilder dürfen die App nie stören
([ADR 0014](0014-robustheit.md)).

## Betrachtete Optionen

1. **Coil 3 (Multiplatform):** Zwischenspeicher, Laden im Hintergrund, Compose-Anbindung.
   - Vorteile: wenig eigener Code, verbreitet.
   - Nachteile: weitere Abhängigkeit mit eigener Netzwerk- und Speicherlogik, die wir nicht brauchen. Das Verkleinern
     beim Import bräuchte trotzdem eigenen Code.
2. **Eigener Code mit den Mitteln der Plattform:** Android `BitmapFactory` (mit `inSampleSize`) und
   `android.media.ExifInterface`, am Desktop `ImageIO` und Skia, dazu ein kleiner Zwischenspeicher in der App.
   - Vorteile: keine neue Abhängigkeit, wenige Zeilen, volle Kontrolle über Fehler und Speicher. Derselbe Code dient
     dem Verkleinern beim Import und der Anzeige.
   - Nachteile: eigener Code je Plattform (`expect`/`actual`), am Desktop wird die EXIF-Drehung nicht ausgewertet.

## Entscheidung

Wir nutzen **Option 2**. Dekodiert wird in Zielgröße, jeder Fehler (auch Speichermangel) führt zum Platzhalter.
Gespeicherte Bilder sind PNG, wenn sie transparent sind, sonst JPEG.

## Konsequenzen

- Positiv: keine zusätzliche Abhängigkeit, gleiche Verkleinerung beim Import und im Editor.
- Negativ / in Kauf genommen: Am Desktop erscheinen Handyfotos mit EXIF-Drehung eventuell gedreht. Auf dem Tablet,
  wo Fotos meist aufgenommen und eingefügt werden, wird die Drehung beachtet.
- Folgearbeiten: Ladezeiten bei vielen Fotos auf dem Tablet prüfen.
