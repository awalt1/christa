package io.github.awalt1.christa

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentEdit
import io.github.awalt1.christa.content.ContentMerge
import io.github.awalt1.christa.content.PendingTile
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.SentencePath
import io.github.awalt1.christa.content.TapResult
import io.github.awalt1.christa.content.TileTree
import io.github.awalt1.christa.content.VisibleTile
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.keyboard.FreeText
import io.github.awalt1.christa.keyboard.KeyboardLayout
import io.github.awalt1.christa.keyboard.Learned
import io.github.awalt1.christa.keyboard.LearnedCodec
import io.github.awalt1.christa.keyboard.WordFreq
import io.github.awalt1.christa.keyboard.WordPredictor
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.Placeholders
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.platform.AppServices
import io.github.awalt1.christa.platform.ReloadOutcome
import io.github.awalt1.christa.platform.ReloadPreview
import io.github.awalt1.christa.settings.History
import io.github.awalt1.christa.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

/** Bildschirme der App. Keine Navigationsbibliothek, der Zustand ist selbst die Navigation (ADR 0023). */
enum class Screen { MAIN, HISTORY, OPTIONS, KEYBOARD }

/**
 * Zustand und Abläufe der App. Gemeinsam für Android und Desktop, ohne Bezug zur Darstellung.
 * Die Alltagsansicht zeigt nie Dialoge oder Fehlermeldungen (Leitprinzip, ADR 0014).
 */
class AppController(val services: AppServices, private val scope: CoroutineScope) {
    var loaded by mutableStateOf(false)
        private set
    var content by mutableStateOf(Content.EMPTY)
        private set
    var tree by mutableStateOf(TileTree(Content.EMPTY))
        private set
    var settings by mutableStateOf(Settings())
        private set
    var history by mutableStateOf(History())
        private set
    var path by mutableStateOf(SentencePath())
        private set
    var page by mutableStateOf(0)
        private set

    /** Zuletzt gesprochener Satz; bleibt in der Kopfleiste sichtbar, auch wenn die Sprachausgabe ausfällt (ADR 0014). */
    var lastSentence by mutableStateOf<String?>(null)
        private set
    var screen by mutableStateOf(Screen.MAIN)
        private set
    var brokenContentKept by mutableStateOf(false)

    /** Geparkte eigene Änderungen der aktuellen Sprache, Einsortieren im Admin-Bereich (ADR 0032). */
    var pending by mutableStateOf<List<PendingTile>>(emptyList())

    /** Zählt hoch, wenn der Inhalt als Ganzes ersetzt wurde (Ausgangsstand für die Kennzeichen neu lesen, ADR 0032). */
    var baseGeneration by mutableStateOf(0)
        private set
    var loadWarnings by mutableStateOf<List<Issue>>(emptyList())
        private set

    /** Erster Start ohne gewählte Sprache: Die Sprachwahl wird gezeigt, bevor es losgeht (ADR 0025). */
    var needsLanguageChoice by mutableStateOf(false)
        private set

    /** Texte der eingestellten Sprache (ADR 0025). */
    val strings: Strings get() = settings.effectiveLanguage.strings

    /** Kennung des zuletzt ausgelösten Elements, für das Aufleuchten (ADR 0012). */
    var flashKey by mutableStateOf<String?>(null)
        private set
    var flashCounter by mutableStateOf(0)
        private set

    private var lastTrigger: TimeSource.Monotonic.ValueTimeMark? = null

    // ---- Tastatur (ADR 0028) ----

    /** Text der Tastatur. Bleibt beim Verlassen als Entwurf erhalten, bis er gesprochen oder gelöscht wird. */
    var freeText by mutableStateOf(FreeText())
        private set

    /** Umlaut-Taste gedrückt: Die nächste Taste a, o, u oder s schreibt ä, ö, ü oder ß. */
    var umlaut by mutableStateOf(false)
        private set
    var learned by mutableStateOf(Learned())
        private set
    var predictor by mutableStateOf(WordPredictor.EMPTY)
        private set

    /** Pfad, von dem aus die Tastatur geöffnet wurde (für das Gelernte und für „Zurück“). */
    private var keyboardOrigin = SentencePath()
    private var lastTextChange: TimeSource.Monotonic.ValueTimeMark? = null
    private val wordLists = HashMap<Language, List<WordFreq>>()

    fun start() {
        scope.launch {
            val s = withContext(Dispatchers.Default) { runCatching { services.storage.load() }.getOrNull() }
            if (s != null) {
                applyContent(s.content)
                settings = s.settings
                history = s.history
                learned = s.learned
                brokenContentKept = s.brokenContentKept
                pending = s.pending
                loadWarnings = s.warnings
                needsLanguageChoice = s.firstStart && s.settings.language == null
            }
            runCatching { services.speech.setLanguage(settings.effectiveLanguage, settings.voiceFor(settings.effectiveLanguage)) }
            loaded = true
            rebuildPredictor()
        }
    }

    /** Baut die Wortvorschläge neu (Inhalt, Sprache oder Gelerntes geändert), im Hintergrund. */
    private fun rebuildPredictor() {
        val language = settings.effectiveLanguage
        val c = content
        val l = learned
        scope.launch {
            val p = withContext(Dispatchers.Default) {
                runCatching {
                    val base = wordLists.getOrPut(language) { services.storage.loadWordList(language) }
                    WordPredictor.build(base, c, l)
                }.getOrNull()
            }
            if (p != null) predictor = p
        }
    }

    /**
     * Sprachwahl beim ersten Start: Sprache speichern und, falls nötig, den Standardinhalt dieser Sprache einspielen.
     * Eingespielt wurde beim Laden der Standardinhalt der Vorgabesprache, es gibt noch keine eigenen Inhalte (ADR 0025).
     */
    fun chooseInitialLanguage(language: Language) {
        val installed = settings.effectiveLanguage
        setLanguage(language)
        if (language == installed) {
            needsLanguageChoice = false
            return
        }
        scope.launch {
            runCatching { services.storage.restoreDefaultContent(language) }.onSuccess { applyContent(it); pending = emptyList(); baseGeneration++ }
            needsLanguageChoice = false
        }
    }

    /**
     * Sprachwechsel in den Optionen (ADR 0030): Jede Sprache hat ihren eigenen gespeicherten Inhaltsstand.
     * Zuerst wird der Stand getauscht, erst dann die Einstellung gespeichert; schlägt der Tausch fehl, bleibt alles wie es war.
     */
    suspend fun switchLanguage(language: Language) {
        val from = settings.effectiveLanguage
        if (language == from) return
        val c = services.storage.switchContentLanguage(from, language)
        setLanguage(language)
        applyContent(c)
        pending = runCatching { services.storage.loadPending() }.getOrDefault(emptyList())
        baseGeneration++
    }

    /** Sprache der Bedienung und der Sprachausgabe ändern; der Inhalt bleibt unverändert (ADR 0025). */
    fun setLanguage(language: Language) {
        val changed = language != settings.effectiveLanguage
        updateSettings(settings.copy(language = language))
        runCatching { services.speech.setLanguage(language, settings.voiceFor(language)) }
        if (changed && loaded) rebuildPredictor()
    }

    /**
     * Stimme für die eingestellte Sprache wählen (VoiceOption.key, 
ull = Standard des Systems), speichern
     * und mit dem Probesatz vorsprechen. Wechselt die Engine, wird der Satz gesprochen, sobald sie bereit ist.
     */
    fun chooseVoice(key: String?) {
        val language = settings.effectiveLanguage
        updateSettings(settings.withVoice(language, key))
        runCatching { services.speech.setLanguage(language, key) }
        speak(strings.speechTestSentence)
    }

    private fun applyContent(c: Content) {
        if (loaded) runCatching { services.images.clearContentImages() }
        content = c
        tree = TileTree(c)
        path = SentencePath()
        page = 0
        if (loaded) rebuildPredictor()
    }

    // ---- Auslösung ----

    /**
     * Jede Auslösung in der Alltagsansicht läuft hier durch: Sperrzeit gegen Doppelauslösung, dann Rückmeldung
     * (Aufleuchten, Klick-Ton, Vibration, ADR 0012). Liefert `false`, wenn die Berührung gesperrt war.
     */
    fun trigger(key: String, lockMs: Int = settings.lockMs, action: () -> Unit): Boolean {
        val now = TimeSource.Monotonic.markNow()
        val last = lastTrigger
        if (last != null && (now - last).inWholeMilliseconds < lockMs) return false
        lastTrigger = now
        flashKey = key
        flashCounter++
        if (settings.clickSound) runCatching { services.sounds.click() }
        if (settings.vibration) runCatching { services.device.vibrate() }
        action()
        return true
    }

    // ---- Kacheln, Pfad, Satz ----

    /** Sichtbare Kacheln der Ebene, am Ende die Kachel „anderes…“, falls eingeschaltet (ADR 0028). */
    val visibleLevel: List<VisibleTile>
        get() {
            val tiles = path.visibleLevel(tree, content)
            if (!settings.otherTile) return tiles
            // In der Farbe des Themas, wie die übrigen Kacheln der Ebene.
            val color = path.steps.lastOrNull { it.tile.color != null }?.tile?.color
            val other = Tile(id = OTHER_KEY, label = strings.otherTile, motif = Motif(emoji = "⌨️"), color = color)
            return tiles + VisibleTile(other, path.person, OTHER_KEY, TileTree.withEllipsis(strings.otherTile), other.motif, opensLevel = false)
        }

    fun tapTile(tile: VisibleTile) {
        if (tile.key == OTHER_KEY) {
            openKeyboard()
            return
        }
        when (val r = path.tap(tile)) {
            is TapResult.Opened -> {
                path = r.path
                page = 0
                if (settings.partialSteps && r.speak != null) speak(r.speak)
            }
            is TapResult.Completed -> speakSentence(r.sentence)
        }
    }

    /** Spricht einen vollständigen Satz, merkt ihn im Verlauf und kehrt zur Startseite zurück (ADR 0012). */
    fun speakSentence(sentence: String, addToHistory: Boolean = true) {
        speak(sentence)
        lastSentence = sentence
        if (addToHistory) {
            history = history.add(sentence, services.device.now())
            services.storage.saveHistory(history)
        }
        path = SentencePath()
        page = 0
    }

    private fun speak(text: String) {
        runCatching { services.speech.speak(text, settings.speechRate) }
    }

    fun back() {
        path = path.back()
        page = 0
    }

    fun home() {
        leaveKeyboard()
        path = SentencePath()
        page = 0
        screen = Screen.MAIN
    }

    /** „Nochmal sagen“: den zuletzt gesprochenen vollständigen Satz erneut sprechen (ADR 0012). */
    fun repeat() {
        val s = lastSentence ?: history.last ?: return
        lastSentence = s
        speak(s)
    }

    fun pageUp() {
        if (page > 0) page--
    }

    fun pageDown(pageCount: Int) {
        if (page < pageCount - 1) page++
    }

    /** Hält die Seite im gültigen Bereich, wenn sich die Zahl der Seiten ändert (z. B. andere Kachelgröße). */
    fun clampPage(pageCount: Int) {
        if (page > pageCount - 1) page = (pageCount - 1).coerceAtLeast(0)
    }

    // ---- Panel ----

    fun yes() = speakSentence(strings.spokenYes, addToHistory = false)
    fun no() = speakSentence(strings.spokenNo, addToHistory = false)

    fun bell() {
        runCatching { services.sounds.bell() }
    }

    /** Notfall: lautes Signal und fester Satz; erneutes Antippen beendet das Signal (ADR 0012). */
    fun toggleEmergency() {
        if (services.sounds.emergencyActive.value) {
            runCatching { services.sounds.stopEmergency() }
        } else {
            val sentence = settings.effectiveEmergencySentence
            speak(sentence)
            lastSentence = sentence
            runCatching { services.sounds.startEmergency() }
        }
    }

    fun openHistory() {
        leaveKeyboard()
        screen = Screen.HISTORY
    }

    fun closeHistory() {
        screen = Screen.MAIN
    }

    fun speakFromHistory(text: String) {
        screen = Screen.MAIN
        speakSentence(text)
    }

    // ---- Optionen ----

    fun openOptions() {
        screen = Screen.OPTIONS
    }

    fun closeOptions() {
        home()
    }

    fun updateSettings(s: Settings) {
        settings = s
        services.storage.saveSettings(s)
    }

    fun clearLearned() {
        learned = Learned()
        services.storage.saveLearned(learned)
        rebuildPredictor()
    }

    /** Exportiert das Gelernte als ZIP (ADR 0028). Liefert den Dateinamen oder `null` bei Abbruch. */
    suspend fun exportLearned(): String? = services.exchange.pickAndExportLearned(LearnedCodec.write(learned))

    // ---- Tastatur (ADR 0028) ----

    val keyboardLayout: KeyboardLayout get() = strings.keyboardLayout

    /** Vorschläge für das angefangene oder nächste Wort. */
    val suggestions: List<String>
        get() = if (freeText.spoken) predictor.suggest("", "") else predictor.suggest(freeText.prev, freeText.partial)

    /**
     * Öffnet die Tastatur. Ein Entwurf bleibt stehen; sonst beginnt der Text mit dem bisherigen Pfadsatz,
     * auf der Startseite leer (ADR 0028).
     */
    fun openKeyboard() {
        keyboardOrigin = path
        if (freeText.isBlank || freeText.spoken) setText(FreeText.start(path.prefix()))
        umlaut = false
        screen = Screen.KEYBOARD
    }

    /** „Zurück“ auf der Tastatur: zur Ebene, von der aus sie geöffnet wurde. */
    fun closeKeyboard() {
        leaveKeyboard()
        screen = Screen.MAIN
    }

    /** Ein gesprochener Text ist erledigt, ein ungesprochener bleibt als Entwurf. */
    private fun leaveKeyboard() {
        if (screen != Screen.KEYBOARD) return
        if (freeText.spoken) freeText = FreeText()
        umlaut = false
    }

    private fun setText(t: FreeText) {
        if (t != freeText) lastTextChange = TimeSource.Monotonic.markNow()
        freeText = t
    }

    fun typeLetter(ch: Char) {
        val c = if (umlaut) KeyboardLayout.UMLAUTS[ch] ?: ch else ch
        umlaut = false
        setText(freeText.type(c))
    }

    fun toggleUmlaut() {
        umlaut = !umlaut
    }

    fun typeSpace() {
        umlaut = false
        setText(freeText.space(predictor.caser))
    }

    fun typeQuestion() {
        umlaut = false
        setText(freeText.question(predictor.caser))
    }

    fun deleteChar() {
        umlaut = false
        setText(freeText.deleteChar())
    }

    fun deleteWord() {
        umlaut = false
        setText(freeText.deleteWord())
    }

    /**
     * Übernimmt einen Vorschlag. Kurz nach einer Änderung des Texts ist das gesperrt, damit kein gerade nachgerutschter
     * Vorschlag ausgelöst wird (ADR 0028).
     */
    fun takeSuggestion(word: String): Boolean {
        val last = lastTextChange
        if (last != null && last.elapsedNow().inWholeMilliseconds < SUGGESTION_LOCK_MS) return false
        umlaut = false
        setText(freeText.applySuggestion(word))
        return true
    }

    val suggestionsLocked: Boolean
        get() = lastTextChange?.let { it.elapsedNow().inWholeMilliseconds < SUGGESTION_LOCK_MS } ?: false

    /** Spricht den Text, merkt ihn im Verlauf und im Gelernten. Die Tastatur bleibt mit dem Text offen. */
    fun speakFreeText() {
        umlaut = false
        if (freeText.spoken) {
            freeText.text.takeIf { it.isNotBlank() }?.let { speak(it); lastSentence = it }
            return
        }
        val sentence = freeText.sentence(predictor.caser) ?: return
        speak(sentence)
        lastSentence = sentence
        val now = services.device.now()
        history = history.add(sentence, now)
        services.storage.saveHistory(history)
        val steps = keyboardOrigin.steps
        learned = learned.record(
            sentence,
            path = steps.map { it.key },
            pathLabels = steps.map { Placeholders.fill(it.tile.label, it.person) },
            time = now,
        )
        services.storage.saveLearned(learned)
        setText(FreeText(sentence, spoken = true))
        rebuildPredictor()
    }

    fun clearHistory() {
        history = History()
        lastSentence = null
        services.storage.saveHistory(history)
    }

    /** Übernimmt einen neuen Inhalt (nach Import, Wiederherstellen oder Editor). */
    fun replaceContent(c: Content) {
        applyContent(c)
    }

    /** Speichert einen im Admin-Bereich geänderten Inhalt. Wirft bei Schreibfehlern, damit der Editor sie meldet. */
    suspend fun saveContent(c: Content) {
        services.storage.saveContent(c)
        applyContent(c)
        runCatching { services.storage.cleanupImages(c) }
    }

    // ---- Standard neu laden und geparkte Änderungen (ADR 0032) ----

    /** Nach einem Import: geparkte Änderungen des neuen Stands lesen. */
    suspend fun reloadPending() {
        pending = runCatching { services.storage.loadPending() }.getOrDefault(emptyList())
        baseGeneration++
    }

    suspend fun previewReload(): ReloadPreview = services.storage.previewReload(settings.effectiveLanguage)

    /** Standard neu laden, mit oder ohne die eigenen Änderungen. Wirft, wenn nichts geändert wurde. */
    suspend fun reloadDefault(keepEdits: Boolean): ReloadOutcome {
        val r = services.storage.reloadDefaultContent(settings.effectiveLanguage, keepEdits)
        applyContent(r.content)
        pending = r.pending
        baseGeneration++
        return r
    }

    fun backupTime(): String? = runCatching { services.storage.backupTime() }.getOrNull()

    /** Stand vor dem letzten Neuladen zurückholen; `false`, wenn es keine lesbare Sicherung gibt. */
    suspend fun restoreBackup(): Boolean {
        val (c, p) = services.storage.restoreBackup(settings.effectiveLanguage) ?: return false
        applyContent(c)
        pending = p
        baseGeneration++
        return true
    }

    /**
     * Sortiert eine geparkte Änderung in die Ebene unter [path] ein (am Ende). Zuerst wird der Inhalt gespeichert, dann
     * der Eintrag entfernt: Bricht es dazwischen ab, steht die Kachel doppelt da, verloren geht nichts.
     */
    suspend fun placePending(entry: PendingTile, path: List<String>) {
        val level = ContentEdit.level(content, path) ?: return
        val inUse = HashSet<String>()
        content.allTiles().forEach { inUse += it.id }
        val tile = ContentMerge.renameCollisions(entry.tile, inUse)
        saveContent(ContentEdit.replaceLevel(content, path, level + tile))
        val rest = pending.filter { it !== entry }
        services.storage.savePending(rest)
        pending = rest
    }

    /** Verwirft eine geparkte Änderung endgültig. */
    suspend fun discardPending(entry: PendingTile) {
        val rest = pending.filter { it !== entry }
        services.storage.savePending(rest)
        pending = rest
        runCatching { services.storage.cleanupImages(content) }
    }

    companion object {
        /** Kennung der Kachel „anderes…“; Kachel-ids aus der YAML beginnen nie mit „_“ (ADR 0017). */
        const val OTHER_KEY = "__other"

        /** Sperre der Vorschläge nach einer Änderung des Texts, im Prototyp zu prüfen (ADR 0028). */
        const val SUGGESTION_LOCK_MS = 400L
    }
}
