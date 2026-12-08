package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.ContentMerge
import io.github.awalt1.christa.content.ContentWriter
import io.github.awalt1.christa.content.MergeCheck
import io.github.awalt1.christa.content.PendingCodec
import io.github.awalt1.christa.content.PendingTile
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.ParseResult
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.keyboard.Learned
import io.github.awalt1.christa.keyboard.LearnedCodec
import io.github.awalt1.christa.keyboard.WordFreq
import io.github.awalt1.christa.keyboard.WordListCodec
import io.github.awalt1.christa.platform.AppStorage
import io.github.awalt1.christa.platform.LoadedState
import io.github.awalt1.christa.platform.ReloadCheckFailed
import io.github.awalt1.christa.platform.ReloadOutcome
import io.github.awalt1.christa.platform.ReloadPreview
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
    /** Ausgangsstand im Inhaltsordner: der Standard, aus dem der Stand entstanden ist (ADR 0032). */
    const val BASE_YAML = "base.yaml"
    /** Geparkte eigene Änderungen im Inhaltsordner (ADR 0032). */
    const val PENDING_YAML = "pending.yaml"
    /** Sicherung des Stands vor dem letzten Neuladen, im Inhaltsordner (ADR 0032). */
    const val PREVIOUS = "previous"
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
        if (norm.substringBefore('/') == DataLayout.PREVIOUS) return null
        val p = contentDir.resolve(norm).normalize()
        return if (p.startsWith(contentDir)) p else null
    }

    private val previousDir: Path get() = contentDir.resolve(DataLayout.PREVIOUS)

    /** Rohtext des Ausgangsstands (`base.yaml`) der aktiven Sprache, `null`, wenn er fehlt. */
    fun readBaseYaml(): String? = runCatching {
        contentDir.resolve(DataLayout.BASE_YAML).takeIf { it.isRegularFile() }?.readText()
    }.getOrNull()

    /** Geparkte Änderungen der aktiven Sprache; leer, wenn es keine gibt oder die Datei unlesbar ist. */
    fun readPending(): List<PendingTile> =
        readOrSetAside(contentDir.resolve(DataLayout.PENDING_YAML)) { PendingCodec.parse(it) ?: error("unlesbar") }.orEmpty()

    private fun parseBase(language: Language): List<Tile>? =
        readBaseYaml()?.let { (ContentParser.parse(it, language.strings) as? ParseResult.Ok)?.content?.tiles }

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
            pending = readPending(),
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

    /** Erststart oder Wiederherstellung: Standardinhalt über denselben Weg wie ein Import einspielen (ADR 0011). */
    private fun installDefaultSafely(language: Language): Content {
        val yaml = runCatching { defaultContentYaml(language) }.getOrNull()
        val content = yaml?.let { (ContentParser.parse(it, language.strings) as? ParseResult.Ok)?.content } ?: Content.EMPTY
        runCatching { installContent(content, imageSource = null, baseYaml = yaml?.takeIf { content != Content.EMPTY }) }
        return content
    }

    /**
     * Baut einen neuen Stand in `content.new/` auf und tauscht ihn atomar aus (ADR 0011).
     * [imageSource] liefert die Bilddateien zu den relativen Pfaden des Inhalts und der geparkten Änderungen.
     * [baseYaml] wird als Ausgangsstand gespeichert, [pending] als geparkte Änderungen (ADR 0032).
     * [previousFrom]: Ordner, dessen Stand als Sicherung `previous/` mitkommt (ohne dessen eigene Sicherung).
     */
    fun installContent(
        content: Content,
        imageSource: ((String) -> Path?)?,
        baseYaml: String? = null,
        pending: List<PendingTile> = emptyList(),
        previousFrom: Path? = null,
        beforeSwap: () -> Unit = {},
    ) {
        AtomicFiles.deleteRecursively(contentNew)
        Files.createDirectories(contentNew)
        if (imageSource != null) {
            for (rel in content.imagePaths() + pendingImagePaths(pending)) {
                val src = imageSource(rel) ?: continue
                val dst = contentNew.resolve(rel)
                if (dst.exists()) continue
                Files.createDirectories(dst.parent)
                Files.copy(src, dst)
            }
        }
        AtomicFiles.writeText(contentNew.resolve(DataLayout.CONTENT_YAML), ContentWriter.write(content))
        if (baseYaml != null) AtomicFiles.writeText(contentNew.resolve(DataLayout.BASE_YAML), baseYaml)
        if (pending.isNotEmpty()) AtomicFiles.writeText(contentNew.resolve(DataLayout.PENDING_YAML), PendingCodec.write(pending))
        if (previousFrom != null && previousFrom.resolve(DataLayout.CONTENT_YAML).isRegularFile()) {
            copyState(previousFrom, contentNew.resolve(DataLayout.PREVIOUS))
        }
        beforeSwap()
        AtomicFiles.swapDirectories(contentDir, contentNew, contentOld)
    }

    /** Kopiert einen Inhaltsstand ohne dessen Sicherung und ohne halb geschriebene Dateien. */
    private fun copyState(from: Path, to: Path) {
        Files.createDirectories(to)
        Files.list(from).use { s -> s.iterator().asSequence().toList() }
            .filter { it.fileName.toString() != DataLayout.PREVIOUS && !it.fileName.toString().startsWith(".") }
            .forEach { src ->
                val dst = to.resolve(src.fileName.toString())
                if (src.isDirectory()) AtomicFiles.copyDirectory(src, dst) else Files.copy(src, dst)
            }
    }

    private fun pendingImagePaths(pending: List<PendingTile>): Set<String> =
        Content(tiles = pending.map { it.tile }).imagePaths()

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
        val yaml = defaultContentYaml(language)
        val default = (ContentParser.parse(yaml, language.strings) as? ParseResult.Ok)?.content ?: Content.EMPTY
        // Personen des aktuellen Stands übernehmen (ADR 0031). Ist er unlesbar, gelten die Personen des Standards.
        val current = if (keepPeople) (readContent(language) as? ParseResult.Ok)?.content else null
        if (current == null) {
            installContent(default, imageSource = null, baseYaml = yaml)
            return@withContext default
        }
        val content = default.copy(people = current.people)
        // Fotos der Personen aus dem bisherigen Stand kopieren, bevor er ausgetauscht wird.
        installContent(content, imageSource = ::existingImage, baseYaml = yaml)
        content
    }

    private fun existingImage(rel: String): Path? = resolveImage(rel)?.takeIf { it.isRegularFile() }

    /** Ein berechnetes Neuladen, noch nicht gespeichert (ADR 0032). */
    private class Reload(val yaml: String, val content: Content, val pending: List<PendingTile>, val applied: Int, val parked: Int, val hasBase: Boolean)

    /** Berechnet das Neuladen und prüft das Ergebnis. Wirft [ReloadCheckFailed], wenn die Prüfung fehlschlägt. */
    private fun computeReload(language: Language, keepEdits: Boolean): Reload {
        val yaml = defaultContentYaml(language)
        val neu = (ContentParser.parse(yaml, language.strings) as? ParseResult.Ok)?.content
            ?: throw ReloadCheckFailed(listOf("Standardinhalt unlesbar"))
        val mine = (readContent(language) as? ParseResult.Ok)?.content
        val base = parseBase(language)
        val oldPending = if (keepEdits) readPending() else emptyList()
        // Unlesbarer eigener Stand: Personen und Kacheln des Standards (ADR 0014, 0031).
        val people = mine?.people ?: neu.people
        if (!keepEdits || mine == null || base == null) {
            // Ohne Ausgangsstand sind keine eigenen Änderungen bekannt: Der Kachelbaum wird ersetzt (ADR 0032).
            // Früher Geparktes bleibt, ids, die der Standard jetzt verwendet, werden umbenannt.
            val inUse = HashSet<String>().also { s -> neu.allTiles().forEach { s += it.id } }
            val kept = oldPending.map { it.copy(tile = ContentMerge.renameCollisions(it.tile, inUse)) }
            return Reload(yaml, Content(people, neu.tiles), kept, 0, 0, hasBase = base != null && mine != null)
        }
        val result = ContentMerge.merge(base, mine.tiles, neu.tiles, oldPending)
        val problems = MergeCheck.verify(base, mine.tiles, result, oldPending)
        if (problems.isNotEmpty()) throw ReloadCheckFailed(problems)
        return Reload(yaml, Content(people, result.tiles), result.pending, result.applied, result.parked, hasBase = true)
    }

    override suspend fun previewReload(language: Language): ReloadPreview = withContext(Dispatchers.IO) {
        val r = computeReload(language, keepEdits = true)
        ReloadPreview(hasBase = r.hasBase, applied = r.applied, parked = r.parked)
    }

    override suspend fun reloadDefaultContent(language: Language, keepEdits: Boolean): ReloadOutcome =
        withContext(Dispatchers.IO) { reloadBlocking(language, keepEdits) }

    /** [beforeSwap] dient den Abbruchtests. */
    internal fun reloadBlocking(language: Language, keepEdits: Boolean, beforeSwap: () -> Unit = {}): ReloadOutcome {
        val r = computeReload(language, keepEdits)
        // Bilder kommen aus dem bisherigen Stand; der bisherige Stand selbst wird die Sicherung.
        installContent(r.content, ::existingImage, baseYaml = r.yaml, pending = r.pending, previousFrom = contentDir, beforeSwap = beforeSwap)
        return ReloadOutcome(r.content, r.pending, r.applied, r.parked)
    }

    override suspend fun loadPending(): List<PendingTile> = withContext(Dispatchers.IO) { readPending() }

    override suspend fun loadBaseTiles(language: Language): List<Tile>? = withContext(Dispatchers.IO) { parseBase(language) }

    override suspend fun savePending(pending: List<PendingTile>) = withContext(Dispatchers.IO) {
        val file = contentDir.resolve(DataLayout.PENDING_YAML)
        if (pending.isEmpty()) Files.deleteIfExists(file) else AtomicFiles.writeText(file, PendingCodec.write(pending))
        Unit
    }

    override fun backupTime(): String? = runCatching {
        val f = previousDir.resolve(DataLayout.CONTENT_YAML)
        if (!f.isRegularFile()) return null
        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(java.time.ZoneId.systemDefault())
            .format(Files.getLastModifiedTime(f).toInstant())
    }.getOrNull()

    override suspend fun restoreBackup(language: Language): Pair<Content, List<PendingTile>>? = withContext(Dispatchers.IO) {
        val prev = previousDir
        val yaml = prev.resolve(DataLayout.CONTENT_YAML).takeIf { it.isRegularFile() }?.readText() ?: return@withContext null
        val content = (ContentParser.parse(yaml, language.strings) as? ParseResult.Ok)?.content ?: return@withContext null
        val pending = prev.resolve(DataLayout.PENDING_YAML).takeIf { it.isRegularFile() }
            ?.let { PendingCodec.parse(it.readText()) }.orEmpty()
        // Neuer Stand = Sicherung, neue Sicherung = bisheriger Stand: Ein zweiter Aufruf tauscht zurück.
        AtomicFiles.deleteRecursively(contentNew)
        copyState(prev, contentNew)
        copyState(contentDir, contentNew.resolve(DataLayout.PREVIOUS))
        AtomicFiles.swapDirectories(contentDir, contentNew, contentOld)
        content to pending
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
        // Bilder geparkter Änderungen bleiben (ADR 0032). Die Sicherung liegt in `previous/` und ist nicht betroffen.
        val used = content.imagePaths() + pendingImagePaths(readPending())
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
