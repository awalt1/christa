package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.platform.ContentExchange
import io.github.awalt1.christa.platform.ImportPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

/** Gewählte Datei zum Lesen. */
class PickedFile(val name: String, val open: () -> InputStream)

/** Gewähltes Ziel zum Schreiben. */
class SaveTarget(val name: String, val open: () -> OutputStream)

/** Dateiauswahl der Plattform (Android: System-Dialog, Desktop: Dateiauswahl). `null` heißt abgebrochen. */
interface PlatformFileDialogs {
    suspend fun openZip(): PickedFile?
    suspend fun createZip(suggestedName: String): SaveTarget?
    suspend fun openImage(): PickedFile?
}

class JvmContentExchange(
    private val packages: ZipPackages,
    private val dialogs: PlatformFileDialogs,
    private val appVersion: String,
    private val now: () -> java.time.Instant = { java.time.Instant.now() },
) : ContentExchange {
    override suspend fun pickAndPrepareImport(s: Strings): ImportPreview? {
        val file = dialogs.openZip() ?: return null
        return withContext(Dispatchers.IO) { file.open().use { packages.prepare(it, file.name, s) } }
    }

    override suspend fun commitImport(preview: ImportPreview, s: Strings): Content =
        withContext(Dispatchers.IO) { packages.commit(preview.token, s) }

    override suspend fun discardImport(preview: ImportPreview) =
        withContext(Dispatchers.IO) { packages.discard(preview.token) }

    override suspend fun pickAndExport(content: Content): String? {
        val t = now()
        val stamp = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm")
            .withZone(java.time.ZoneId.systemDefault()).format(t)
        val target = dialogs.createZip("christa-$stamp.zip") ?: return null
        withContext(Dispatchers.IO) {
            target.open().use { packages.export(content, it, exported = t.truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString(), appVersion = appVersion) }
        }
        return target.name
    }

    override suspend fun pickAndExportLearned(learnedYaml: String): String? {
        val stamp = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm")
            .withZone(java.time.ZoneId.systemDefault()).format(now())
        val target = dialogs.createZip("christa-learned-$stamp.zip") ?: return null
        withContext(Dispatchers.IO) {
            java.util.zip.ZipOutputStream(target.open()).use { zip ->
                zip.putNextEntry(java.util.zip.ZipEntry(DataLayout.LEARNED))
                zip.write(learnedYaml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        return target.name
    }

    override suspend fun pickImage(): ByteArray? {
        val file = dialogs.openImage() ?: return null
        return withContext(Dispatchers.IO) {
            runCatching { file.open().use { readLimited(it, ZipLimits.MAX_ENTRY_BYTES) } }.getOrNull()
        }
    }
}

/** Liest höchstens [limit] Bytes (InputStream.readNBytes gibt es auf Android erst ab API 33). */
internal fun readLimited(input: java.io.InputStream, limit: Long): ByteArray? {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(64 * 1024)
    var total = 0L
    while (true) {
        val n = input.read(buf)
        if (n < 0) break
        total += n
        if (total > limit) return null
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}