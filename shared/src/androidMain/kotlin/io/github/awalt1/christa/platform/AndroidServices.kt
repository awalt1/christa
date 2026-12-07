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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.system.exitProcess

/**
 * Plattformdienste für Android. Wird in `onCreate` der Activity erzeugt, weil die Dateiauswahl
 * dort angemeldet werden muss.
 */
class AndroidServices(activity: ComponentActivity) {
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
        updater = AndroidUpdater(ctx),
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
 */
class AndroidSpeech(private val ctx: Context) : Speech {
    private val _state = MutableStateFlow(SpeechState.INITIALIZING)
    override val state: StateFlow<SpeechState> = _state
    private var tts: TextToSpeech? = null

    @Volatile
    private var ready = false

    @Volatile
    private var language: Language = Language.DEFAULT

    /** Nach dem Besuch der Systemeinstellungen beim nächsten Fortsetzen neu verbinden. */
    private var reconnectOnResume = false

    @Volatile
    private var connection = 0

    init {
        connect()
    }

    /** Verbindet mit der aktuellen Standard-Engine des Systems. */
    private fun connect() {
        ready = false
        _state.value = SpeechState.INITIALIZING
        val generation = ++connection
        tts = runCatching {
            TextToSpeech(ctx) { status ->
                // Eine ältere Verbindung, die inzwischen ersetzt wurde, meldet sich nicht mehr.
                if (generation != connection) return@TextToSpeech
                if (status != TextToSpeech.SUCCESS) {
                    _state.value = SpeechState.UNAVAILABLE
                    return@TextToSpeech
                }
                ready = true
                applyLanguage()
            }
        }.getOrElse {
            _state.value = SpeechState.UNAVAILABLE
            null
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
     * Aufruf aus `onResume` der Activity. Wurde in den Einstellungen Engine oder Stimme gewechselt, gilt das erst
     * für eine neue Verbindung, deshalb wird die alte geschlossen und neu verbunden.
     */
    fun onResume() {
        if (!reconnectOnResume) return
        reconnectOnResume = false
        runCatching { tts?.shutdown() }
        tts = null
        connect()
    }

    override fun setLanguage(language: Language) {
        this.language = language
        if (ready) applyLanguage()
    }

    /** Erste verfügbare Stimme der Sprache, z. B. für Englisch erst britisch, dann amerikanisch. */
    private fun applyLanguage() {
        val t = tts ?: return
        val candidates = when (language) {
            Language.DE -> listOf(Locale.GERMANY, Locale.GERMAN)
            Language.EN -> listOf(Locale.UK, Locale.US, Locale.ENGLISH)
        }
        val ok = candidates.any { locale ->
            val r = runCatching { t.setLanguage(locale) }.getOrNull()
            r != null && r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
        }
        _state.value = if (ok) SpeechState.READY else SpeechState.UNAVAILABLE
    }

    override fun speak(text: String, rate: Float) {
        val t = tts ?: return
        if (_state.value != SpeechState.READY) return
        runCatching {
            t.setSpeechRate(rate)
            val r = t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "christa-${System.nanoTime()}")
            if (r == TextToSpeech.ERROR) _state.value = SpeechState.UNAVAILABLE
        }.onFailure { _state.value = SpeechState.UNAVAILABLE }
    }

    override fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching { tts?.shutdown() }
        tts = null
    }

    private companion object {
        /** Systemeinstellungen der Sprachausgabe (keine öffentliche Konstante im SDK). */
        const val TTS_SETTINGS = "com.android.settings.TTS_SETTINGS"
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
