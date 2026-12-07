package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.ContentWriter
import io.github.awalt1.christa.content.Issue
import io.github.awalt1.christa.content.ParseResult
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
    private val prepared = HashMap<String, Content>()

    fun prepare(input: InputStream, sourceName: String): ImportPreview {
        val token = UUID.randomUUID().toString()
        val work = tmpRoot.resolve(token)
        return try {
            val raw = work.resolve("raw")
            Files.createDirectories(raw)
            extract(input, raw)
            val root = findRoot(raw)
            val yamlFile = root.resolve(DataLayout.CONTENT_YAML)
            if (Files.size(yamlFile) > ZipLimits.MAX_YAML_BYTES) throw ImportRejected(Issue(null, "content.yaml ist zu groß."))
            when (val r = ContentParser.parse(yamlFile.readText())) {
                is ParseResult.Error -> throw ImportRejected(r.error)
                is ParseResult.Ok -> {
                    val warnings = r.warnings.toMutableList()
                    val out = work.resolve("out")
                    val content = buildImages(r.content, root, out, warnings)
                    checkFreeSpace(out)
                    prepared[token] = content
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
            ImportPreview(token, sourceName, 0, 0, 0, emptyList(), Issue(null, "Die Datei ist kein lesbares ZIP-Paket."))
        } catch (e: IOException) {
            discard(token)
            ImportPreview(token, sourceName, 0, 0, 0, emptyList(), Issue(null, "Lesen oder Schreiben fehlgeschlagen: ${e.message}"))
        }
    }

    /** Übernimmt den vorbereiteten Stand atomar (ADR 0006, 0011). */
    fun commit(token: String): Content {
        val content = prepared[token] ?: throw IOException("Import ist nicht mehr vorbereitet.")
        val out = tmpRoot.resolve(token).resolve("out")
        storage.installContent(content) { rel -> out.resolve(rel).takeIf { it.isRegularFile() } }
        discard(token)
        return content
    }

    fun discard(token: String) {
        prepared.remove(token)
        runCatching { AtomicFiles.deleteRecursively(tmpRoot.resolve(token)) }
        if (prepared.isEmpty()) runCatching { Files.deleteIfExists(tmpRoot) }
    }

    /** Entpackt mit Zip-Slip-Schutz und Größengrenzen. Verbotene Pfade lehnen das ganze Paket ab. */
    private fun extract(input: InputStream, target: Path) {
        var entries = 0
        var total = 0L
        val buf = ByteArray(64 * 1024)
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val e: ZipEntry = zip.nextEntry ?: break
                if (++entries > ZipLimits.MAX_ENTRIES) throw ImportRejected(Issue(null, "Das Paket enthält zu viele Dateien."))
                val name = e.name.replace('\\', '/')
                if (name.startsWith("/") || Regex("^[A-Za-z]:").containsMatchIn(name) || name.split('/').any { it == ".." }) {
                    throw ImportRejected(Issue(null, "Unzulässiger Pfad im Paket: $name"))
                }
                if (e.isDirectory || name.endsWith("/")) continue
                val dst = target.resolve(name).normalize()
                if (!dst.startsWith(target)) throw ImportRejected(Issue(null, "Unzulässiger Pfad im Paket: $name"))
                Files.createDirectories(dst.parent)
                var size = 0L
                Files.newOutputStream(dst).use { out ->
                    while (true) {
                        val n = zip.read(buf)
                        if (n < 0) break
                        size += n
                        total += n
                        if (size > ZipLimits.MAX_ENTRY_BYTES) throw ImportRejected(Issue(null, "Die Datei $name ist zu groß."))
                        if (total > ZipLimits.MAX_TOTAL_BYTES) throw ImportRejected(Issue(null, "Das Paket ist entpackt zu groß."))
                        out.write(buf, 0, n)
                    }
                }
            }
        }
        if (entries == 0) throw ImportRejected(Issue(null, "Das Paket ist leer oder keine ZIP-Datei."))
    }

    /**
     * Ordner mit `content.yaml`: die oberste Ebene oder, falls das Paket am PC als Ordner gezippt wurde,
     * der einzige Unterordner.
     */
    private fun findRoot(raw: Path): Path {
        if (raw.resolve(DataLayout.CONTENT_YAML).isRegularFile()) return raw
        val dirs = Files.list(raw).use { s -> s.iterator().asSequence().toList() }.filter { it.isDirectory() && it.name != "__MACOSX" }
        val candidates = dirs.filter { it.resolve(DataLayout.CONTENT_YAML).isRegularFile() }
        if (candidates.size == 1) return candidates[0]
        throw ImportRejected(Issue(null, "Im Paket fehlt die Datei content.yaml."))
    }

    /**
     * Prüft die Bilder, verkleinert sie und legt sie unter neutralen Namen aus der id ab (ADR 0006).
     * Fehlende oder unlesbare Bilder sind Warnungen, die Kachel erhält den Platzhalter.
     */
    private fun buildImages(content: Content, root: Path, out: Path, warnings: MutableList<Issue>): Content {
        Files.createDirectories(out)
        val allFiles: List<String> = Files.walk(root).use { s ->
            s.iterator().asSequence().toList().filter { it.isRegularFile() }.map { root.relativize(it).toString().replace('\\', '/') }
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
                    warnings += Issue(null, "Bild „$rel“ heißt im Paket „$actual“ (Groß-/Kleinschreibung), es wird verwendet.")
                }
            }
            if (actual == null) {
                warnings += Issue(null, "Bild „$rel“ fehlt im Paket, es erscheint ein Platzhalter.")
                mapping[rel] = null
                continue
            }
            val bytes = root.resolve(actual).readBytes()
            val img = if (isJpegOrPng(bytes)) ImageCodec.downscaleForStorage(bytes, STORED_IMAGE_MAX_PX) else null
            if (img == null) {
                warnings += Issue(null, "Bild „$rel“ ist kein lesbares JPEG oder PNG, es erscheint ein Platzhalter.")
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
        if (unused > 0) warnings += Issue(null, "$unused Bilder im Paket werden von keiner Kachel verwendet und nicht übernommen.")
        return content.mapImages { mapping[it] }
    }

    private fun checkFreeSpace(out: Path) {
        val needed = Files.walk(out).use { s -> s.iterator().asSequence().toList().filter { it.isRegularFile() }.sumOf { Files.size(it) } }
        val free = runCatching { Files.getFileStore(storage.dataDir).usableSpace }.getOrDefault(Long.MAX_VALUE)
        if (free < needed + ZipLimits.FREE_SPACE_RESERVE) {
            throw ImportRejected(Issue(null, "Nicht genug freier Speicher für den Import."))
        }
    }

    /** Schreibt den aktuellen Stand als ZIP-Paket (ADR 0006). */
    fun export(content: Content, output: OutputStream, exported: String, appVersion: String) {
        ZipOutputStream(output.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(DataLayout.CONTENT_YAML))
            zip.write(ContentWriter.write(content, exported = exported, appVersion = appVersion).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for (rel in content.imagePaths().sorted()) {
                val file = storage.resolveImage(rel) ?: continue
                if (!file.exists()) continue
                zip.putNextEntry(ZipEntry(rel))
                Files.copy(file, zip)
                zip.closeEntry()
            }
        }
    }
}
