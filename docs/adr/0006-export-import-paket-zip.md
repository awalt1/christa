# 0006: Export/Import als ZIP-Paket aus YAML und Bildern

- **Status:** Akzeptiert
- **Datum:** 2026-12-06
- **Beteiligte:** AW
- **Hinweis:** Die Datei- und Ordnernamen sind englisch ([ADR 0022](0022-englische-datei-und-ordnernamen.md)),
  z. B. `content.yaml` statt `inhalt.yaml` und `images/` statt `bilder/`.

## Kontext

Die Inhalte (Kacheln, ohne App-Einstellungen, siehe ADR 0009) sollen sich zwischen Tablet und PC austauschen lassen: auf dem PC bearbeiten,
auf dem Tablet übernehmen und umgekehrt. Jede Kachel hat ein Bild, die YAML allein reicht also nicht.
Auf Android liefert das Storage Access Framework keine echten Ordnerpfade, einzelne Dateien lassen sich dagegen
einfach per Datei-Dialog, USB oder Cloud übertragen. Die App darf die Person nie blockieren und keine Daten verlieren.

## Betrachtete Optionen

1. **Ordner mit YAML und Bildern:** einfach zu bearbeiten, auf Android aber umständlich zu transportieren.
2. **ZIP-Paket mit derselben Struktur:** eine einzelne Datei, am PC entpack- und bearbeitbar.
3. **Eigenes Binärformat oder Datenbank-Export:** nicht von Hand bearbeitbar, abgelehnt.

## Entscheidung

Wir nutzen **ein ZIP-Paket (Option 2)** als einziges Austauschformat, auf Android und am Desktop.

**Struktur**

```
paket.zip
  inhalt.yaml          # Schema-Version, Kacheln (keine App-Einstellungen, siehe ADR 0009)
  bilder/
    <beliebige Unterordner>/
      <name>.jpg|.png
```

- Die YAML verweist mit **relativen Pfaden** (relativ zur YAML, Schrägstriche `/`) auf die Bilder,
  z. B. `bild: bilder/gruppe/beispiel.png`. Unterordner sind frei wählbar.
- Mehrere Kacheln dürfen dasselbe Bild referenzieren, es wird einmal gespeichert.
- Der Export vergibt stabile, neutrale Dateinamen (aus der Kachel-ID). Beim Import sind beliebige Namen erlaubt.

**Bilder**

- Unterstützt werden **JPEG und PNG**; weitere Formate (z. B. WebP) können später folgen.
- Beim Import werden Bilder auf eine Maximalkantenlänge verkleinert (Richtwert 512–800 px). Der Export liefert die gespeicherte Fassung.
- Jede Kachel hat ein Motiv: ein Bild oder ein Emoji (siehe [ADR 0007](0007-kachelmotiv-bild-oder-emoji.md)).
  Im Admin-Editor ist es Pflicht, beim Import ist ein fehlendes Motiv nur eine Warnung.
  Ein Paket ohne Bilder (nur Emojis) enthält keinen Ordner `bilder/`.

**Import: Ersetzen**

- Ein Import **ersetzt** den kompletten Inhalt. Zusammenführen ist nicht vorgesehen.
- Ablauf: Entpacken und Prüfen in einem temporären Ordner, Zusammenfassung anzeigen (z. B. „48 Kacheln, 2 Warnungen“),
  nach Bestätigung den neuen Stand **atomar** übernehmen (vollständig schreiben, dann umbenennen).
  Bei Abbruch oder Absturz bleibt der bisherige Stand unverändert.
- **Fehler (Import abgelehnt):** YAML nicht lesbar, unbekannte Schema-Version, Pfade mit `..` oder absolute Pfade
  (Zip-Slip-Schutz), unzumutbare Größe (Schutz vor Dekompressionsbomben).
- **Warnung (Import läuft weiter):** Bild fehlt oder ist nicht lesbar (neutrales Platzhalterbild),
  nicht referenzierte Bilder (ignoriert), Pfade, die sich nur in der Groß-/Kleinschreibung unterscheiden.

**Kein automatisches Backup.** Die ausgetauschten ZIP-Dateien dienen als Sicherung: Jeder Stand liegt ohnehin als
Paket vor. Voraussetzung ist, dass vor einem Import ein Export des aktuellen Stands vorhanden ist, wenn Änderungen
am Tablet nicht verloren gehen sollen.

## Konsequenzen

- Positiv: ein einziges, leicht transportierbares Format; identische Logik auf Android und Desktop;
  einfaches, vorhersehbares Ersetzen ohne Konfliktbehandlung.
- Negativ / in Kauf genommen: Änderungen, die nur auf dem Tablet gemacht und nicht exportiert wurden,
  gehen beim Import eines älteren Pakets verloren. Der Import-Dialog sollte darauf hinweisen.
- Folgearbeiten: YAML-Schema im Detail (stabile IDs, Farben, Einstellungen) festlegen, ZIP-Bibliothek für
  Kotlin Multiplatform auswählen, Zip-Slip- und Größenprüfung testen.
- Zusammenführen über stabile IDs bleibt als spätere Erweiterung möglich (neues ADR).
