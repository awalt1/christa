package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.ContentWriter
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.ParseResult
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.keyboard.Learned
import io.github.awalt1.christa.keyboard.LearnedCodec
import io.github.awalt1.christa.keyboard.WordFreq
import io.github.awalt1.christa.keyboard.WordListCodec
import io.github.awalt1.christa.platform.AppStorage
import io.github.awalt1.christa.platform.LoadedState
import io.github.awalt1.christa.settings.History
import io.github.awalt1.christa.settings.HistoryCodec
import io.github.awalt1.christa.settings.Settings
import io.github.awalt1.christa.settings.SettingsCodec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes
import kotlin.io.path.readText

/** Feste Namen im Datenordner (ADR 0011, 0014, 0022). */
object DataLayout {
    const val CONTENT = "content"
    const val CONTENT_NEW = "content.new"
    const val CONTENT_OLD = "content.old"
    const val CONTENT_BROKEN = "content.broken"
    /** Beiseitegelegter Stand einer nicht aktiven Sprache: `content.<code>` (ADR 0030). */
    const val CONTENT_LANG_PREFIX = "content."
    const val CONTENT_YAML = "content.yaml"
    const val IMAGES = "images"
    const val SETTINGS = "settings.yaml"
    const val HISTORY = "history.yaml"
    const val LEARNED = "learned.yaml"
    const val CRASH_LOG = "crash.log"
    const val IMPORT_TMP = "import.tmp"
    const val BROKEN_SUFFIX = ".broken"
}

/**
 * Dateien im privaten App-Speicher (ADR 0011). Gemeinsam für Android und Desktop.
 *
 * @param dataDir Datenordner der Plattform (Android `filesDir`, Desktop Benutzerordner).
 * @param defaultContentYaml liefert den mitgelieferten Standardinhalt je Sprache (ADR 0011, 0025).
 */
class FileAppStorage(
    val dataDir: Path,
    private val defaultContentYaml: (Language) -> String,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1)),
) : AppStorage {
    val contentDir: Path = dataDir.resolve(DataLayout.CONTENT)
    private val contentNew = dataDir.resolve(DataLayout.CONTENT_NEW)
    private val contentOld = dataDir.resolve(DataLayout.CONTENT_OLD)
    private val contentBroken = dataDir.resolve(DataLayout.CONTENT_BROKEN)
    private val settingsFile = dataDir.resolve(DataLayout.SETTINGS)
    private val historyFile = dataDir.resolve(DataLayout.HISTORY)
    private val learnedFile = dataDir.resolve(DataLayout.LEARNED)
    val crashLogFile: Path = dataDir.resolve(DataLayout.CRASH_LOG)

    /** Pfad eines Bilds aus dem Inhalt, nur innerhalb von `content/` (Schutz vor manipulierten Pfaden). */
    fun resolveImage(relative: String): Path? {
        val norm = ContentParser.normalizeImagePath(relative) ?: return null
        val p = contentDir.resolve(norm).normalize()
        return if (p.startsWith(contentDir)) p else null
    }

    override fun load(): LoadedState {
        Files.createDirectories(dataDir)
        runCatching { AtomicFiles.recover(contentDir, contentNew, contentOld) }
        runCatching { AtomicFiles.deleteRecursively(dataDir.resolve(DataLayout.IMPORT_TMP)) }

        // Einstellungen zuerst: Ihre Sprache bestimmt, welcher Standardinhalt eingespielt wird (ADR 0025).
        val settings = readOrSetAside(settingsFile, SettingsCodec::parse) ?: Settings()
        val language = settings.effectiveLanguage
        var warnings: List<Issue> = emptyList()
        // Abbruch mitten im Sprachwechsel: Der Stand der eingestellten Sprache liegt noch beiseite (ADR 0030).
        if (!contentDir.exists() && stash(language).isDirectory()) runCatching { AtomicFiles.move(stash(language), contentDir) }
        val firstStart = !contentDir.exists()
        val content: Content = if (firstStart) {
            installDefaultSafely(language)
        } else {
            when (val r = readContent(language)) {
                is ParseResult.Ok -> r.content.also { warnings = r.warnings }
                else -> {
                    // Unlesbarer Stand: beiseitelegen und neu beginnen (ADR 0014).
                    runCatching {
                        AtomicFiles.deleteRecursively(contentBroken)
                        AtomicFiles.move(contentDir, contentBroken)
                    }
                    installDefaultSafely(language)
                }
            }
        }
        val history = readOrSetAside(historyFile, HistoryCodec::parse) ?: History()
        val learned = readOrSetAside(learnedFile, LearnedCodec::parse) ?: Learned()
        return LoadedState(
            content = content,
            settings = settings,
            history = history,
            learned = learned,
            brokenContentKept = contentBroken.exists(),
            warnings = warnings,
            firstStart = firstStart,
        )
    }

    private fun readContent(language: Language): ParseResult? = try {
        val file = contentDir.resolve(DataLayout.CONTENT_YAML)
        if (!file.isRegularFile()) null else ContentParser.parse(file.readText(), language.strings)
    } catch (_: Exception) {
        null
    }

    /** Liest eine Datei; ist sie unlesbar, wird sie in `<name>.broken` umbenannt (ADR 0014). */
    private fun <T> readOrSetAside(file: Path, parse: (String) -> T): T? {
        if (!file.exists()) return null
        return try {
            parse(file.readText())
        } catch (_: Exception) {
            runCatching { AtomicFiles.move(file, file.resolveSibling(file.fileName.toString() + DataLayout.BROKEN_SUFFIX)) }
            null
        }
    }

    private fun parseDefault(language: Language): Content =
        (ContentParser.parse(defaultContentYaml(language), language.strings) as? ParseResult.Ok)?.content ?: Content.EMPTY

    /** Erststart oder Wiederherstellung: Standardinhalt über denselben Weg wie ein Import einspielen (ADR 0011). */
    private fun installDefaultSafely(language: Language): Content {
        val content = runCatching { parseDefault(language) }.getOrDefault(Content.EMPTY)
        runCatching { installContent(content, imageSource = null) }
        return content
    }

    /**
     * Baut einen neuen Stand in `content.new/` auf und tauscht ihn atomar aus (ADR 0011).
     * [imageSource] liefert die Bilddateien zu den relativen Pfaden des Inhalts.
     */
    fun installContent(content: Content, imageSource: ((String) -> Path?)?) {
        AtomicFiles.deleteRecursively(contentNew)
        Files.createDirectories(contentNew)
        if (imageSource != null) {
            for (rel in content.imagePaths()) {
                val src = imageSource(rel) ?: continue
                val dst = contentNew.resolve(rel)
                Files.createDirectories(dst.parent)
                Files.copy(src, dst)
            }
        }
        AtomicFiles.writeText(contentNew.resolve(DataLayout.CONTENT_YAML), ContentWriter.write(content))
        AtomicFiles.swapDirectories(contentDir, contentNew, contentOld)
    }

    override fun saveSettings(settings: Settings) {
        scope.launch { runCatching { AtomicFiles.writeText(settingsFile, SettingsCodec.write(settings)) } }
    }

    override fun saveHistory(history: History) {
        scope.launch { runCatching { AtomicFiles.writeText(historyFile, HistoryCodec.write(history)) } }
    }

    override fun saveLearned(learned: Learned) {
        scope.launch { runCatching { AtomicFiles.writeText(learnedFile, LearnedCodec.write(learned)) } }
    }

    override fun loadWordList(language: Language): List<WordFreq> = runCatching {
        WordListResource.text(language)?.let { WordListCodec.parse(it) }
    }.getOrNull().orEmpty()

    override suspend fun saveContent(content: Content) = withContext(Dispatchers.IO) {
        Files.createDirectories(contentDir)
        AtomicFiles.writeText(contentDir.resolve(DataLayout.CONTENT_YAML), ContentWriter.write(content))
    }

    override suspend fun restoreDefaultContent(language: Language, keepPeople: Boolean): Content = withContext(Dispatchers.IO) {
        val default = parseDefault(language)
        // Personen des aktuellen Stands übernehmen (ADR 0031). Ist er unlesbar, gelten die Personen des Standards.
        val current = if (keepPeople) (readContent(language) as? ParseResult.Ok)?.content else null
        if (current == null) {
            installContent(default, imageSource = null)
            return@withContext default
        }
        val content = default.copy(people = current.people)
        // Fotos der Personen aus dem bisherigen Stand kopieren, bevor er ausgetauscht wird.
        installContent(content, imageSource = { rel -> resolveImage(rel)?.takeIf { it.isRegularFile() } })
        content
    }

    private fun stash(language: Language): Path = dataDir.resolve(DataLayout.CONTENT_LANG_PREFIX + language.code)

    override suspend fun switchContentLanguage(from: Language, to: Language): Content = withContext(Dispatchers.IO) {
        if (from == to) return@withContext readContent(to).let { (it as? ParseResult.Ok)?.content ?: Content.EMPTY }
        // Aktuellen Stand für `from` beiseitelegen (ein älterer Stand dort ist überholt).
        if (contentDir.exists()) {
            AtomicFiles.deleteRecursively(stash(from))
            AtomicFiles.move(contentDir, stash(from))
        }
        val saved = stash(to)
        if (saved.isDirectory()) {
            AtomicFiles.move(saved, contentDir)
            (readContent(to) as? ParseResult.Ok)?.let { return@withContext it.content }
            // Unlesbar: beiseitelegen und mit Standardinhalt beginnen (ADR 0014).
            runCatching {
                AtomicFiles.deleteRecursively(contentBroken)
                AtomicFiles.move(contentDir, contentBroken)
            }
        }
        installDefaultSafely(to)
    }

    override suspend fun importImage(bytes: ByteArray, baseName: String): String? = withContext(Dispatchers.IO) {
        val img = ImageCodec.downscaleForStorage(bytes, STORED_IMAGE_MAX_PX) ?: return@withContext null
        val dir = contentDir.resolve(DataLayout.IMAGES)
        Files.createDirectories(dir)
        val safe = baseName.lowercase().replace(Regex("[^a-z0-9-]"), "-").trim('-').ifEmpty { "bild" }
        var name = "$safe.${img.extension}"
        var n = 2
        while (dir.resolve(name).exists()) name = "$safe-${n++}.${img.extension}"
        AtomicFiles.write(dir.resolve(name), img.bytes)
        "${DataLayout.IMAGES}/$name"
    }

    override suspend fun cleanupImages(content: Content) = withContext(Dispatchers.IO) {
        val dir = contentDir.resolve(DataLayout.IMAGES)
        if (!dir.isDirectory()) return@withContext
        val used = content.imagePaths()
        Files.walk(dir).use { s -> s.iterator().asSequence().toList() }
            .filter { it.isRegularFile() }
            .forEach { f ->
                val rel = contentDir.relativize(f).toString().replace('\\', '/')
                if (rel !in used) runCatching { Files.delete(f) }
            }
    }

    override fun crashLog(): String = runCatching { crashLogFile.readText() }.getOrDefault("")

    override fun clearCrashLog() {
        runCatching { Files.deleteIfExists(crashLogFile) }
    }

    fun readImageBytes(relative: String): ByteArray? = resolveImage(relative)?.takeIf { it.isRegularFile() }?.let {
        runCatching { it.readBytes() }.getOrNull()
    }
}
