package io.github.awalt1.christa.storage

import java.io.PrintWriter
import java.io.StringWriter
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.time.OffsetDateTime
import kotlin.io.path.exists
import kotlin.io.path.readText

/**
 * Absturzprotokoll (ADR 0014): Zeit, Fehlerart und Stacktrace, keine Inhalte und keine gesprochenen Sätze,
 * auf etwa [MAX_BYTES] begrenzt. Danach entscheidet die Plattform über den Neustart.
 */
object CrashLog {
    const val MAX_BYTES = 100 * 1024

    fun install(file: Path, afterLog: (Throwable) -> Unit) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching { append(file, thread.name, e) }
            runCatching { afterLog(e) }
            previous?.uncaughtException(thread, e)
        }
    }

    fun append(file: Path, threadName: String, e: Throwable) {
        val sw = StringWriter()
        // Nur Klassen und Zeilen: Die Nachricht einer Ausnahme könnte Inhalte enthalten, deshalb nur der Typ.
        PrintWriter(sw).use { pw ->
            pw.println("=== ${OffsetDateTime.now()} [$threadName] ${e::class.java.name}")
            var t: Throwable? = e
            var depth = 0
            while (t != null && depth < 5) {
                if (depth > 0) pw.println("Ursache: ${t::class.java.name}")
                t.stackTrace.take(40).forEach { pw.println("  at $it") }
                t = t.cause
                depth++
            }
        }
        val entry = sw.toString()
        var old = if (file.exists()) file.readText() else ""
        if (old.length + entry.length > MAX_BYTES) old = old.takeLast((MAX_BYTES - entry.length).coerceAtLeast(0))
        Files.createDirectories(file.parent)
        Files.write(file, (old + entry).toByteArray(Charsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)
    }
}
