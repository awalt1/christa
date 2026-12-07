package io.github.awalt1.christa.platform

import io.github.awalt1.christa.audio.Tones
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.storage.CrashLog
import io.github.awalt1.christa.storage.DefaultContent
import io.github.awalt1.christa.storage.FileAppStorage
import io.github.awalt1.christa.storage.JvmContentExchange
import io.github.awalt1.christa.storage.JvmImageLoader
import io.github.awalt1.christa.storage.PickedFile
import io.github.awalt1.christa.storage.PlatformFileDialogs
import io.github.awalt1.christa.storage.SaveTarget
import io.github.awalt1.christa.storage.ZipPackages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.swing.SwingUtilities
import kotlin.coroutines.resume

/** Plattformdienste der Desktop-Variante (zum Entwickeln am PC, ADR 0003). */
object DesktopServices {
    /** Datenordner: `christa.dataDir` (System-Property) oder der Benutzer-Datenordner. */
    fun dataDir(): Path {
        System.getProperty("christa.dataDir")?.let { return Paths.get(it) }
        val appData = System.getenv("APPDATA")
        return if (appData != null) Paths.get(appData, "christa") else Paths.get(System.getProperty("user.home"), ".local", "share", "christa")
    }

    fun create(appVersion: String): AppServices {
        val dir = dataDir()
        Files.createDirectories(dir)
        CrashLog.install(dir.resolve(io.github.awalt1.christa.storage.DataLayout.CRASH_LOG)) { /* Desktop: kein Neustart */ }
        val storage = FileAppStorage(dir, defaultContentYaml = { DefaultContent.yaml(it) })
        return AppServices(
            storage = storage,
            exchange = JvmContentExchange(ZipPackages(storage), DesktopFileDialogs, appVersion),
            speech = DesktopSpeech(),
            sounds = DesktopSounds(),
            images = JvmImageLoader(storage),
            device = object : Device {
                override fun vibrate() {}
                override fun now(): String = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString()
            },
            appVersion = appVersion,
        )
    }
}

/** Sprachausgabe am Desktop: unter Windows die eingebaute Sprachausgabe (SAPI) über PowerShell, sonst keine. */
class DesktopSpeech : Speech {
    private val windows = System.getProperty("os.name").lowercase().contains("win")
    private val _state = MutableStateFlow(if (windows) SpeechState.READY else SpeechState.UNAVAILABLE)
    override val state: StateFlow<SpeechState> = _state
    private var current: Process? = null

    @Volatile
    private var language: Language = Language.DEFAULT

    override fun setLanguage(language: Language, voice: String?) {
        this.language = language
    }

    override fun speak(text: String, rate: Float) {
        if (!windows) return
        stop()
        val sapiRate = ((rate - 1f) * 10).toInt().coerceIn(-10, 10)
        val script = "[Console]::InputEncoding=[Text.Encoding]::UTF8;" +
            "Add-Type -AssemblyName System.Speech;" +
            "\$s=New-Object System.Speech.Synthesis.SpeechSynthesizer;" +
            "\$v=\$s.GetInstalledVoices()|?{\$_.VoiceInfo.Culture.Name -like '${language.code}*'}|select -First 1;" +
            "if(\$v){\$s.SelectVoice(\$v.VoiceInfo.Name)};" +
            "\$s.Rate=$sapiRate;\$s.Speak([Console]::In.ReadToEnd())"
        try {
            val p = ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-Command", script)
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
            p.outputStream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
            current = p
        } catch (_: Exception) {
            _state.value = SpeechState.UNAVAILABLE
        }
    }

    override fun stop() {
        current?.destroy()
        current = null
    }
}

/** Töne am Desktop über javax.sound. Die Systemlautstärke wird am Desktop nicht verändert. */
class DesktopSounds : Sounds {
    private val format = AudioFormat(Tones.SAMPLE_RATE.toFloat(), 16, 1, true, false)
    private val _emergency = MutableStateFlow(false)
    override val emergencyActive: StateFlow<Boolean> = _emergency
    private var alarmClip: Clip? = null

    private fun clip(samples: ShortArray): Clip? = runCatching {
        AudioSystem.getClip().also { it.open(format, Tones.toBytes(samples), 0, samples.size * 2) }
    }.getOrNull()

    private fun playOnce(samples: ShortArray) {
        val c = clip(samples) ?: return
        c.addLineListener { e -> if (e.type == javax.sound.sampled.LineEvent.Type.STOP) c.close() }
        c.start()
    }

    override fun click() = playOnce(Tones.click)
    override fun bell() = playOnce(Tones.gong)

    override fun startEmergency() {
        stopEmergency()
        alarmClip = clip(Tones.alarm)?.also { it.loop(Clip.LOOP_CONTINUOUSLY) }
        _emergency.value = true
    }

    override fun stopEmergency() {
        alarmClip?.let { it.stop(); it.close() }
        alarmClip = null
        _emergency.value = false
    }
}

/** Dateiauswahl am Desktop mit dem System-Dialog. */
object DesktopFileDialogs : PlatformFileDialogs {
    private suspend fun dialog(title: String, mode: Int, file: String?, filter: (String) -> Boolean): File? =
        suspendCancellableCoroutine { cont ->
            SwingUtilities.invokeLater {
                val d = FileDialog(null as Frame?, title, mode)
                if (file != null) d.file = file
                d.setFilenameFilter { _, name -> filter(name.lowercase()) }
                d.isVisible = true
                val chosen = if (d.file != null) File(d.directory, d.file) else null
                cont.resume(chosen)
            }
        }

    override suspend fun openZip(): PickedFile? =
        dialog("Paket importieren", FileDialog.LOAD, "*.zip") { it.endsWith(".zip") }?.let { f -> PickedFile(f.name) { f.inputStream() } }

    override suspend fun createZip(suggestedName: String): SaveTarget? =
        dialog("Paket exportieren", FileDialog.SAVE, suggestedName) { it.endsWith(".zip") }?.let { f0 ->
            val f = if (f0.name.lowercase().endsWith(".zip")) f0 else File(f0.parentFile, f0.name + ".zip")
            SaveTarget(f.name) { f.outputStream() }
        }

    override suspend fun openImage(): PickedFile? =
        dialog("Bild wählen", FileDialog.LOAD, null) { it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") }
            ?.let { f -> PickedFile(f.name) { f.inputStream() } }
}
