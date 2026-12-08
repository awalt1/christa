package io.github.awalt1.christa.i18n

import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.Person
import io.github.awalt1.christa.content.SentencePath

/** Deutsche Texte (ADR 0025). */
object StringsDe : Strings {
    override val spokenYes = "Ja."
    override val spokenNo = "Nein."
    override val defaultEmergencySentence = "Hilfe! Bitte komm sofort zu mir!"
    override val speechTestSentence = "Das ist ein Test der Sprachausgabe."

    override val repeat = "Nochmal sagen"
    override val back = "Zurück"
    override val home = "Startseite"
    override val history = "Verlauf"
    override val bell = "Klingel"
    override val emergency = "Notfall"
    override val emergencyStop = "Stopp"
    override val yes = "Ja"
    override val no = "Nein"
    override val pageUp = "Seite zurück"
    override val pageDown = "Seite weiter"
    override val noTiles = "Keine Kacheln vorhanden."
    override val otherTile = "anderes"
    override val keyboardLayout = io.github.awalt1.christa.keyboard.KeyboardLayout.QWERTZ
    override val keyboardPlaceholder = "Schreiben …"
    override val keySpace = "Leertaste"
    override val keyDelete = "Löschen"
    override val keyDeleteWord = "Wort"
    override val keySpeak = "Sprechen"
    override val keyUmlaut = "Umlaute"
    override val historyEmpty = "Noch keine Sätze gesprochen."

    override fun formatTime(iso: String): String {
        val m = ISO_TIME.find(iso) ?: return ""
        val (_, mo, d, h, mi) = m.destructured
        return "$d.$mo. $h:$mi"
    }

    override val optionsTitle = "Optionen"
    override val done = "Fertig"
    override val sectionSettings = "Einstellungen"
    override val sectionPeople = "Personen"
    override val sectionTiles = "Kacheln"
    override val sectionContent = "Import & Export"
    override val sectionHistory = "Verlauf"
    override val sectionInfo = "Info"

    override val cancel = "Abbrechen"
    override val close = "Schließen"
    override val save = "Speichern"
    override val delete = "Löschen"
    override val edit = "Bearbeiten"
    override val replace = "Ersetzen"
    override val apply = "Übernehmen"
    override val preview = "Vorschau"
    override fun saveFailed(message: String?) = "Speichern fehlgeschlagen: $message"
    override fun error(message: String) = "Fehler: $message"
    override val pleaseWait = "Bitte warten …"

    override val chooseLanguage = "Sprache wählen"
    override val languageLaterHint = "Die Sprache lässt sich später in den Optionen ändern."

    override val language = "Sprache"
    override val languageHint =
        "Sprache der Bedienung und der Sprachausgabe. Jede Sprache hat ihren eigenen Inhalt mit eigenen Änderungen, " +
            "beim Wechsel wird der jeweilige Stand geladen. „Standardinhalt neu laden“ betrifft nur die aktuelle Sprache."
    override val partialStepsTitle = "Teilschritte sprechen"
    override val partialStepsHint =
        "Beim Antippen einer weiterführenden Kachel ihren Baustein sprechen. Am Ende wird immer der ganze Satz gesprochen."
    override val clickSoundTitle = "Klick-Ton"
    override val clickSoundHint = "Kurzer, leiser Ton beim Antippen."
    override val vibrationTitle = "Vibration"
    override val vibrationHint = "Kurze Vibration beim Antippen, falls das Gerät sie bietet."
    override val lockTitle = "Sperrzeit nach dem Antippen"
    override fun lockValue(ms: Int) = "$ms ms – so lange werden weitere Berührungen ignoriert (gegen Doppelauslösung)."
    override val otherTileTitle = "Kachel „anderes …“ mit Tastatur"
    override val otherTileHint = "Am Ende jeder Ebene. Öffnet eine Tastatur mit Wortvorschlägen, der bisherige Satz steht schon darin."
    override val keyLockTitle = "Sperrzeit der Tastatur"
    override fun keyLockValue(ms: Int) = "$ms ms – kürzer als bei Kacheln, damit doppelte Buchstaben gehen."
    override val tileSizeTitle = "Kachelgröße"
    override fun tileSizeValue(columns: Int) = "$columns Kacheln nebeneinander (weniger = größere Kacheln)."
    override val speechRateTitle = "Sprechgeschwindigkeit"
    override val gearHoldTitle = "Zahnrad halten"
    override fun gearHoldValue(seconds: Double) = "${seconds.toString().replace('.', ',')} s, bis die Optionen öffnen."
    override val emergencyHeading = "Notfall"
    override val emergencyInfo =
        "Der Notfall-Knopf spielt ein lautes Signal und spricht den folgenden Satz. Er alarmiert niemanden: " +
            "Es wird kein Anruf, keine Nachricht und kein Notruf ausgelöst."
    override val emergencySentenceLabel = "Notfall-Satz"
    override val applySentence = "Satz übernehmen"
    override val testSpeech = "Sprachausgabe testen"
    override val voiceTitle = "Stimme"
    override val voiceHint = "Antippen wählt die Stimme und spricht einen Probesatz."
    override val voiceDefault = "Standard"
    override fun voiceNumber(n: Int) = "Stimme $n"
    override val voicesSearching = "Stimmen werden gesucht …"
    override val voicesNone = "Keine weiteren Stimmen für diese Sprache gefunden."
    override val moreSpeechSettings = "Weitere Einstellungen …"
    override val betterVoiceInfo =
        "Natürlichere Offline-Stimmen bietet zum Beispiel die kostenlose Open-Source-App SherpaTTS. " +
            "Nach der Installation dort eine Stimme laden, danach erscheint sie hier in der Auswahl. " +
            "SherpaTTS ist ein Angebot Dritter und gehört nicht zu dieser App. Installation und Nutzung erfolgen " +
            "auf eigene Verantwortung, für fremde Apps und Inhalte übernehmen wir keine Haftung."
    override val betterVoiceLink = "SherpaTTS bei F-Droid öffnen (Internet nötig)"
    override val testBell = "Klingel testen"

    override val contentIntro =
        "Ein Paket ist eine ZIP-Datei mit content.yaml und dem Ordner images/. Es enthält die Kacheln, die Personen und " +
            "die Bilder, aber keine Einstellungen und keinen Verlauf."
    override fun contentCurrent(tiles: Int, people: Int) = "Aktuell: $tiles Kacheln, $people Personen."
    override fun exported(name: String) = "Exportiert: $name"
    override val exportButton = "Exportieren …"
    override val importButton = "Importieren …"
    override val importWarning =
        "Ein Import ersetzt den kompletten Inhalt. Änderungen, die nur auf diesem Gerät gemacht und nicht exportiert " +
            "wurden, gehen dabei verloren. Vorher exportieren!"
    override val restoreButton = "Standardinhalt neu laden …"
    override val restoreTitle = "Standardinhalt neu laden?"
    override fun restoreText(language: Language, hasBase: Boolean, applied: Int, parked: Int) =
        "Die Kacheln in der Sprache „${language.nativeName}“ werden auf den mitgelieferten Standardinhalt gebracht. " +
            (
                if (hasBase) {
                    "Eigene Änderungen werden danach wieder angewendet: $applied werden übernommen" +
                        (if (parked > 0) ", $parked lassen sich nicht zuordnen und werden zum Einsortieren aufgehoben." else ".")
                } else {
                    "Für diesen Stand sind keine eigenen Änderungen bekannt, die Kacheln werden deshalb vollständig " +
                        "ersetzt. Ab dann werden eigene Änderungen gemerkt und beim nächsten Neuladen übernommen."
                }
                ) +
            " Die Personen bleiben mit Namen und Fotos erhalten, die andere Sprache bleibt unverändert. Der bisherige " +
            "Stand wird gesichert und lässt sich zurückholen."
    override val restoreKeepEdits = "Neu laden"
    override val restoreDiscardEdits = "Alles zurücksetzen"
    override fun restored(applied: Int, parked: Int) =
        "Standardinhalt neu geladen. $applied eigene Änderungen übernommen" +
            if (parked > 0) ", $parked zum Einsortieren aufgehoben (unter „Kacheln“)." else "."
    override val restoreCheckFailed =
        "Die eigenen Änderungen ließen sich nicht sicher übertragen. Es wurde nichts geändert."
    override fun backupButton(time: String) = "Stand vor dem letzten Neuladen zurückholen ($time) …"
    override val backupTitle = "Stand vor dem letzten Neuladen zurückholen?"
    override val backupText =
        "Kacheln, Personen und Bilder dieser Sprache werden durch die Sicherung ersetzt. Der jetzige Stand wird " +
            "dafür zur Sicherung, der Schritt lässt sich also wieder rückgängig machen."
    override val backupRestored = "Der Stand vor dem letzten Neuladen ist wieder da."
    override val backupMissing = "Es gibt keine lesbare Sicherung."
    override fun imported(tiles: Int, people: Int) = "Importiert: $tiles Kacheln, $people Personen."
    override val importConfirmTitle = "Paket importieren?"
    override val importImpossible = "Import nicht möglich"
    override fun importSummary(tiles: Int, people: Int, images: Int, warnings: Int) =
        "$tiles Kacheln, $people Personen, $images Bilder" + if (warnings == 0) ", keine Warnungen." else ", $warnings Warnungen."
    override val importReplaces = "Der bisherige Inhalt wird vollständig ersetzt."
    override fun moreWarnings(n: Int) = "… und $n weitere."

    override val historyInfo =
        "Der Verlauf enthält die zuletzt gesprochenen Sätze (höchstens 50). Er bleibt auf diesem Gerät und wird nie exportiert."
    override fun historyCount(n: Int) = "Einträge: $n"
    override val historyClearButton = "Verlauf löschen …"
    override val historyClearTitle = "Verlauf löschen?"
    override val historyClearText = "Alle gespeicherten Sätze werden gelöscht."
    override val learnedHeading = "Gelerntes der Tastatur"
    override val learnedInfo =
        "Die Tastatur merkt sich gesprochene Freitexte, Wörter und Wortpaare für bessere Vorschläge, dazu die Ebene, " +
            "von der aus „anderes …“ geöffnet wurde. Das zeigt, wo Kacheln fehlen. Es bleibt auf dem Gerät, der Export " +
            "dient der Auswertung und enthält persönliche Sätze: nur privat aufbewahren. Er ist nicht Teil des Inhaltspakets."
    override fun learnedCount(texts: Int, words: Int) = "Freitexte: $texts, Wörter: $words"
    override val learnedExportButton = "Gelerntes exportieren …"
    override val learnedResetButton = "Gelerntes zurücksetzen …"
    override val learnedResetTitle = "Gelerntes zurücksetzen?"
    override val learnedResetText = "Alle gelernten Freitexte, Wörter und Wortpaare werden gelöscht."

    override val updateHeading = "Update"
    override val updateInfo =
        "Sucht nach einer neuen Version auf GitHub. Dafür ist kurz eine Internetverbindung nötig, sonst arbeitet die App offline."
    override val updateSearching = "Suche …"
    override val updateNoApk = "Das neueste Release enthält keine App-Datei."
    override fun updateAvailable(tag: String, sizeMb: Long?) =
        "Neue Version verfügbar: $tag" + if (sizeMb != null) " ($sizeMb MB)" else ""
    override fun updateCurrent(version: String) = "Die App ist aktuell ($version)."
    override val updateSearchFailed = "Suche fehlgeschlagen."
    override val updateCheckButton = "Nach Update suchen"
    override val updateInstallButton = "Installieren …"
    override fun updateDownload(percent: Int) = "Download: $percent %"
    override fun updateInstallTitle(tag: String) = "$tag installieren?"
    override val updateInstallText =
        "Die Daten der App bleiben erhalten. Zur Sicherheit vorher unter „Import & Export“ den aktuellen Stand " +
            "exportieren. Danach fragt Android, ob die App aktualisiert werden soll. Beim ersten Mal muss dort " +
            "„Unbekannte Apps installieren“ für christa erlaubt werden."
    override val updateHandedOver = "Installation an Android übergeben. Bitte im System-Dialog bestätigen."
    override val updateInstallFailed = "Installation fehlgeschlagen."
    override val updateDownloadAndInstall = "Herunterladen und installieren"

    override val updNoRelease = "Es ist noch keine Version veröffentlicht."
    override val updRateLimited = "GitHub nimmt gerade keine Anfragen an (Abfragegrenze). Bitte in einer Stunde erneut versuchen."
    override fun updHttpError(code: Int) = "GitHub antwortet mit Fehler $code."
    override val updResponseTooLarge = "Antwort von GitHub zu groß."
    override val updAllowUnknownSources =
        "Android muss christa erst erlauben, Updates zu installieren. Bitte in den Einstellungen " +
            "„Dieser Quelle vertrauen“ einschalten, zurückkehren und erneut auf „Installieren“ tippen."
    override fun updDownloadFailed(code: Int) = "Download fehlgeschlagen (Fehler $code)."
    override val updApkTooLarge = "Die App-Datei ist ungewöhnlich groß, Download abgebrochen."
    override val updNoSpace = "Zu wenig freier Speicher für das Update."
    override val updDownloadAborted = "Download abgebrochen. Bitte erneut versuchen."
    override val updDownloadIncomplete = "Download unvollständig. Bitte erneut versuchen."
    override val updCannotSave = "Update-Datei konnte nicht gespeichert werden."
    override fun updCannotStart(message: String?) = "Installation konnte nicht gestartet werden: $message"
    override fun updNoConnection(detail: String) = "Keine Verbindung zu GitHub. Ist das WLAN eingeschaltet? ($detail)"
    override val updUnreadableResponse = "Antwort von GitHub nicht lesbar."
    override val updNoVersion = "Release ohne Versionsangabe."
    override fun updUnknownVersion(tag: String) = "Unbekanntes Versionsformat: $tag"

    override val aboutText =
        "App für Unterstützte Kommunikation. Copyright (C) 2026 awalt1. Lizenz: GNU GPL 3.0. Quellcode: https://github.com/awalt1/christa"
    override val emojiCredits =
        "Emoji-Grafiken: OpenMoji (https://openmoji.org), Lizenz CC BY-SA 4.0, verkleinert. Emoji-Suchbegriffe: " +
            "Unicode CLDR, Unicode License v3. Wortvorschläge: abgeleitet aus FrequencyWords (Hermit Dave, OpenSubtitles, " +
            "CC BY-SA 4.0) und der Leipzig Corpora Collection (CC BY), Lizenz CC BY-SA 4.0."
    override val emergencyNote = "Der Notfall-Knopf alarmiert niemanden. Er spielt nur ein lautes Signal und spricht einen Satz."
    override val brokenContentNote =
        "Hinweis: Ein unlesbarer Inhalt wurde im App-Speicher als „content.broken“ beiseitegelegt und durch den " +
            "Standardinhalt ersetzt. Bitte das zuletzt exportierte Paket importieren."
    override val loadWarningsHeading = "Warnungen beim Laden des Inhalts:"
    override val crashLogHeading = "Absturzprotokoll"
    override val noEntries = "Keine Einträge."
    override val clearLog = "Protokoll löschen"

    override val peopleIntro =
        "Jede Person und jedes Tier wird einmal angelegt und erscheint dann überall, wo Kacheln einen Platzhalter " +
            "enthalten. Die Reihenfolge gilt in allen Listen: Wichtige Personen nach oben."
    override val addPerson = "Person hinzufügen"
    override val editPerson = "Person bearbeiten"
    override val human = "Mensch"
    override val animal = "Tier"
    override val moveUp = "▲ nach oben"
    override val moveDown = "▼ nach unten"
    override fun deleteTitle(name: String) = "„$name“ löschen?"
    override val deletePersonText = "Die Person verschwindet aus allen Listen und Personenseiten."
    override val nameLabel = "Name (so wird die Person angesprochen)"
    override val pickPhoto = "Foto wählen …"
    override val removePhoto = "Foto entfernen"
    override val emojiIfNoPhoto = "oder Emoji (wenn kein Foto)"
    override val imageUnreadable = "Das Bild ist kein lesbares JPEG oder PNG."
    override val grammar = "Grammatik"
    override val grammarHint =
        "Nur nötig, wenn sich der Name im Satz ändert (z. B. „unser Hund“ → „unserem Hund“). Namen wie " +
            "„Oma“ bleiben gleich, dann die Felder leer lassen."
    override val dativeLabel = "Wem? (Dativ), z. B. „unserem Hund“"
    override val accusativeLabel = "Wen? (Akkusativ), z. B. „unseren Hund“"

    override fun previewSentences(p: Person): List<String> = buildList {
        add("Wie geht es ${p.dative}?")
        if (p.animal) add("Hat ${p.name} schon Futter bekommen?") else add("Bitte ruf ${p.accusative} an.")
        add(if (p.animal) "Bitte bring ${p.accusative} zu mir." else "Wann kommt ${p.name}?")
    }.map { SentencePath.capitalize(it) }

    override val noLabel = "(ohne Beschriftung)"
    override val addTile = "Kachel hinzufügen"
    override val editTile = "Kachel bearbeiten"
    override val levelUp = "Eine Ebene hoch"
    override val noChildrenHint =
        "Diese Kachel hat noch keine Unterkacheln. Sobald hier Kacheln stehen, öffnet sie eine Ebene, statt einen Satz zu sprechen."
    override fun openChildren(n: Int) = "Öffnen ($n)"
    override val addChildren = "Unterkacheln"

    override val markAdded = "eigene"
    override val markChanged = "geändert"
    override fun pendingHint(n: Int) = if (n == 1) "1 Änderung nicht übernommen" else "$n Änderungen nicht übernommen"
    override val pendingInfo =
        "Diese eigenen Kacheln passten beim letzten Neuladen des Standardinhalts nicht mehr in den Baum, etwa weil " +
            "ihr Thema entfallen ist. Sie lassen sich an passender Stelle einsortieren oder verwerfen."
    override fun pendingOrigin(path: String) = if (path.isEmpty()) "bisher auf der Startseite" else "bisher unter $path"
    override val pendingPlace = "Einsortieren …"
    override val pendingDiscard = "Verwerfen"
    override fun pendingPlacing(name: String) = "„$name“ einsortieren: Ebene öffnen, dann „Hier einsortieren“."
    override val pendingPlaceHere = "Hier einsortieren"
    override fun pendingDiscardTitle(name: String) = "„$name“ verwerfen?"
    override val pendingDiscardText = "Die Kachel und ihre Unterkacheln werden endgültig gelöscht."
    override fun deleteTileText(descendants: Int) =
        if (descendants > 0) "Mit der Kachel werden auch ihre $descendants Unterkacheln gelöscht." else "Die Kachel wird gelöscht."
    override val describeTopic = "Thema (wird nicht gesprochen)"
    override fun describeSentence(s: String?) = "Ganzer Satz: „$s“"
    override fun describeStart(s: String?) = "Satzanfang: „$s“"
    override fun describeSpeaks(s: String?) = "Spricht: „$s“"
    override val onlyHumansSuffix = " · nur Menschen"
    override val onlyAnimalsSuffix = " · nur Tiere"
    override val modeText = "Baustein"
    override val modeSentence = "Ganzer Satz"
    override val modeNone = "Nichts (Thema)"
    override val labelField = "Beschriftung (wird angezeigt, nie gesprochen)"
    override val spokenOnTap = "Beim Antippen wird gesprochen:"
    override val modeTextHint =
        "Der Baustein wird mit den Bausteinen davor zu einem Satz verbunden, z. B. „eine Tasse Kaffee“ → „mit Milch, bitte.“"
    override val modeSentenceHint = "Dieser Satz wird allein gesprochen, der Pfad davor entfällt."
    override val modeNoneHint = "Die Kachel öffnet nur die nächste Ebene und gehört nicht zum Satz (Thema)."
    override val modeNoneNeedsChildren = " „Nichts (Thema)“ geht erst, wenn die Kachel Unterkacheln hat."
    override val sentenceField = "Ganzer Satz"
    override val textField = "Gesprochener Baustein"
    override val insertPerson = "Person einsetzen:"
    override val placeholderName = "wer"
    override val placeholderDative = "wem"
    override val placeholderAccusative = "wen"
    override val motif = "Motiv"
    override val pickEmoji = "Emoji wählen …"
    override val pickImage = "Bild wählen …"
    override val chooseMotif = "Bitte ein Motiv wählen."
    override val borderColor = "Randfarbe"
    override val forWhichPeople = "Für welche Personen (nur bei Personen-Platzhaltern wichtig)"
    override val all = "Alle"
    override val onlyHumans = "Nur Menschen"
    override val onlyAnimals = "Nur Tiere"

    override val emojiPickerTitle = "Emoji wählen (bis zu drei)"
    override val emojiChosen = "Gewählt:"
    override val emojiNoneYet = "noch keins"
    override val emojiTapToRemove = "(antippen zum Entfernen)"
    override val emojiSearch = "Suchen, z. B. „Tee“, „Hund“, „Bett“"
    override val loading = "Lade …"

    override fun emojiGroup(id: String): String? = when (id) {
        "smileys-emotion" -> "Gesichter"
        "people-body" -> "Menschen"
        "animals-nature" -> "Tiere & Natur"
        "food-drink" -> "Essen & Trinken"
        "travel-places" -> "Orte & Reisen"
        "activities" -> "Aktivitäten"
        "objects" -> "Gegenstände"
        "symbols" -> "Symbole"
        "flags" -> "Flaggen"
        else -> null
    }

    override fun issue(i: Issue) = if (i.line != null) "Zeile ${i.line}: ${i.message}" else i.message
    override fun pYamlUnreadable(detail: String) = "YAML nicht lesbar: $detail"
    override val pNotAMap = "Die Datei ist keine YAML-Zuordnung."
    override val pSchemaMissing = "Schlüssel „schema“ fehlt."
    override val pSchemaNotInt = "„schema“ ist keine ganze Zahl."
    override fun pSchemaTooNew(schema: Int, known: Int) =
        "Schema $schema ist neuer als diese App (kennt $known). Bitte die App aktualisieren."
    override fun pSchemaUnknown(schema: Int) = "Unbekannte Schema-Version $schema."
    override val pTilesNotList = "Unter „tiles“ steht keine Liste von Kacheln."
    override fun pUnknownKey(key: String) = "Unbekannter Schlüssel „$key“ wird ignoriert."
    override val pPeopleNotList = "„people“ ist keine Liste und wird ignoriert."
    override val pPersonNotMap = "Eintrag in „people“ ist keine Zuordnung und wird übersprungen."
    override fun pUnknownPersonKey(key: String) = "Unbekannter Schlüssel „$key“ bei einer Person wird ignoriert."
    override val pPersonNoName = "Person ohne „name“ wird übersprungen."
    override fun pPersonNoId(name: String) = "Person „$name“ hat keine id, eine neue wird vergeben."
    override fun pInvalidId(id: String) = "id „$id“ ist ungültig oder doppelt, eine neue wird vergeben."
    override val pTileNotMap = "Eintrag ist keine Kachel (keine Zuordnung) und wird übersprungen."
    override val pChildrenNotList = "„children“ ist keine Liste und wird ignoriert."
    override fun tileRef(name: String) = "Kachel „$name“"
    override fun personRef(name: String) = "Person „$name“"
    override fun pTileNoId(where: String) = "$where hat keine id, eine neue wird vergeben."
    override fun pTileInvalidId(where: String, id: String) = "$where: id „$id“ ist ungültig oder doppelt, eine neue wird vergeben."
    override fun pEllipsis(where: String) = "$where: „…“ am Ende des label wird entfernt, die App setzt es selbst (ADR 0018)."
    override fun pChildrenAndSentence(where: String) = "$where hat „children“ und „sentence“, „sentence“ wird ignoriert."
    override fun pSpeakFalseWithoutChildren(where: String) = "$where: „speak: false“ gilt nur mit „children“ und wird ignoriert."
    override fun pNoLabelUsesText(where: String) = "$where hat kein „label“, der Text wird angezeigt."
    override fun pNoLabelNoText(id: String) = "Kachel ohne „label“ und ohne Text (id „$id“)."
    override fun pNoTextUsesLabel(where: String) = "$where hat keinen „text“, das label wird gesprochen."
    override fun pBadColor(where: String, value: String) = "$where: Farbe „$value“ ist kein Hex-Wert #RRGGBB, es gilt die Standardfarbe."
    override fun pBadOnly(where: String, value: String) = "$where: „only: $value“ ist ungültig und gilt als „für alle“."
    override fun pBadImagePath(where: String, path: String) =
        "$where: Bildpfad „$path“ ist ungültig (absolut oder mit „..“) und wird ignoriert."
    override fun pEmojiOtherText(where: String) = "$where: Im Feld „emoji“ steht anderer Text, er wird ignoriert."
    override fun pTooManyEmojis(where: String) = "$where: Mehr als drei Emojis, es gelten die ersten drei."
    override fun pImageAndEmoji(where: String) = "$where hat „image“ und „emoji“, das Bild hat Vorrang."
    override fun pNoMotif(where: String) = "$where hat kein Motiv, es erscheint ein Platzhalter."
    override fun pNotBoolean(key: String, value: String) = "„$key: $value“ ist kein Wahrheitswert und wird ignoriert."

    override val zYamlTooLarge = "content.yaml ist zu groß."
    override val zNotZip = "Die Datei ist kein lesbares ZIP-Paket."
    override fun zIoError(message: String?) = "Lesen oder Schreiben fehlgeschlagen: $message"
    override val zNotPrepared = "Import ist nicht mehr vorbereitet."
    override val zTooManyFiles = "Das Paket enthält zu viele Dateien."
    override fun zBadPath(name: String) = "Unzulässiger Pfad im Paket: $name"
    override fun zFileTooLarge(name: String) = "Die Datei $name ist zu groß."
    override val zTooLargeUnpacked = "Das Paket ist entpackt zu groß."
    override val zEmpty = "Das Paket ist leer oder keine ZIP-Datei."
    override val zNoContentYaml = "Im Paket fehlt die Datei content.yaml."
    override fun zImageCase(rel: String, actual: String) =
        "Bild „$rel“ heißt im Paket „$actual“ (Groß-/Kleinschreibung), es wird verwendet."
    override fun zImageMissing(rel: String) = "Bild „$rel“ fehlt im Paket, es erscheint ein Platzhalter."
    override fun zImageUnreadable(rel: String) = "Bild „$rel“ ist kein lesbares JPEG oder PNG, es erscheint ein Platzhalter."
    override fun zUnusedImages(n: Int) = "$n Bilder im Paket werden von keiner Kachel verwendet und nicht übernommen."
    override val zNoSpace = "Nicht genug freier Speicher für den Import."
}

/** Zeitstempel im Verlauf, z. B. „2026-12-07T08:15:00+01:00“. */
internal val ISO_TIME = Regex("^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2})")
