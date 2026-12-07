package io.github.awalt1.christa.settings

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar
import io.github.awalt1.christa.content.ContentWriter

/** Ein gesprochener Satz im Verlauf, als Text mit Zeitpunkt (ADR 0011). */
data class HistoryEntry(val text: String, val time: String)

/** Verlauf der gesprochenen Sätze, neueste zuerst, begrenzt auf [MAX] Einträge (ADR 0011). */
data class History(val entries: List<HistoryEntry> = emptyList()) {
    /** Fügt einen Satz vorn an. Steht derselbe Satz schon in der Liste, rückt er nach vorn statt doppelt zu stehen. */
    fun add(text: String, time: String): History =
        History((listOf(HistoryEntry(text, time)) + entries.filter { it.text != text }).take(MAX))

    val last: String? get() = entries.firstOrNull()?.text

    companion object {
        const val MAX = 50
    }
}

object HistoryCodec {
    fun parse(yaml: String): History {
        val root = Yaml.default.parseToYamlNode(yaml) as? YamlMap ?: throw IllegalArgumentException("keine Zuordnung")
        val list = root.entries.entries.firstOrNull { it.key.content == "entries" }?.value as? YamlList
            ?: return History()
        val entries = list.items.mapNotNull { item ->
            val m = item as? YamlMap ?: return@mapNotNull null
            fun s(k: String) = (m.entries.entries.firstOrNull { it.key.content == k }?.value as? YamlScalar)?.content
            val text = s("text")?.trim()?.ifEmpty { null } ?: return@mapNotNull null
            HistoryEntry(text, s("time").orEmpty())
        }
        return History(entries.take(History.MAX))
    }

    fun write(h: History): String = buildString {
        append("# Zuletzt gesprochene Sätze (nur auf diesem Gerät, wird nie exportiert).\n")
        if (h.entries.isEmpty()) {
            append("entries: []\n")
            return@buildString
        }
        append("entries:\n")
        for (e in h.entries) {
            append("  - text: ").append(ContentWriter.forceQuote(e.text)).append('\n')
            append("    time: ").append(ContentWriter.forceQuote(e.time)).append('\n')
        }
    }
}
