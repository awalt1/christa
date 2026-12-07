package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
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
}

class JvmContentExchange(
    private val packages: ZipPackages,
    private val dialogs: PlatformFileDialogs,
    private val appVersion: String,
    private val now: () -> java.time.Instant = { java.time.Instant.now() },
) : ContentExchange {
    override suspend fun pickAndPrepareImport(): ImportPreview? {
        val file = dialogs.openZip() ?: return null
        return withContext(Dispatchers.IO) { file.open().use { packages.prepare(it, file.name) } }
    }

    override suspend fun commitImport(preview: ImportPreview): Content =
        withContext(Dispatchers.IO) { packages.commit(preview.token) }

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
}
