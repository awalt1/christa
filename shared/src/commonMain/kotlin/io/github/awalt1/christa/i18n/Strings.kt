package io.github.awalt1.christa.i18n

import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.Person

/**
 * Alle festen Texte der App in einer Sprache (ADR 0025). Ohne Bibliothek: Jede Sprache ist ein Objekt,
 * fehlt eine Übersetzung, baut die App nicht. Die Kachelinhalte stehen nicht hier, sondern in der `content.yaml`.
 */
interface Strings {
    companion object {
        /** Seite der Sprachausgabe-Engine SherpaTTS bei F-Droid (Hinweis in den Optionen, ohne Gewähr). */
        const val SHERPA_TTS_URL = "https://f-droid.org/packages/org.woheller69.ttsengine/"
    }

    // ---- Feste Sätze (werden gesprochen) ----
    val spokenYes: String
    val spokenNo: String
    val defaultEmergencySentence: String
    val speechTestSentence: String

    // ---- Alltagsansicht ----
    val repeat: String
    val back: String
    val home: String
    val history: String
    val bell: String
    val emergency: String
    val emergencyStop: String
    val yes: String
    val no: String
    val pageUp: String
    val pageDown: String
    val noTiles: String

    // ---- Tastatur (ADR 0028) ----
    /** Beschriftung der Kachel „anderes…“ ohne „…“. */
    val otherTile: String
    val keyboardLayout: io.github.awalt1.christa.keyboard.KeyboardLayout
    val keyboardPlaceholder: String
    val keySpace: String
    val keyDelete: String
    val keyDeleteWord: String
    val keySpeak: String
    val keyUmlaut: String
    val historyEmpty: String

    /** „2026-12-07T08:15:00+01:00“ → kurze Zeitangabe für den Verlauf; Unbekanntes bleibt leer. */
    fun formatTime(iso: String): String

    // ---- Optionen: Rahmen ----
    val optionsTitle: String
    val done: String
    val sectionSettings: String
    val sectionPeople: String
    val sectionTiles: String
    val sectionContent: String
    val sectionHistory: String
    val sectionInfo: String

    // ---- Allgemeine Schaltflächen ----
    val cancel: String
    val close: String
    val save: String
    val delete: String
    val edit: String
    val replace: String
    val apply: String
    val preview: String
    fun saveFailed(message: String?): String
    fun error(message: String): String
    val pleaseWait: String

    // ---- Sprachwahl beim ersten Start ----
    val chooseLanguage: String
    val languageLaterHint: String

    // ---- Einstellungen ----
    val language: String
    val languageHint: String
    val partialStepsTitle: String
    val partialStepsHint: String
    val clickSoundTitle: String
    val clickSoundHint: String
    val vibrationTitle: String
    val vibrationHint: String
    val lockTitle: String
    fun lockValue(ms: Int): String
    val otherTileTitle: String
    val otherTileHint: String
    val keyLockTitle: String
    fun keyLockValue(ms: Int): String
    val tileSizeTitle: String
    fun tileSizeValue(columns: Int): String
    val speechRateTitle: String
    val gearHoldTitle: String
    fun gearHoldValue(seconds: Double): String
    val emergencyHeading: String
    val emergencyInfo: String
    val emergencySentenceLabel: String
    val applySentence: String
    val testSpeech: String
    val voiceTitle: String
    val voiceHint: String
    val voiceDefault: String
    fun voiceNumber(n: Int): String
    val voicesSearching: String
    val voicesNone: String
    val moreSpeechSettings: String
    val betterVoiceInfo: String
    val betterVoiceLink: String
    val testBell: String

    // ---- Import & Export ----
    val contentIntro: String
    fun contentCurrent(tiles: Int, people: Int): String
    fun exported(name: String): String
    val exportButton: String
    val importButton: String
    val importWarning: String
    val restoreButton: String
    val restoreTitle: String
    fun restoreText(language: Language, hasBase: Boolean, applied: Int, parked: Int): String
    val restoreKeepEdits: String
    val restoreDiscardEdits: String
    fun restored(applied: Int, parked: Int): String
    val restoreCheckFailed: String
    fun backupButton(time: String): String
    val backupTitle: String
    val backupText: String
    val backupRestored: String
    val backupMissing: String
    fun imported(tiles: Int, people: Int): String
    val importConfirmTitle: String
    val importImpossible: String
    fun importSummary(tiles: Int, people: Int, images: Int, warnings: Int): String
    val importReplaces: String
    fun moreWarnings(n: Int): String

    // ---- Verlauf (Optionen) ----
    val historyInfo: String
    fun historyCount(n: Int): String
    val historyClearButton: String
    val historyClearTitle: String
    val historyClearText: String
    val learnedHeading: String
    val learnedInfo: String
    fun learnedCount(texts: Int, words: Int): String
    val learnedExportButton: String
    val learnedResetButton: String
    val learnedResetTitle: String
    val learnedResetText: String

    // ---- Update ----
    val updateHeading: String
    val updateInfo: String
    val updateSearching: String
    val updateNoApk: String
    fun updateAvailable(tag: String, sizeMb: Long?): String
    fun updateCurrent(version: String): String
    val updateSearchFailed: String
    val updateCheckButton: String
    val updateInstallButton: String
    fun updateDownload(percent: Int): String
    fun updateInstallTitle(tag: String): String
    val updateInstallText: String
    val updateHandedOver: String
    val updateInstallFailed: String
    val updateDownloadAndInstall: String

    // Meldungen der Update-Prüfung (ADR 0010)
    val updNoRelease: String
    val updRateLimited: String
    fun updHttpError(code: Int): String
    val updResponseTooLarge: String
    val updAllowUnknownSources: String
    fun updDownloadFailed(code: Int): String
    val updApkTooLarge: String
    val updNoSpace: String
    val updDownloadAborted: String
    val updDownloadIncomplete: String
    val updCannotSave: String
    fun updCannotStart(message: String?): String
    fun updNoConnection(detail: String): String
    val updUnreadableResponse: String
    val updNoVersion: String
    fun updUnknownVersion(tag: String): String

    // ---- Info ----
    val aboutText: String
    val emojiCredits: String
    val emergencyNote: String
    val brokenContentNote: String
    val loadWarningsHeading: String
    val crashLogHeading: String
    val noEntries: String
    val clearLog: String

    // ---- Personen ----
    val peopleIntro: String
    val addPerson: String
    val editPerson: String
    val human: String
    val animal: String
    val moveUp: String
    val moveDown: String
    fun deleteTitle(name: String): String
    val deletePersonText: String
    val nameLabel: String
    val pickPhoto: String
    val removePhoto: String
    val emojiIfNoPhoto: String
    val imageUnreadable: String
    val grammar: String
    val grammarHint: String
    val dativeLabel: String
    val accusativeLabel: String

    /** Beispielsätze im Personendialog, damit falsche Formen sofort auffallen (ADR 0016). */
    fun previewSentences(p: Person): List<String>

    // ---- Kachel-Editor ----
    val noLabel: String
    val addTile: String
    val editTile: String
    val levelUp: String
    val noChildrenHint: String
    fun openChildren(n: Int): String
    val addChildren: String

    // ---- Eigene Änderungen und geparkte Einträge (ADR 0032) ----
    val markAdded: String
    val markChanged: String
    fun pendingHint(n: Int): String
    val pendingInfo: String
    fun pendingOrigin(path: String): String
    val pendingPlace: String
    val pendingDiscard: String
    fun pendingPlacing(name: String): String
    val pendingPlaceHere: String
    fun pendingDiscardTitle(name: String): String
    val pendingDiscardText: String
    fun deleteTileText(descendants: Int): String
    val describeTopic: String
    fun describeSentence(s: String?): String
    fun describeStart(s: String?): String
    fun describeSpeaks(s: String?): String
    val onlyHumansSuffix: String
    val onlyAnimalsSuffix: String
    val modeText: String
    val modeSentence: String
    val modeNone: String
    val labelField: String
    val spokenOnTap: String
    val modeTextHint: String
    val modeSentenceHint: String
    val modeNoneHint: String
    val modeNoneNeedsChildren: String
    val sentenceField: String
    val textField: String
    val insertPerson: String
    val placeholderName: String
    val placeholderDative: String
    val placeholderAccusative: String
    val motif: String
    val pickEmoji: String
    val pickImage: String
    val chooseMotif: String
    val borderColor: String
    val forWhichPeople: String
    val all: String
    val onlyHumans: String
    val onlyAnimals: String

    // ---- Emoji-Auswahl ----
    val emojiPickerTitle: String
    val emojiChosen: String
    val emojiNoneYet: String
    val emojiTapToRemove: String
    val emojiSearch: String
    val loading: String

    /** Name einer OpenMoji-Gruppe, `null` für unbekannte. */
    fun emojiGroup(id: String): String?

    // ---- Prüfung der content.yaml (ADR 0017) ----
    fun issue(i: Issue): String
    fun pYamlUnreadable(detail: String): String
    val pNotAMap: String
    val pSchemaMissing: String
    val pSchemaNotInt: String
    fun pSchemaTooNew(schema: Int, known: Int): String
    fun pSchemaUnknown(schema: Int): String
    val pTilesNotList: String
    fun pUnknownKey(key: String): String
    val pPeopleNotList: String
    val pPersonNotMap: String
    fun pUnknownPersonKey(key: String): String
    val pPersonNoName: String
    fun pPersonNoId(name: String): String
    fun pInvalidId(id: String): String
    val pTileNotMap: String
    val pChildrenNotList: String
    fun tileRef(name: String): String
    fun personRef(name: String): String
    fun pTileNoId(where: String): String
    fun pTileInvalidId(where: String, id: String): String
    fun pEllipsis(where: String): String
    fun pChildrenAndSentence(where: String): String
    fun pSpeakFalseWithoutChildren(where: String): String
    fun pNoLabelUsesText(where: String): String
    fun pNoLabelNoText(id: String): String
    fun pNoTextUsesLabel(where: String): String
    fun pBadColor(where: String, value: String): String
    fun pBadOnly(where: String, value: String): String
    fun pBadImagePath(where: String, path: String): String
    fun pEmojiOtherText(where: String): String
    fun pTooManyEmojis(where: String): String
    fun pImageAndEmoji(where: String): String
    fun pNoMotif(where: String): String
    fun pNotBoolean(key: String, value: String): String

    // ---- Import als ZIP (ADR 0006) ----
    val zYamlTooLarge: String
    val zNotZip: String
    fun zIoError(message: String?): String
    val zNotPrepared: String
    val zTooManyFiles: String
    fun zBadPath(name: String): String
    fun zFileTooLarge(name: String): String
    val zTooLargeUnpacked: String
    val zEmpty: String
    val zNoContentYaml: String
    fun zImageCase(rel: String, actual: String): String
    fun zImageMissing(rel: String): String
    fun zImageUnreadable(rel: String): String
    fun zUnusedImages(n: Int): String
    val zNoSpace: String
}
