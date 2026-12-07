package io.github.awalt1.christa.platform

import androidx.compose.ui.graphics.ImageBitmap
import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.Issue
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
    /** Ein defekter Inhalt wurde beiseitegelegt (`content.broken/`); Hinweis nur im Admin-Bereich. */
    val brokenContentKept: Boolean,
    /** Warnungen beim Laden des gespeicherten Inhalts (sollte leer sein, da nur Geprüftes gespeichert wird). */
    val warnings: List<Issue>,
    /** Erster Start: Es gab noch keinen Inhalt, der Standardinhalt wurde gerade eingespielt (ADR 0011, 0025). */
    val firstStart: Boolean = false,
)

/** Dateien im App-Speicher (ADR 0011). Lesen beim Start, Schreiben im Hintergrund. */
interface AppStorage {
    /** Lädt alles, stellt nach Abbruch wieder her und spielt beim Erststart den Standardinhalt ein. Blockierend, beim Start einmal. */
    fun load(): LoadedState

    /** Schreibt im Hintergrund; Fehler bleiben ohne Folgen für die Bedienung (ADR 0011). */
    fun saveSettings(settings: Settings)
    fun saveHistory(history: History)

    /** Speichert den Inhalt aus dem Editor atomar. Wirft bei Schreibfehlern (Meldung im Admin-Bereich). */
    suspend fun saveContent(content: Content)

    /** Ersetzt den Inhalt durch den mitgelieferten Standardinhalt in [language] (Admin-Bereich, Sprachwahl beim Erststart). */
    suspend fun restoreDefaultContent(language: Language): Content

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

    /** Ein Bild (JPEG oder PNG) wählen, z. B. ein Foto für eine Person. `null` bei Abbruch. */
    suspend fun pickImage(): ByteArray?
}

/** Zustand der Sprachausgabe (ADR 0014). */
enum class SpeechState { INITIALIZING, READY, UNAVAILABLE }

interface Speech {
    val state: kotlinx.coroutines.flow.StateFlow<SpeechState>

    /** Stimme für [language] wählen (ADR 0025). Fehlt sie, gilt die Sprachausgabe als nicht verfügbar. */
    fun setLanguage(language: Language)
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
