package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.ContentMerge
import io.github.awalt1.christa.content.ContentWriter
import io.github.awalt1.christa.content.PendingCodec
import io.github.awalt1.christa.content.PendingTile
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.ParseResult
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.i18n.StringsDe
import io.github.awalt1.christa.platform.ImportPreview
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.readBytes
import kotlin.io.path.readText

/** Grenzen beim Entpacken, Schutz vor Dekompressionsbomben (ADR 0006). */
object ZipLimits {
    const val MAX_ENTRIES = 5_000
    const val MAX_ENTRY_BYTES = 50L * 1024 * 1024
    const val MAX_TOTAL_BYTES = 300L * 1024 * 1024
    const val MAX_YAML_BYTES = 10L * 1024 * 1024

    /** Freier Platz, der nach dem Import mindestens bleiben soll. */
    const val FREE_SPACE_RESERVE = 20L * 1024 * 1024
}

/** Abgelehnter Import mit Begründung. */
class ImportRejected(val issue: Issue) : Exception(issue.message)

/**
 * Import und Export als ZIP-Paket (ADR 0006).
 *
 * Import in zwei Schritten: [prepare] entpackt in einen temporären Ordner, prüft, verkleinert die Bilder und baut
 * den fertigen Stand auf. Erst [commit] tauscht ihn atomar gegen den bisherigen aus. Bis dahin bleibt alles beim Alten.
 */
class ZipPackages(private val storage: FileAppStorage) {
    private val tmpRoot: Path = storage.dataDir.resolve(DataLayout.IMPORT_TMP)
    /** Vorbereiteter Import: Inhalt, Ausgangsstand und geparkte Änderungen (ADR 0032). */
    private class Prepared(val content: Content, val baseYaml: String?, val pending: List<PendingTile>)

    private val prepared = HashMap<String, Prepared>()

    /** Meldungen in der Sprache von [s] (ADR 0025). */
    fun prepare(input: InputStream, sourceName: String, s: Strings = StringsDe): ImportPreview {
        val token = UUID.randomUUID().toString()
        val work = tmpRoot.resolve(token)
        return try {
            val raw = work.resolve("raw")
            Files.createDirectories(raw)
            extract(input, raw, s)
            val root = findRoot(raw, s)
            val yamlFile = root.resolve(DataLayout.CONTENT_YAML)
            if (Files.size(yamlFile) > ZipLimits.MAX_YAML_BYTES) throw ImportRejected(Issue(null, s.zYamlTooLarge))
            when (val r = ContentParser.parse(yamlFile.readText(), s)) {
                is ParseResult.Error -> throw ImportRejected(r.error)
                is ParseResult.Ok -> {
                    val warnings = r.warnings.toMutableList()
                    val out = work.resolve("out")
                    // Ausgangsstand und geparkte Änderungen sind optional (ADR 0032); Unlesbares wird weggelassen.
                    val baseYaml = readOptional(root, DataLayout.BASE_YAML)
                        ?.takeIf { ContentParser.parse(it, s) is ParseResult.Ok }
                    val pendingIn = readOptional(root, DataLayout.PENDING_YAML)?.let { PendingCodec.parse(it) }.orEmpty()
                    // Bilder des Inhalts und der geparkten Änderungen in einem Durchgang aufbereiten.
                    val combined = buildImages(r.content.copy(tiles = r.content.tiles + pendingIn.map { it.tile }), root, out, warnings, s)
                    val content = combined.copy(tiles = combined.tiles.take(r.content.tiles.size))
                    val inUse = HashSet<String>().also { ids -> content.allTiles().forEach { ids += it.id } }
                    val pending = combined.tiles.drop(r.content.tiles.size).zip(pendingIn) { t, p ->
                        PendingTile(ContentMerge.renameCollisions(t, inUse), p.origin)
                    }
                    checkFreeSpace(out, s)
                    prepared[token] = Prepared(content, baseYaml, pending)
                    ImportPreview(
                        token = token,
                        sourceName = sourceName,
                        tileCount = content.allTiles().count(),
                        peopleCount = content.people.size,
                        imageCount = content.imagePaths().size,
                        warnings = warnings,
                        error = null,
                    )
                }
            }
        } catch (e: ImportRejected) {
            discard(token)
            ImportPreview(token, sourceName, 0, 0, 0, emptyList(), e.issue)
        } catch (e: ZipException) {
            discard(token)
            ImportPreview(token, sourceName, 0, 0, 0, emptyList(), Issue(null, s.zNotZip))
        } catch (e: IOException) {
            discard(token)
            ImportPreview(token, sourceName, 0, 0, 0, emptyList(), Issue(null, s.zIoError(e.message)))
        }
    }

    /** Übernimmt den vorbereiteten Stand atomar (ADR 0006, 0011). */
    fun commit(token: String, s: Strings = StringsDe): Content {
        val p = prepared[token] ?: throw IOException(s.zNotPrepared)
        val out = tmpRoot.resolve(token).resolve("out")
        // Ein Import ersetzt den Stand ohne neue Sicherung (ADR 0006); die Sicherung vom letzten Neuladen bleibt (ADR 0032).
        storage.installContent(
            p.content,
            imageSource = { rel -> out.resolve(rel).takeIf { it.isRegularFile() } },
            baseYaml = p.baseYaml,
            pending = p.pending,
            previousFrom = storage.contentDir.resolve(DataLayout.PREVIOUS),
        )
        discard(token)
        return p.content
    }

    fun discard(token: String) {
        prepared.remove(token)
        runCatching { AtomicFiles.deleteRecursively(tmpRoot.resolve(token)) }
        if (prepared.isEmpty()) runCatching { Files.deleteIfExists(tmpRoot) }
    }

    /** Entpackt mit Zip-Slip-Schutz und Größengrenzen. Verbotene Pfade lehnen das ganze Paket ab. */
    private fun extract(input: InputStream, target: Path, s: Strings) {
        var entries = 0
        var total = 0L
        val buf = ByteArray(64 * 1024)
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val e: ZipEntry = zip.nextEntry ?: break
                if (++entries > ZipLimits.MAX_ENTRIES) throw ImportRejected(Issue(null, s.zTooManyFiles))
                val name = e.name.replace('\\', '/')
                if (name.startsWith("/") || Regex("^[A-Za-z]:").containsMatchIn(name) || name.split('/').any { it == ".." }) {
                    throw ImportRejected(Issue(null, s.zBadPath(name)))
                }
                if (e.isDirectory || name.endsWith("/")) continue
                val dst = target.resolve(name).normalize()
                if (!dst.startsWith(target)) throw ImportRejected(Issue(null, s.zBadPath(name)))
                Files.createDirectories(dst.parent)
                var size = 0L
                Files.newOutputStream(dst).use { out ->
                    while (true) {
                        val n = zip.read(buf)
                        if (n < 0) break
                        size += n
                        total += n
                        if (size > ZipLimits.MAX_ENTRY_BYTES) throw ImportRejected(Issue(null, s.zFileTooLarge(name)))
                        if (total > ZipLimits.MAX_TOTAL_BYTES) throw ImportRejected(Issue(null, s.zTooLargeUnpacked))
                        out.write(buf, 0, n)
                    }
                }
            }
        }
        if (entries == 0) throw ImportRejected(Issue(null, s.zEmpty))
    }

    /**
     * Ordner mit `content.yaml`: die oberste Ebene oder, falls das Paket am PC als Ordner gezippt wurde,
     * der einzige Unterordner.
     */
    private fun findRoot(raw: Path, s: Strings): Path {
        if (raw.resolve(DataLayout.CONTENT_YAML).isRegularFile()) return raw
        val dirs = Files.list(raw).use { st -> st.iterator().asSequence().toList() }.filter { it.isDirectory() && it.name != "__MACOSX" }
        val candidates = dirs.filter { it.resolve(DataLayout.CONTENT_YAML).isRegularFile() }
        if (candidates.size == 1) return candidates[0]
        throw ImportRejected(Issue(null, s.zNoContentYaml))
    }

    /**
     * Prüft die Bilder, verkleinert sie und legt sie unter neutralen Namen aus der id ab (ADR 0006).
     * Fehlende oder unlesbare Bilder sind Warnungen, die Kachel erhält den Platzhalter.
     */
    private fun buildImages(content: Content, root: Path, out: Path, warnings: MutableList<Issue>, s: Strings): Content {
        Files.createDirectories(out)
        val allFiles: List<String> = Files.walk(root).use { st ->
            st.iterator().asSequence().toList().filter { it.isRegularFile() }.map { root.relativize(it).toString().replace('\\', '/') }
        }
        val byLower = allFiles.groupBy { it.lowercase() }
        val exact = allFiles.toHashSet()
        val owners = content.imageOwners()
        val mapping = HashMap<String, String?>()
        val usedNames = HashSet<String>()
        for ((rel, owner) in owners) {
            // Mit der Dateiliste vergleichen, nicht mit dem Dateisystem: Windows ignoriert Groß-/Kleinschreibung, Android nicht.
            var actual: String? = if (rel in exact) rel else null
            if (actual == null) {
                val alt = byLower[rel.lowercase()]
                if (alt != null) {
                    actual = alt.first()
                    warnings += Issue(null, s.zImageCase(rel, actual))
                }
            }
            if (actual == null) {
                warnings += Issue(null, s.zImageMissing(rel))
                mapping[rel] = null
                continue
            }
            val bytes = root.resolve(actual).readBytes()
            val img = if (isJpegOrPng(bytes)) ImageCodec.downscaleForStorage(bytes, STORED_IMAGE_MAX_PX) else null
            if (img == null) {
                warnings += Issue(null, s.zImageUnreadable(rel))
                mapping[rel] = null
                continue
            }
            var name = "$owner.${img.extension}"
            var n = 2
            while (!usedNames.add(name)) name = "$owner-${n++}.${img.extension}"
            val target = "${DataLayout.IMAGES}/$name"
            val dst = out.resolve(target)
            Files.createDirectories(dst.parent)
            Files.write(dst, img.bytes)
            mapping[rel] = target
        }
        val referenced = owners.keys.map { it.lowercase() }.toSet()
        val unused = allFiles.count { it.startsWith("${DataLayout.IMAGES}/") && it.lowercase() !in referenced }
        if (unused > 0) warnings += Issue(null, s.zUnusedImages(unused))
        return content.mapImages { mapping[it] }
    }

    /** Liest eine optionale YAML-Datei des Pakets; `null`, wenn sie fehlt oder zu groß ist. */
    private fun readOptional(root: Path, name: String): String? {
        val f = root.resolve(name)
        if (!f.isRegularFile() || Files.size(f) > ZipLimits.MAX_YAML_BYTES) return null
        return runCatching { f.readText() }.getOrNull()
    }

    private fun checkFreeSpace(out: Path, s: Strings) {
        val needed = Files.walk(out).use { st -> st.iterator().asSequence().toList().filter { it.isRegularFile() }.sumOf { Files.size(it) } }
        val free = runCatching { Files.getFileStore(storage.dataDir).usableSpace }.getOrDefault(Long.MAX_VALUE)
        if (free < needed + ZipLimits.FREE_SPACE_RESERVE) {
            throw ImportRejected(Issue(null, s.zNoSpace))
        }
    }

    /**
     * Schreibt den aktuellen Stand als ZIP-Paket (ADR 0006). Dazu kommen, falls vorhanden, der Ausgangsstand und die
     * geparkten Änderungen samt Bildern (ADR 0032), nicht aber die Sicherung `previous/`.
     */
    fun export(content: Content, output: OutputStream, exported: String, appVersion: String) {
        val pending = storage.readPending()
        val baseYaml = storage.readBaseYaml()
        ZipOutputStream(output.buffered()).use { zip ->
            fun text(name: String, value: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(value.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            text(DataLayout.CONTENT_YAML, ContentWriter.write(content, exported = exported, appVersion = appVersion))
            if (baseYaml != null) text(DataLayout.BASE_YAML, baseYaml)
            if (pending.isNotEmpty()) text(DataLayout.PENDING_YAML, PendingCodec.write(pending))
            val images = content.imagePaths() + Content(tiles = pending.map { it.tile }).imagePaths()
            for (rel in images.sorted()) {
                val file = storage.resolveImage(rel) ?: continue
                if (!file.exists()) continue
                zip.putNextEntry(ZipEntry(rel))
                Files.copy(file, zip)
                zip.closeEntry()
            }
        }
    }
}
