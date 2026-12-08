package io.github.awalt1.christa.platform

import androidx.compose.ui.graphics.ImageBitmap
import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.PendingTile
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.settings.History
import io.github.awalt1.christa.settings.Settings

/** Alles, was die App von der Plattform braucht. Android und Desktop liefern je eine Umsetzung. */
class AppServices(
    val storage: AppStorage,
    val exchange: ContentExchange,
    val speech: Speech,
    val sounds: Sounds,
    val images: ImageLoader,
    val device: Device,
    val appVersion: String,
    /** Update über GitHub Releases, nur auf Android (ADR 0010). */
    val updater: io.github.awalt1.christa.update.Updater? = null,
)

/** Stand beim Start (ADR 0011, 0014). */
data class LoadedState(
    val content: Content,
    val settings: Settings,
    val history: History,
    /** Gelerntes der Tastatur (ADR 0028). */
    val learned: io.github.awalt1.christa.keyboard.Learned = io.github.awalt1.christa.keyboard.Learned(),
    /** Ein defekter Inhalt wurde beiseitegelegt (`content.broken/`); Hinweis nur im Admin-Bereich. */
    val brokenContentKept: Boolean,
    /** Warnungen beim Laden des gespeicherten Inhalts (sollte leer sein, da nur Geprüftes gespeichert wird). */
    val warnings: List<Issue>,
    /** Erster Start: Es gab noch keinen Inhalt, der Standardinhalt wurde gerade eingespielt (ADR 0011, 0025). */
    val firstStart: Boolean = false,
    /** Geparkte eigene Änderungen der aktuellen Sprache (ADR 0032). */
    val pending: List<PendingTile> = emptyList(),
)

/**
 * Vorschau auf „Standardinhalt neu laden“ (ADR 0032). [hasBase] `false`: Der Ausgangsstand fehlt, eigene Änderungen
 * sind nicht bekannt und der Kachelbaum wird vollständig ersetzt.
 */
data class ReloadPreview(val hasBase: Boolean, val applied: Int, val parked: Int)

/** Ergebnis von „Standardinhalt neu laden“ (ADR 0032). */
data class ReloadOutcome(val content: Content, val pending: List<PendingTile>, val applied: Int, val parked: Int)

/** Das Ergebnis des Abgleichs hat die Prüfung nicht bestanden; es wurde nichts geändert (ADR 0032). */
class ReloadCheckFailed(val problems: List<String>) : Exception(problems.joinToString("; "))

/** Dateien im App-Speicher (ADR 0011). Lesen beim Start, Schreiben im Hintergrund. */
interface AppStorage {
    /** Lädt alles, stellt nach Abbruch wieder her und spielt beim Erststart den Standardinhalt ein. Blockierend, beim Start einmal. */
    fun load(): LoadedState

    /** Schreibt im Hintergrund; Fehler bleiben ohne Folgen für die Bedienung (ADR 0011). */
    fun saveSettings(settings: Settings)
    fun saveHistory(history: History)
    fun saveLearned(learned: io.github.awalt1.christa.keyboard.Learned)

    /** Häufigkeitsliste für die Wortvorschläge (ADR 0028); leer, wenn sie fehlt. Blockierend, im Hintergrund aufrufen. */
    fun loadWordList(language: Language): List<io.github.awalt1.christa.keyboard.WordFreq>

    /** Speichert den Inhalt aus dem Editor atomar. Wirft bei Schreibfehlern (Meldung im Admin-Bereich). */
    suspend fun saveContent(content: Content)

    /**
     * Ersetzt den Inhalt durch den mitgelieferten Standardinhalt in [language] (Admin-Bereich, Sprachwahl beim Erststart).
     * Mit [keepPeople] bleiben die Personen des aktuellen Stands samt Fotos erhalten, nur die Kacheln werden ersetzt
     * (ADR 0031).
     */
    suspend fun restoreDefaultContent(language: Language, keepPeople: Boolean = false): Content

    /** Was „Standardinhalt neu laden“ mit den eigenen Änderungen machen würde, ohne etwas zu ändern (ADR 0032). */
    suspend fun previewReload(language: Language): ReloadPreview

    /**
     * Lädt den mitgelieferten Standard der aktuellen Sprache neu (ADR 0032). Mit [keepEdits] werden die eigenen
     * Änderungen übertragen, sonst wird der Kachelbaum ersetzt und Geparktes verworfen. Personen bleiben (ADR 0031).
     * Der bisherige Stand wird als Sicherung abgelegt. Wirft [ReloadCheckFailed], wenn das Ergebnis die Prüfung nicht
     * besteht; dann bleibt alles, wie es war.
     */
    suspend fun reloadDefaultContent(language: Language, keepEdits: Boolean): ReloadOutcome

    /** Kacheln des Ausgangsstands (`base.yaml`) für die Kennzeichen im Editor; `null`, wenn er fehlt. */
    suspend fun loadBaseTiles(language: Language): List<Tile>?

    /** Geparkte Änderungen des aktiven Stands (ADR 0032). */
    suspend fun loadPending(): List<PendingTile>

    /** Speichert die geparkten Änderungen atomar (ADR 0032). */
    suspend fun savePending(pending: List<PendingTile>)

    /** Zeitpunkt der Sicherung vor dem letzten Neuladen als lesbarer Text, `null`, wenn es keine gibt (ADR 0032). */
    fun backupTime(): String?

    /**
     * Tauscht die Sicherung gegen den aktuellen Stand (ADR 0032). Ein zweiter Aufruf macht das wieder rückgängig.
     * `null`, wenn es keine lesbare Sicherung gibt.
     */
    suspend fun restoreBackup(language: Language): Pair<Content, List<PendingTile>>?

    /**
     * Wechselt den Inhaltsstand von [from] zu [to] (ADR 0030): Der aktuelle Stand wird für [from] beiseitegelegt,
     * der gespeicherte Stand von [to] wird geladen, gibt es noch keinen, der Standardinhalt von [to].
     */
    suspend fun switchContentLanguage(from: Language, to: Language): Content

    /** Neues Bild für eine Kachel oder Person übernehmen (verkleinert); liefert den relativen Pfad in `images/`. */
    suspend fun importImage(bytes: ByteArray, baseName: String): String?

    /** Bilder entfernen, auf die der Inhalt nicht mehr verweist (erst nach erfolgreichem Speichern, ADR 0011). */
    suspend fun cleanupImages(content: Content)

    fun crashLog(): String
    fun clearCrashLog()
}

/** Vorschau eines Imports, bevor er bestätigt wird (ADR 0006). */
data class ImportPreview(
    val token: String,
    val sourceName: String,
    val tileCount: Int,
    val peopleCount: Int,
    val imageCount: Int,
    val warnings: List<Issue>,
    /** Gesetzt, wenn der Import abgelehnt wird. */
    val error: Issue?,
)

/** Austausch als ZIP-Paket (ADR 0006). Die Dateiauswahl gehört der Plattform. */
interface ContentExchange {
    /** Datei wählen, entpacken, prüfen; Meldungen in der Sprache von [s]. `null`, wenn die Auswahl abgebrochen wurde. */
    suspend fun pickAndPrepareImport(s: Strings): ImportPreview?

    /** Übernimmt den geprüften Stand atomar und liefert den neuen Inhalt. */
    suspend fun commitImport(preview: ImportPreview, s: Strings): Content

    suspend fun discardImport(preview: ImportPreview)

    /** Datei wählen und den aktuellen Stand exportieren. Liefert den Dateinamen oder `null` bei Abbruch. */
    suspend fun pickAndExport(content: Content): String?

    /** Datei wählen und das Gelernte der Tastatur (`learned.yaml`) als ZIP exportieren (ADR 0028). */
    suspend fun pickAndExportLearned(learnedYaml: String): String?

    /** Ein Bild (JPEG oder PNG) wählen, z. B. ein Foto für eine Person. `null` bei Abbruch. */
    suspend fun pickImage(): ByteArray?
}

/**
 * Eine wählbare Stimme: Engine (Paketname, z. B. Google oder SherpaTTS) und Stimme dieser Engine.
 * [voice] `null` heißt Standardstimme der Engine, für Engines, die keine einzelnen Stimmen melden.
 * [number] zählt die Stimmen je Engine ab 1 für die Anzeige.
 */
data class VoiceOption(val engine: String, val engineLabel: String, val voice: String?, val number: Int) {
    /** Gespeicherte Form in `settings.yaml`: `engine:stimme`, Paketnamen enthalten keinen Doppelpunkt. */
    val key: String get() = "$engine:${voice.orEmpty()}"

    companion object {
        /** Zerlegt einen [key] in Engine und Stimme; `null` bei leerem oder ungültigem Wert. */
        fun parse(key: String?): Pair<String, String?>? {
            val k = key?.trim().orEmpty()
            val i = k.indexOf(':')
            if (i <= 0) return null
            return k.substring(0, i) to k.substring(i + 1).ifEmpty { null }
        }
    }
}

/** Ergebnis der Stimmensuche; [searching], solange noch Engines abgefragt werden. */
data class VoiceList(val searching: Boolean = false, val options: List<VoiceOption> = emptyList())

/** Zustand der Sprachausgabe (ADR 0014). */
enum class SpeechState { INITIALIZING, READY, UNAVAILABLE }

interface Speech {
    val state: kotlinx.coroutines.flow.StateFlow<SpeechState>

    /**
     * Sprache [language] (ADR 0025) und Stimme [voice] einstellen. [voice] ist ein [VoiceOption.key];
     * `null` heißt Standard des Systems. Ist die Engine oder Stimme nicht mehr installiert, gilt ebenfalls der
     * Standard. Fehlt die Sprache ganz, gilt die Sprachausgabe als nicht verfügbar.
     */
    fun setLanguage(language: Language, voice: String? = null)

    /** Offline nutzbare Stimmen aller installierten Engines für die eingestellte Sprache. */
    val voiceList: kotlinx.coroutines.flow.StateFlow<VoiceList> get() = NO_VOICES

    /** Sucht die Stimmen neu, z. B. wenn die Optionen geöffnet werden oder eine Engine installiert wurde. */
    fun refreshVoices() {}

    companion object {
        private val NO_VOICES: kotlinx.coroutines.flow.StateFlow<VoiceList> =
            kotlinx.coroutines.flow.MutableStateFlow(VoiceList())
    }
    fun speak(text: String, rate: Float)
    fun stop()

    /** Ob [openSettings] die Einstellungen der Sprachausgabe des Systems öffnen kann. */
    val canOpenSettings: Boolean get() = false

    /** Öffnet die Systemeinstellungen für Engine und Stimme. Danach wird die Sprachausgabe neu verbunden. */
    fun openSettings() {}
}

/** Töne: Klick, Klingel, Notfallsignal (ADR 0012). */
interface Sounds {
    fun click()
    fun bell()

    /** Startet das Notfallsignal mit angehobener Lautstärke. */
    fun startEmergency()
    fun stopEmergency()
    val emergencyActive: kotlinx.coroutines.flow.StateFlow<Boolean>
}

/** Lädt Kachelbilder und Emoji-Grafiken in Zielgröße; `null` heißt Platzhalter (ADR 0014). */
interface ImageLoader {
    suspend fun loadContentImage(path: String, maxPx: Int): ImageBitmap?
    suspend fun loadEmoji(emoji: String, maxPx: Int): ImageBitmap?

    /** Nach Import oder Editor: gespeicherte Bilder neu laden (Dateinamen können wiederverwendet werden). */
    fun clearContentImages()

    /** Alle wählbaren Emojis mit Suchbegriffen (ADR 0007, 0008, 0025). */
    suspend fun emojiCatalog(): List<EmojiEntry>
}

/** Ein Emoji der Auswahl: Text, OpenMoji-Gruppe und Suchbegriffe je Sprache (Unicode CLDR), klein geschrieben. */
data class EmojiEntry(val emoji: String, val group: String, val keywordsDe: String, val keywordsEn: String) {
    fun keywords(language: Language): String = when (language) {
        Language.DE -> keywordsDe
        Language.EN -> keywordsEn.ifEmpty { keywordsDe }
    }
}

interface Device {
    fun vibrate()

    /** Aktuelle Zeit als ISO-8601-Text (für den Verlauf). */
    fun now(): String
}
