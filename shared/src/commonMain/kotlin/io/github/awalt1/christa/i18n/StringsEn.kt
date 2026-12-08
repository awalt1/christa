package io.github.awalt1.christa.i18n

import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.Person
import io.github.awalt1.christa.content.SentencePath

/** Englische Texte (ADR 0025). */
object StringsEn : Strings {
    override val spokenYes = "Yes."
    override val spokenNo = "No."
    override val defaultEmergencySentence = "Help! Please come to me right away!"
    override val speechTestSentence = "This is a test of the speech output."

    override val repeat = "Say again"
    override val back = "Back"
    override val home = "Home"
    override val history = "History"
    override val bell = "Bell"
    override val emergency = "Emergency"
    override val emergencyStop = "Stop"
    override val yes = "Yes"
    override val no = "No"
    override val pageUp = "Previous page"
    override val pageDown = "Next page"
    override val noTiles = "No tiles available."
    override val otherTile = "other"
    override val keyboardLayout = io.github.awalt1.christa.keyboard.KeyboardLayout.QWERTY
    override val keyboardPlaceholder = "Type …"
    override val keySpace = "space"
    override val keyDelete = "Delete"
    override val keyDeleteWord = "word"
    override val keySpeak = "Speak"
    override val keyUmlaut = "Umlauts"
    override val historyEmpty = "No sentences spoken yet."

    private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    override fun formatTime(iso: String): String {
        val m = ISO_TIME.find(iso) ?: return ""
        val (_, mo, d, h, mi) = m.destructured
        val month = MONTHS.getOrNull(mo.toInt() - 1) ?: return ""
        return "${d.toInt()} $month $h:$mi"
    }

    override val optionsTitle = "Options"
    override val done = "Done"
    override val sectionSettings = "Settings"
    override val sectionPeople = "People"
    override val sectionTiles = "Tiles"
    override val sectionContent = "Import & export"
    override val sectionHistory = "History"
    override val sectionInfo = "About"

    override val cancel = "Cancel"
    override val close = "Close"
    override val save = "Save"
    override val delete = "Delete"
    override val edit = "Edit"
    override val replace = "Replace"
    override val apply = "Apply"
    override val preview = "Preview"
    override fun saveFailed(message: String?) = "Saving failed: $message"
    override fun error(message: String) = "Error: $message"
    override val pleaseWait = "Please wait …"

    override val chooseLanguage = "Choose language"
    override val languageLaterHint = "The language can be changed later in the options."

    override val language = "Language"
    override val languageHint =
        "Language of the menus and the speech output. Each language has its own content with its own changes, " +
            "switching loads the respective one. \"Reload default content\" only affects the current language."
    override val partialStepsTitle = "Speak partial steps"
    override val partialStepsHint =
        "When a tile that opens a new level is tapped, speak its phrase. At the end, the whole sentence is always spoken."
    override val clickSoundTitle = "Click sound"
    override val clickSoundHint = "Short, quiet sound when tapping."
    override val vibrationTitle = "Vibration"
    override val vibrationHint = "Short vibration when tapping, if the device supports it."
    override val lockTitle = "Lock time after a tap"
    override fun lockValue(ms: Int) = "$ms ms – further touches are ignored for this long (prevents double taps)."
    override val otherTileTitle = "Tile “other …” with keyboard"
    override val otherTileHint = "At the end of every level. Opens a keyboard with word suggestions, already containing the sentence so far."
    override val keyLockTitle = "Keyboard lock time"
    override fun keyLockValue(ms: Int) = "$ms ms – shorter than for tiles, so that double letters work."
    override val tileSizeTitle = "Tile size"
    override fun tileSizeValue(columns: Int) = "$columns tiles side by side (fewer = larger tiles)."
    override val speechRateTitle = "Speech rate"
    override val gearHoldTitle = "Hold the gear"
    override fun gearHoldValue(seconds: Double) = "$seconds s until the options open."
    override val emergencyHeading = "Emergency"
    override val emergencyInfo =
        "The emergency button plays a loud signal and speaks the sentence below. It does not alert anyone: " +
            "no call, no message and no emergency call is made."
    override val emergencySentenceLabel = "Emergency sentence"
    override val applySentence = "Apply sentence"
    override val testSpeech = "Test speech output"
    override val voiceTitle = "Voice"
    override val voiceHint = "Tap to select a voice and hear a sample sentence."
    override val voiceDefault = "Default"
    override fun voiceNumber(n: Int) = "Voice $n"
    override val voicesSearching = "Searching for voices …"
    override val voicesNone = "No further voices found for this language."
    override val moreSpeechSettings = "More settings …"
    override val betterVoiceInfo =
        "More natural offline voices are available, for example, from the free open-source app SherpaTTS. " +
            "After installing it, download a voice there; it will then appear in the list above. " +
            "SherpaTTS is a third-party offering and not part of this app. You install and use it at your own " +
            "risk; we accept no liability for third-party apps or content."
    override val betterVoiceLink = "Open SherpaTTS on F-Droid (internet required)"
    override val testBell = "Test bell"

    override val contentIntro =
        "A package is a ZIP file with content.yaml and the folder images/. It contains the tiles, the people and " +
            "the images, but no settings and no history."
    override fun contentCurrent(tiles: Int, people: Int) = "Currently: $tiles tiles, $people people."
    override fun exported(name: String) = "Exported: $name"
    override val exportButton = "Export …"
    override val importButton = "Import …"
    override val importWarning =
        "An import replaces the entire content. Changes made only on this device and not exported will be lost. " +
            "Export first!"
    override val restoreButton = "Reload default content …"
    override val restoreTitle = "Reload default content?"
    override fun restoreText(language: Language, hasBase: Boolean, applied: Int, parked: Int) =
        "The ${language.nativeName} tiles will be brought up to the built-in default content. " +
            (
                if (hasBase) {
                    "Your own changes are applied again afterwards: $applied will be kept" +
                        (if (parked > 0) ", $parked cannot be matched and are set aside for sorting in." else ".")
                } else {
                    "No own changes are known for this content, so the tiles will be replaced completely. From then " +
                        "on, own changes are remembered and kept on the next reload."
                }
                ) +
            " People are kept with their names and photos, the other language is not touched. The current content " +
            "is backed up and can be brought back."
    override val restoreKeepEdits = "Reload"
    override val restoreDiscardEdits = "Reset everything"
    override fun restored(applied: Int, parked: Int) =
        "Default content reloaded. $applied own changes kept" +
            if (parked > 0) ", $parked set aside for sorting in (under \"Tiles\")." else "."
    override val restoreCheckFailed = "Your own changes could not be carried over safely. Nothing was changed."
    override fun backupButton(time: String) = "Bring back the content before the last reload ($time) …"
    override val backupTitle = "Bring back the content before the last reload?"
    override val backupText =
        "Tiles, people and images of this language are replaced by the backup. The current content becomes the " +
            "backup instead, so this step can be undone."
    override val backupRestored = "The content before the last reload is back."
    override val backupMissing = "There is no readable backup."
    override fun imported(tiles: Int, people: Int) = "Imported: $tiles tiles, $people people."
    override val importConfirmTitle = "Import package?"
    override val importImpossible = "Import not possible"
    override fun importSummary(tiles: Int, people: Int, images: Int, warnings: Int) =
        "$tiles tiles, $people people, $images images" + if (warnings == 0) ", no warnings." else ", $warnings warnings."
    override val importReplaces = "The current content will be replaced completely."
    override fun moreWarnings(n: Int) = "… and $n more."

    override val historyInfo =
        "The history contains the most recently spoken sentences (at most 50). It stays on this device and is never exported."
    override fun historyCount(n: Int) = "Entries: $n"
    override val historyClearButton = "Clear history …"
    override val historyClearTitle = "Clear history?"
    override val historyClearText = "All saved sentences will be deleted."
    override val learnedHeading = "Learned by the keyboard"
    override val learnedInfo =
        "The keyboard remembers spoken free texts, words and word pairs for better suggestions, plus the level from " +
            "which “other …” was opened. This shows where tiles are missing. It stays on the device; the export is meant " +
            "for evaluation and contains personal sentences: keep it private. It is not part of the content package."
    override fun learnedCount(texts: Int, words: Int) = "Free texts: $texts, words: $words"
    override val learnedExportButton = "Export learned data …"
    override val learnedResetButton = "Reset learned data …"
    override val learnedResetTitle = "Reset learned data?"
    override val learnedResetText = "All learned free texts, words and word pairs will be deleted."

    override val updateHeading = "Update"
    override val updateInfo =
        "Looks for a new version on GitHub. This briefly needs an internet connection; otherwise the app works offline."
    override val updateSearching = "Searching …"
    override val updateNoApk = "The latest release does not contain an app file."
    override fun updateAvailable(tag: String, sizeMb: Long?) =
        "New version available: $tag" + if (sizeMb != null) " ($sizeMb MB)" else ""
    override fun updateCurrent(version: String) = "The app is up to date ($version)."
    override val updateSearchFailed = "Search failed."
    override val updateCheckButton = "Check for updates"
    override val updateInstallButton = "Install …"
    override fun updateDownload(percent: Int) = "Download: $percent %"
    override fun updateInstallTitle(tag: String) = "Install $tag?"
    override val updateInstallText =
        "The app's data is kept. To be safe, export the current content under “Import & export” first. " +
            "Android will then ask whether to update the app. The first time, “Install unknown apps” must be " +
            "allowed for christa there."
    override val updateHandedOver = "Installation handed over to Android. Please confirm in the system dialog."
    override val updateInstallFailed = "Installation failed."
    override val updateDownloadAndInstall = "Download and install"

    override val updNoRelease = "No version has been published yet."
    override val updRateLimited = "GitHub is not accepting requests right now (rate limit). Please try again in an hour."
    override fun updHttpError(code: Int) = "GitHub responded with error $code."
    override val updResponseTooLarge = "Response from GitHub too large."
    override val updAllowUnknownSources =
        "Android first has to allow christa to install updates. Please turn on “Allow from this source” in the " +
            "settings, come back and tap “Install” again."
    override fun updDownloadFailed(code: Int) = "Download failed (error $code)."
    override val updApkTooLarge = "The app file is unusually large, download cancelled."
    override val updNoSpace = "Not enough free storage for the update."
    override val updDownloadAborted = "Download interrupted. Please try again."
    override val updDownloadIncomplete = "Download incomplete. Please try again."
    override val updCannotSave = "The update file could not be saved."
    override fun updCannotStart(message: String?) = "The installation could not be started: $message"
    override fun updNoConnection(detail: String) = "No connection to GitHub. Is Wi-Fi turned on? ($detail)"
    override val updUnreadableResponse = "Response from GitHub not readable."
    override val updNoVersion = "Release without a version."
    override fun updUnknownVersion(tag: String) = "Unknown version format: $tag"

    override val aboutText =
        "App for augmentative and alternative communication (AAC). Copyright (C) 2026 awalt1. License: GNU GPL 3.0. " +
            "Source code: https://github.com/awalt1/christa"
    override val emojiCredits =
        "Emoji graphics: OpenMoji (https://openmoji.org), license CC BY-SA 4.0, scaled down. Emoji search terms: " +
            "Unicode CLDR, Unicode License v3. Word suggestions: derived from FrequencyWords (Hermit Dave, OpenSubtitles, " +
            "CC BY-SA 4.0) and the Leipzig Corpora Collection (CC BY), license CC BY-SA 4.0."
    override val emergencyNote = "The emergency button does not alert anyone. It only plays a loud signal and speaks a sentence."
    override val brokenContentNote =
        "Note: Unreadable content was set aside in the app storage as “content.broken” and replaced by the default " +
            "content. Please import the most recently exported package."
    override val loadWarningsHeading = "Warnings while loading the content:"
    override val crashLogHeading = "Crash log"
    override val noEntries = "No entries."
    override val clearLog = "Clear log"

    override val peopleIntro =
        "Each person and each animal is added once and then appears wherever tiles contain a placeholder. " +
            "The order applies to all lists: put important people at the top."
    override val addPerson = "Add person"
    override val editPerson = "Edit person"
    override val human = "Human"
    override val animal = "Animal"
    override val moveUp = "▲ up"
    override val moveDown = "▼ down"
    override fun deleteTitle(name: String) = "Delete “$name”?"
    override val deletePersonText = "The person disappears from all lists and person pages."
    override val nameLabel = "Name (as the person is addressed)"
    override val pickPhoto = "Choose photo …"
    override val removePhoto = "Remove photo"
    override val emojiIfNoPhoto = "or emoji (if no photo)"
    override val imageUnreadable = "The image is not a readable JPEG or PNG."
    override val grammar = "Grammar"
    override val grammarHint =
        "Only needed for German content, where a name can change in a sentence (dative and accusative). " +
            "For English, leave these fields empty."
    override val dativeLabel = "Dative form (German), e.g. “unserem Hund”"
    override val accusativeLabel = "Accusative form (German), e.g. “unseren Hund”"

    override fun previewSentences(p: Person): List<String> = buildList {
        add("How is ${p.name}?")
        if (p.animal) add("Has ${p.name} been fed yet?") else add("Please call ${p.name}.")
        add(if (p.animal) "Please bring ${p.name} to me." else "When is ${p.name} coming?")
    }.map { SentencePath.capitalize(it) }

    override val noLabel = "(no label)"
    override val addTile = "Add tile"
    override val editTile = "Edit tile"
    override val levelUp = "One level up"
    override val noChildrenHint =
        "This tile has no sub-tiles yet. As soon as there are tiles here, it opens a level instead of speaking a sentence."
    override fun openChildren(n: Int) = "Open ($n)"
    override val addChildren = "Sub-tiles"

    override val markAdded = "own"
    override val markChanged = "changed"
    override fun pendingHint(n: Int) = if (n == 1) "1 change not applied" else "$n changes not applied"
    override val pendingInfo =
        "These own tiles no longer fitted into the tree when the default content was last reloaded, for example " +
            "because their topic was removed. Sort them in at a suitable place or discard them."
    override fun pendingOrigin(path: String) = if (path.isEmpty()) "previously on the home page" else "previously under $path"
    override val pendingPlace = "Sort in …"
    override val pendingDiscard = "Discard"
    override fun pendingPlacing(name: String) = "Sort in “$name”: open a level, then “Sort in here”."
    override val pendingPlaceHere = "Sort in here"
    override fun pendingDiscardTitle(name: String) = "Discard “$name”?"
    override val pendingDiscardText = "The tile and its sub-tiles will be deleted for good."
    override fun deleteTileText(descendants: Int) =
        if (descendants > 0) "Its $descendants sub-tiles will be deleted as well." else "The tile will be deleted."
    override val describeTopic = "Topic (not spoken)"
    override fun describeSentence(s: String?) = "Whole sentence: “$s”"
    override fun describeStart(s: String?) = "Sentence start: “$s”"
    override fun describeSpeaks(s: String?) = "Speaks: “$s”"
    override val onlyHumansSuffix = " · humans only"
    override val onlyAnimalsSuffix = " · animals only"
    override val modeText = "Phrase"
    override val modeSentence = "Whole sentence"
    override val modeNone = "Nothing (topic)"
    override val labelField = "Label (shown, never spoken)"
    override val spokenOnTap = "Spoken when tapped:"
    override val modeTextHint =
        "The phrase is joined with the phrases before it into a sentence, e.g. “A cup of coffee” → “with milk, please.”"
    override val modeSentenceHint = "This sentence is spoken on its own; the path before it is dropped."
    override val modeNoneHint = "The tile only opens the next level and is not part of the sentence (topic)."
    override val modeNoneNeedsChildren = " “Nothing (topic)” is only possible once the tile has sub-tiles."
    override val sentenceField = "Whole sentence"
    override val textField = "Spoken phrase"
    override val insertPerson = "Insert person:"
    override val placeholderName = "name"
    override val placeholderDative = "German dative"
    override val placeholderAccusative = "German accusative"
    override val motif = "Picture"
    override val pickEmoji = "Choose emoji …"
    override val pickImage = "Choose image …"
    override val chooseMotif = "Please choose a picture."
    override val borderColor = "Border colour"
    override val forWhichPeople = "For which people (only relevant with person placeholders)"
    override val all = "All"
    override val onlyHumans = "Humans only"
    override val onlyAnimals = "Animals only"

    override val emojiPickerTitle = "Choose emoji (up to three)"
    override val emojiChosen = "Chosen:"
    override val emojiNoneYet = "none yet"
    override val emojiTapToRemove = "(tap to remove)"
    override val emojiSearch = "Search, e.g. “tea”, “dog”, “bed”"
    override val loading = "Loading …"

    override fun emojiGroup(id: String): String? = when (id) {
        "smileys-emotion" -> "Faces"
        "people-body" -> "People"
        "animals-nature" -> "Animals & nature"
        "food-drink" -> "Food & drink"
        "travel-places" -> "Places & travel"
        "activities" -> "Activities"
        "objects" -> "Objects"
        "symbols" -> "Symbols"
        "flags" -> "Flags"
        else -> null
    }

    override fun issue(i: Issue) = if (i.line != null) "Line ${i.line}: ${i.message}" else i.message
    override fun pYamlUnreadable(detail: String) = "YAML not readable: $detail"
    override val pNotAMap = "The file is not a YAML mapping."
    override val pSchemaMissing = "Key “schema” is missing."
    override val pSchemaNotInt = "“schema” is not a whole number."
    override fun pSchemaTooNew(schema: Int, known: Int) =
        "Schema $schema is newer than this app (knows $known). Please update the app."
    override fun pSchemaUnknown(schema: Int) = "Unknown schema version $schema."
    override val pTilesNotList = "“tiles” does not contain a list of tiles."
    override fun pUnknownKey(key: String) = "Unknown key “$key” is ignored."
    override val pPeopleNotList = "“people” is not a list and is ignored."
    override val pPersonNotMap = "An entry in “people” is not a mapping and is skipped."
    override fun pUnknownPersonKey(key: String) = "Unknown key “$key” for a person is ignored."
    override val pPersonNoName = "Person without “name” is skipped."
    override fun pPersonNoId(name: String) = "Person “$name” has no id, a new one is assigned."
    override fun pInvalidId(id: String) = "id “$id” is invalid or duplicate, a new one is assigned."
    override val pTileNotMap = "An entry is not a tile (not a mapping) and is skipped."
    override val pChildrenNotList = "“children” is not a list and is ignored."
    override fun tileRef(name: String) = "Tile “$name”"
    override fun personRef(name: String) = "Person “$name”"
    override fun pTileNoId(where: String) = "$where has no id, a new one is assigned."
    override fun pTileInvalidId(where: String, id: String) = "$where: id “$id” is invalid or duplicate, a new one is assigned."
    override fun pEllipsis(where: String) = "$where: “…” at the end of the label is removed, the app adds it itself (ADR 0018)."
    override fun pChildrenAndSentence(where: String) = "$where has “children” and “sentence”, “sentence” is ignored."
    override fun pSpeakFalseWithoutChildren(where: String) = "$where: “speak: false” only applies with “children” and is ignored."
    override fun pNoLabelUsesText(where: String) = "$where has no “label”, the text is shown."
    override fun pNoLabelNoText(id: String) = "Tile without “label” and without text (id “$id”)."
    override fun pNoTextUsesLabel(where: String) = "$where has no “text”, the label is spoken."
    override fun pBadColor(where: String, value: String) = "$where: colour “$value” is not a hex value #RRGGBB, the default colour applies."
    override fun pBadOnly(where: String, value: String) = "$where: “only: $value” is invalid and counts as “for everyone”."
    override fun pBadImagePath(where: String, path: String) =
        "$where: image path “$path” is invalid (absolute or with “..”) and is ignored."
    override fun pEmojiOtherText(where: String) = "$where: the field “emoji” contains other text, it is ignored."
    override fun pTooManyEmojis(where: String) = "$where: more than three emojis, the first three apply."
    override fun pImageAndEmoji(where: String) = "$where has “image” and “emoji”, the image takes precedence."
    override fun pNoMotif(where: String) = "$where has no picture, a placeholder is shown."
    override fun pNotBoolean(key: String, value: String) = "“$key: $value” is not a boolean and is ignored."

    override val zYamlTooLarge = "content.yaml is too large."
    override val zNotZip = "The file is not a readable ZIP package."
    override fun zIoError(message: String?) = "Reading or writing failed: $message"
    override val zNotPrepared = "The import is no longer prepared."
    override val zTooManyFiles = "The package contains too many files."
    override fun zBadPath(name: String) = "Invalid path in the package: $name"
    override fun zFileTooLarge(name: String) = "The file $name is too large."
    override val zTooLargeUnpacked = "The package is too large when unpacked."
    override val zEmpty = "The package is empty or not a ZIP file."
    override val zNoContentYaml = "The file content.yaml is missing from the package."
    override fun zImageCase(rel: String, actual: String) =
        "Image “$rel” is called “$actual” in the package (upper/lower case), it is used."
    override fun zImageMissing(rel: String) = "Image “$rel” is missing from the package, a placeholder is shown."
    override fun zImageUnreadable(rel: String) = "Image “$rel” is not a readable JPEG or PNG, a placeholder is shown."
    override fun zUnusedImages(n: Int) = "$n images in the package are not used by any tile and are not imported."
    override val zNoSpace = "Not enough free storage for the import."
}
