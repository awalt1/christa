package io.github.awalt1.christa.storage

import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name

/** Sicheres Schreiben nach ADR 0011: Zu jedem Zeitpunkt existiert die alte oder die neue vollständige Fassung. */
object AtomicFiles {
    /** Schreibt in eine temporäre Datei im selben Ordner, `fsync`, dann atomar umbenennen. */
    fun write(target: Path, bytes: ByteArray) {
        val dir = target.toAbsolutePath().parent
        Files.createDirectories(dir)
        val tmp = dir.resolve(".${target.name}.tmp")
        FileChannel.open(tmp, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE).use { ch ->
            val buf = java.nio.ByteBuffer.wrap(bytes)
            while (buf.hasRemaining()) ch.write(buf)
            ch.force(true)
        }
        move(tmp, target)
    }

    fun writeText(target: Path, text: String) = write(target, text.toByteArray(Charsets.UTF_8))

    /** Atomares Umbenennen, ersetzt ein vorhandenes Ziel (bei Ordnern nur, wenn das Ziel fehlt). */
    fun move(from: Path, to: Path) {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    /** Löscht eine Datei oder einen Ordner samt Inhalt. Fehlt das Ziel, passiert nichts. */
    fun deleteRecursively(p: Path) {
        if (!p.exists()) return
        if (p.isDirectory()) {
            Files.list(p).use { s -> s.iterator().asSequence().toList() }.forEach { deleteRecursively(it) }
        }
        Files.deleteIfExists(p)
    }

    /** Kopiert einen Ordner rekursiv. */
    fun copyDirectory(from: Path, to: Path) {
        Files.walk(from).use { stream ->
            for (src in stream.iterator().asSequence().toList()) {
                val dst = to.resolve(from.relativize(src).toString())
                if (src.isDirectory()) Files.createDirectories(dst) else {
                    Files.createDirectories(dst.parent)
                    Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }
    }

    /**
     * Ersetzt den Ordner [live] durch [fresh] (ADR 0011): `live` → `old`, `fresh` → `live`, `old` löschen.
     * [beforeStep] dient den Abbruchtests.
     */
    fun swapDirectories(live: Path, fresh: Path, old: Path, beforeStep: (Int) -> Unit = {}) {
        if (!fresh.isDirectory()) throw IOException("Neuer Stand fehlt: $fresh")
        deleteRecursively(old)
        beforeStep(1)
        if (live.exists()) move(live, old)
        beforeStep(2)
        move(fresh, live)
        beforeStep(3)
        deleteRecursively(old)
    }

    /**
     * Wiederherstellung beim Start nach einem Abbruch mitten im Austausch (ADR 0011):
     * Fehlt `live`, aber `old` ist da, wird `old` zurückbenannt. Ist `live` da, werden Reste gelöscht.
     */
    fun recover(live: Path, fresh: Path, old: Path) {
        if (!live.exists() && old.isDirectory()) move(old, live)
        if (live.exists()) {
            deleteRecursively(fresh)
            deleteRecursively(old)
        }
    }
}
