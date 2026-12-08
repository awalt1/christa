package io.github.awalt1.christa.platform

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import io.github.awalt1.christa.audio.Tones
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.storage.AtomicFiles
import io.github.awalt1.christa.storage.CrashLog
import io.github.awalt1.christa.storage.DataLayout
import io.github.awalt1.christa.storage.DefaultContent
import io.github.awalt1.christa.storage.FileAppStorage
import io.github.awalt1.christa.storage.JvmContentExchange
import io.github.awalt1.christa.storage.JvmImageLoader
import io.github.awalt1.christa.storage.PickedFile
import io.github.awalt1.christa.storage.PlatformFileDialogs
import io.github.awalt1.christa.storage.SaveTarget
import io.github.awalt1.christa.storage.ZipPackages
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.system.exitProcess

/**
 * Plattformdienste für Android. Wird in `onCreate` der Activity erzeugt, weil die Dateiauswahl
 * dort angemeldet werden muss. [selfUpdate] `false` für die Store-Variante ohne Update über GitHub (ADR 0034).
 */
class AndroidServices(activity: ComponentActivity, selfUpdate: Boolean = true) {
    private val ctx: Context = activity.applicationContext
    private val dataDir = ctx.filesDir.toPath()
    private val storage = FileAppStorage(dataDir, defaultContentYaml = { DefaultContent.yaml(it) })
    private val speech = AndroidSpeech(ctx)
    private val sounds = AndroidSounds(ctx, File(ctx.filesDir, VOLUME_RESTORE))
    private val dialogs = AndroidFileDialogs(activity)

    val services: AppServices = AppServices(
        storage = storage,
        exchange = JvmContentExchange(ZipPackages(storage), dialogs, appVersion(ctx)),
        speech = speech,
        sounds = sounds,
        images = JvmImageLoader(storage),
        device = AndroidDevice(ctx),
        appVersion = appVersion(ctx),
        updater = if (selfUpdate) AndroidUpdater(ctx) else null,
    )

    fun onResume() = speech.onResume()

    fun shutdown() {
        sounds.stopEmergency()
        speech.shutdown()
    }

    companion object {
        /** Ursprüngliche Lautstärke während des Notfallsignals (ADR 0014, Abschnitt 7). */
        const val VOLUME_RESTORE = "volume.restore"

        fun appVersion(ctx: Context): String = runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        }.getOrNull() ?: "?"

        /**
         * Absturz: Eintrag ins Protokoll, dann die App neu starten (ADR 0014). Der Start geschieht aus dem noch
         * sichtbaren Prozess heraus, danach endet der alte Prozess.
         */
        fun installCrashHandler(ctx: Context) {
            val app = ctx.applicationContext
            CrashLog.install(File(app.filesDir, DataLayout.CRASH_LOG).toPath()) {
                runCatching {
                    val intent = app.packageManager.getLaunchIntentForPackage(app.packageName)
                    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    if (intent != null) app.startActivity(intent)
                }
                android.os.Process.killProcess(android.os.Process.myPid())
                exitProcess(10)
            }
        }
    }
}

/**
 * Android-TextToSpeech mit der Stimme der eingestellten Sprache (ADR 0025).
 * Initialisierung asynchron, Kacheln sind sofort bedienbar (ADR 0014).
 *
 * Die Stimme kann aus allen installierten Engines gewählt werden (z. B. Google). Gespeichert wird
 * `engine:stimme` ([VoiceOption.key]); die App verbindet sich dann gezielt mit dieser Engine, unabhängig von der
 * Systemeinstellung. Ist die Engine nicht mehr installiert, nimmt Android die Standard-Engine.
 */
class AndroidSpeech(private val ctx: Context) : Speech {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _state = MutableStateFlow(SpeechState.INITIALIZING)
    override val state: StateFlow<SpeechState> = _state
    private val _voiceList = MutableStateFlow(VoiceList())
    override val voiceList: StateFlow<VoiceList> = _voiceList
    private var tts: TextToSpeech? = null

    @Volatile
    private var ready = false

    @Volatile
    private var language: Language = Language.DEFAULT

    /** Gewählte Stimme als [VoiceOption.key], `null` = Standard des Systems. */
    @Volatile
    private var voiceKey: String? = null

    /** Engine der gewählten Stimme, `null` = Standard-Engine des Systems. */
    private var chosenEngine: String? = null

    /**
     * Rückfallkette (ADR 0014): erst die gewählte Engine, dann die Standard-Engine des Systems, zuletzt Google.
     * Scheitert eine Stufe (Start, Sprache oder Sprechen), wird die nächste verbunden. `null` = Systemstandard.
     */
    private var chain: List<String?> = listOf(null)
    private var step = 0

    /** Text, der während des Verbindens angefordert wurde; wird gesprochen, sobald die Stimme bereit ist. */
    private var pending: Pair<String, Float>? = null

    /** Nach dem Besuch der Systemeinstellungen beim nächsten Fortsetzen neu verbinden. */
    private var reconnectOnResume = false

    @Volatile
    private var connection = 0

    private var search: Job? = null

    init {
        connect()
    }

    /** Verbindet mit der Engine der gewählten Stimme, ohne Wahl mit der Standard-Engine des Systems. */
    private fun connect() {
        chosenEngine = VoiceOption.parse(voiceKey)?.first
        chain = listOf(chosenEngine, null, GOOGLE_TTS).distinct()
        step = 0
        connectStep()
    }

    /** Verbindet die aktuelle Stufe der Rückfallkette. */
    private fun connectStep() {
        runCatching { tts?.shutdown() }
        tts = null
        ready = false
        _state.value = SpeechState.INITIALIZING
        val generation = ++connection
        tts = runCatching {
            TextToSpeech(ctx, { status ->
                // Eine ältere Verbindung, die inzwischen ersetzt wurde, meldet sich nicht mehr.
                if (generation != connection) return@TextToSpeech
                if (status != TextToSpeech.SUCCESS) {
                    fallBack()
                    return@TextToSpeech
                }
                ready = true
                applyLanguage()
            }, chain[step])
        }.getOrNull()
        if (tts == null) {
            fallBack()
            return
        }
        // Meldet sich die Engine nicht rechtzeitig, ebenfalls zur nächsten Stufe.
        scope.launch {
            delay(PROBE_TIMEOUT_MS)
            if (generation == connection && !ready) fallBack()
        }
    }

    /** Nächste Stufe der Rückfallkette; erst wenn keine mehr bleibt, gilt die Sprachausgabe als ausgefallen. */
    private fun fallBack() {
        if (step + 1 < chain.size) {
            step++
            connectStep()
        } else {
            ready = false
            _state.value = SpeechState.UNAVAILABLE
        }
    }

    override val canOpenSettings: Boolean get() = true

    /** Erst direkt die Sprachausgabe-Einstellungen, falls das Gerät sie so nicht anbietet, die allgemeinen. */
    override fun openSettings() {
        val opened = listOf(TTS_SETTINGS, android.provider.Settings.ACTION_SETTINGS).any { action ->
            runCatching { ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
        }
        if (opened) reconnectOnResume = true
    }

    /**
     * Aufruf aus `onResume` der Activity. Nach den Systemeinstellungen neu verbinden, denn dort kann die
     * Standard-Engine oder deren Stimme gewechselt worden sein. Die Stimmenliste frischt die Oberfläche auf.
     */
    fun onResume() {
        if (!reconnectOnResume) return
        reconnectOnResume = false
        connect()
    }

    override fun setLanguage(language: Language, voice: String?) {
        val engineChanged = VoiceOption.parse(voice)?.first != chosenEngine
        this.language = language
        this.voiceKey = voice
        if (engineChanged) connect() else if (ready) applyLanguage()
    }

    /**
     * Erste verfügbare Sprachvariante, z. B. für Englisch erst britisch, dann amerikanisch. Danach die gewählte
     * Stimme, falls diese Engine sie offline anbietet; sonst bleibt die Standardstimme der Engine.
     */
    private fun applyLanguage() {
        val t = tts ?: return
        val locale = localeCandidates(language).firstOrNull { locale ->
            val r = runCatching { t.setLanguage(locale) }.getOrNull()
            r != null && r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
        }
        if (locale == null) {
            // Diese Engine kann die Sprache nicht: nächste Stufe der Rückfallkette.
            fallBack()
            return
        }
        // Die gewählte Stimme gilt nur auf ihrer eigenen Engine, auf einer Rückfallstufe die Standardstimme.
        val name = VoiceOption.parse(voiceKey)?.second
        if (name != null && step == 0) {
            offlineVoices(t, locale).firstOrNull { it.name == name }?.let { v -> runCatching { t.voice = v } }
        }
        _state.value = SpeechState.READY
        pending?.let { (text, rate) ->
            pending = null
            speak(text, rate)
        }
    }

    /**
     * Fragt jede installierte Engine nach ihren offline nutzbaren Stimmen für die eingestellte Sprache. Dafür wird
     * jede Engine kurz verbunden und wieder getrennt; die laufende Sprachausgabe bleibt davon unberührt.
     */
    override fun refreshVoices() {
        search?.cancel()
        search = scope.launch {
            _voiceList.value = _voiceList.value.copy(searching = true)
            val engines = runCatching { tts?.engines }.getOrNull().orEmpty()
            val locales = localeCandidates(language)
            val found = mutableListOf<VoiceOption>()
            for (engine in engines) {
                val probe = probe(engine.name) ?: continue
                try {
                    val locale = locales.firstOrNull {
                        (runCatching { probe.isLanguageAvailable(it) }.getOrNull() ?: -1) >= TextToSpeech.LANG_AVAILABLE
                    } ?: continue
                    val voices = offlineVoices(probe, locale)
                    val label = engine.label?.toString()?.ifBlank { null } ?: engine.name
                    if (voices.isEmpty()) {
                        // Engine meldet keine einzelnen Stimmen: eine Wahl für ihre Standardstimme.
                        found += VoiceOption(engine.name, label, null, 1)
                    } else {
                        voices.forEachIndexed { i, v -> found += VoiceOption(engine.name, label, v.name, i + 1) }
                    }
                } finally {
                    runCatching { probe.shutdown() }
                }
            }
            _voiceList.value = VoiceList(searching = false, options = found)
        }
    }

    /** Verbindet kurz mit [engine]; `null`, wenn sie nicht rechtzeitig bereit ist. */
    private suspend fun probe(engine: String): TextToSpeech? {
        val done = CompletableDeferred<Boolean>()
        val t = runCatching {
            TextToSpeech(ctx, { done.complete(it == TextToSpeech.SUCCESS) }, engine)
        }.getOrNull() ?: return null
        val ok = withTimeoutOrNull(PROBE_TIMEOUT_MS) { done.await() } == true
        if (!ok) {
            runCatching { t.shutdown() }
            return null
        }
        return t
    }

    private fun localeCandidates(language: Language): List<Locale> = when (language) {
        Language.DE -> listOf(Locale.GERMANY, Locale.GERMAN)
        Language.EN -> listOf(Locale.UK, Locale.US, Locale.ENGLISH)
    }

    /** Installierte Stimmen der Sprachvariante, die ohne Netz sprechen, nach Kennung sortiert (feste Reihenfolge). */
    private fun offlineVoices(t: TextToSpeech, locale: Locale): List<Voice> = runCatching {
        t.voices.orEmpty()
            .filter { v ->
                matches(v.locale, locale) &&
                    !v.isNetworkConnectionRequired &&
                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in v.features.orEmpty()
            }
            .sortedBy { it.name }
    }.getOrDefault(emptyList())

    /** Gleiche Sprache und, falls angegeben, gleiches Land; über ISO-3-Codes, weil Engines beide Formen melden. */
    private fun matches(voice: Locale, wanted: Locale): Boolean {
        fun lang(l: Locale) = runCatching { l.isO3Language }.getOrNull() ?: l.language
        fun country(l: Locale) = runCatching { l.isO3Country }.getOrNull() ?: l.country
        if (lang(voice) != lang(wanted)) return false
        return wanted.country.isEmpty() || voice.country.isEmpty() || country(voice) == country(wanted)
    }

    override fun speak(text: String, rate: Float) {
        if (_state.value == SpeechState.INITIALIZING) {
            pending = text to rate
            return
        }
        val t = tts ?: return
        if (_state.value != SpeechState.READY) return
        val ok = runCatching {
            t.setSpeechRate(rate)
            t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "christa-${System.nanoTime()}") != TextToSpeech.ERROR
        }.getOrDefault(false)
        if (!ok) {
            // Diese Engine versagt beim Sprechen: Satz merken und mit der nächsten Stufe nachholen.
            pending = text to rate
            fallBack()
        }
    }

    override fun stop() {
        pending = null
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        scope.cancel()
        runCatching { tts?.shutdown() }
        tts = null
    }

    private companion object {
        /** Systemeinstellungen der Sprachausgabe (keine öffentliche Konstante im SDK). */
        const val TTS_SETTINGS = "com.android.settings.TTS_SETTINGS"

        /** Höchstens so lange auf eine Engine warten; neuronale Stimmen laden beim Start ihr Modell. */
        const val PROBE_TIMEOUT_MS = 15_000L

        /** Letzte Stufe der Rückfallkette, auf zertifizierten Geräten in der Regel vorinstalliert. */
        const val GOOGLE_TTS = "com.google.android.tts"
    }
}

/**
 * Töne auf Android. Klick und Klingel spielen mit der eingestellten Medienlautstärke, die App ändert sie nicht.
 * Das Notfallsignal läuft über den Alarm-Kanal, dessen Lautstärke kurz auf das Maximum gehoben und danach sicher
 * zurückgesetzt wird, auch nach einem Absturz (ADR 0012, 0014).
 */
class AndroidSounds(ctx: Context, private val restoreFile: File) : Sounds {
    private val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val _emergency = MutableStateFlow(false)
    override val emergencyActive: StateFlow<Boolean> = _emergency
    private var alarmTrack: AudioTrack? = null
    private val clickTrack by lazy { track(Tones.click, AudioAttributes.USAGE_ASSISTANCE_SONIFICATION) }

    init {
        restoreVolumeIfNeeded()
    }

    private fun track(samples: ShortArray, usage: Int, loop: Boolean = false): AudioTrack? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(Tones.SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val t = AudioTrack(attrs, format, samples.size * 2, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
        t.write(samples, 0, samples.size)
        if (loop) t.setLoopPoints(0, samples.size, -1)
        t
    }.getOrNull()

    override fun click() {
        runCatching {
            clickTrack?.let {
                it.stop()
                it.reloadStaticData()
                it.play()
            }
        }
    }

    override fun bell() {
        val t = track(Tones.gong, AudioAttributes.USAGE_MEDIA) ?: return
        runCatching {
            t.setNotificationMarkerPosition(Tones.gong.size - 1)
            t.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(track: AudioTrack) {
                    runCatching { track.release() }
                }

                override fun onPeriodicNotification(track: AudioTrack) {}
            })
            t.play()
        }
    }

    override fun startEmergency() {
        stopEmergency()
        try {
            val original = audio.getStreamVolume(AudioManager.STREAM_ALARM)
            // Erst die ursprüngliche Lautstärke sichern, dann anheben (ADR 0014).
            AtomicFiles.writeText(restoreFile.toPath(), original.toString())
            audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        } catch (_: Exception) {
            // Ohne Anheben weiter: Das Signal ist wichtiger als die Lautstärke.
        }
        alarmTrack = track(Tones.alarm, AudioAttributes.USAGE_ALARM, loop = true)?.also { runCatching { it.play() } }
        _emergency.value = true
    }

    override fun stopEmergency() {
        try {
            alarmTrack?.let {
                runCatching { it.stop() }
                runCatching { it.release() }
            }
            alarmTrack = null
        } finally {
            restoreVolumeIfNeeded()
            _emergency.value = false
        }
    }

    private fun restoreVolumeIfNeeded() {
        if (!restoreFile.exists()) return
        runCatching {
            val v = restoreFile.readText().trim().toInt()
            audio.setStreamVolume(AudioManager.STREAM_ALARM, v, 0)
        }
        runCatching { restoreFile.delete() }
    }
}

class AndroidDevice(ctx: Context) : Device {
    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= 31) {
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }.getOrNull()?.takeIf { it.hasVibrator() }

    override fun vibrate() {
        runCatching { vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)) }
    }

    override fun now(): String = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString()
}

/** Dateiauswahl über den System-Dialog (Storage Access Framework, ADR 0006). */
class AndroidFileDialogs(activity: ComponentActivity) : PlatformFileDialogs {
    private val resolver = activity.applicationContext.contentResolver
    private var pendingOpen: CompletableDeferred<Uri?>? = null
    private var pendingCreate: CompletableDeferred<Uri?>? = null

    private val openLauncher = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { pendingOpen?.complete(it) }
    private val createLauncher = activity.registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { pendingCreate?.complete(it) }

    private suspend fun open(types: Array<String>): Uri? {
        val d = CompletableDeferred<Uri?>()
        pendingOpen = d
        openLauncher.launch(types)
        return d.await()
    }

    private fun name(uri: Uri): String = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment ?: "Datei"

    override suspend fun openZip(): PickedFile? {
        val uri = open(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) ?: return null
        return PickedFile(name(uri)) { resolver.openInputStream(uri) ?: throw java.io.IOException("Datei nicht lesbar") }
    }

    override suspend fun createZip(suggestedName: String): SaveTarget? {
        val d = CompletableDeferred<Uri?>()
        pendingCreate = d
        createLauncher.launch(suggestedName)
        val uri = d.await() ?: return null
        return SaveTarget(name(uri)) { resolver.openOutputStream(uri, "wt") ?: throw java.io.IOException("Datei nicht beschreibbar") }
    }

    override suspend fun openImage(): PickedFile? {
        val uri = open(arrayOf("image/jpeg", "image/png")) ?: return null
        return PickedFile(name(uri)) { resolver.openInputStream(uri) ?: throw java.io.IOException("Bild nicht lesbar") }
    }
}
