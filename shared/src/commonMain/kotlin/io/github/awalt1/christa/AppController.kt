package io.github.awalt1.christa

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.SentencePath
import io.github.awalt1.christa.content.TapResult
import io.github.awalt1.christa.content.TileTree
import io.github.awalt1.christa.content.VisibleTile
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.platform.AppServices
import io.github.awalt1.christa.settings.History
import io.github.awalt1.christa.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

/** Bildschirme der App. Keine Navigationsbibliothek, der Zustand ist selbst die Navigation (ADR 0023). */
enum class Screen { MAIN, HISTORY, OPTIONS }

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

    fun start() {
        scope.launch {
            val s = withContext(Dispatchers.Default) { runCatching { services.storage.load() }.getOrNull() }
            if (s != null) {
                applyContent(s.content)
                settings = s.settings
                history = s.history
                brokenContentKept = s.brokenContentKept
                loadWarnings = s.warnings
                needsLanguageChoice = s.firstStart && s.settings.language == null
            }
            runCatching { services.speech.setLanguage(settings.effectiveLanguage, settings.voiceFor(settings.effectiveLanguage)) }
            loaded = true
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
            runCatching { services.storage.restoreDefaultContent(language) }.onSuccess { applyContent(it) }
            needsLanguageChoice = false
        }
    }

    /** Sprache der Bedienung und der Sprachausgabe ändern; der Inhalt bleibt unverändert (ADR 0025). */
    fun setLanguage(language: Language) {
        updateSettings(settings.copy(language = language))
        runCatching { services.speech.setLanguage(language, settings.voiceFor(language)) }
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
    }

    // ---- Auslösung ----

    /**
     * Jede Auslösung in der Alltagsansicht läuft hier durch: Sperrzeit gegen Doppelauslösung, dann Rückmeldung
     * (Aufleuchten, Klick-Ton, Vibration, ADR 0012). Liefert `false`, wenn die Berührung gesperrt war.
     */
    fun trigger(key: String, action: () -> Unit): Boolean {
        val now = TimeSource.Monotonic.markNow()
        val last = lastTrigger
        if (last != null && (now - last).inWholeMilliseconds < settings.lockMs) return false
        lastTrigger = now
        flashKey = key
        flashCounter++
        if (settings.clickSound) runCatching { services.sounds.click() }
        if (settings.vibration) runCatching { services.device.vibrate() }
        action()
        return true
    }

    // ---- Kacheln, Pfad, Satz ----

    val visibleLevel: List<VisibleTile> get() = path.visibleLevel(tree, content)

    fun tapTile(tile: VisibleTile) {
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
}
