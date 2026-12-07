package io.github.awalt1.christa.keyboard

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlNode
import com.charleskorn.kaml.YamlScalar
import io.github.awalt1.christa.content.ContentWriter

/** Ein gelerntes Wort mit Anzahl und letzter Nutzung. */
data class LearnedWord(val word: String, val count: Int, val last: String)

/** Ein gelerntes Wortpaar: [prev] klein (leer = Satzanfang), [next] in Schreibung wie gesprochen. */
data class LearnedPair(val prev: String, val next: String, val count: Int)

/**
 * Ein gesprochener Freitext mit dem Pfad, von dem aus „anderes…“ geöffnet wurde (ADR 0028).
 * [path] enthält die Kennungen der Kacheln, [pathLabels] ihre Beschriftungen. Leer heißt Startseite.
 */
data class LearnedText(
    val text: String,
    val count: Int,
    val first: String,
    val last: String,
    val path: List<String>,
    val pathLabels: List<String>,
)

/**
 * Was die Tastatur aus gesprochenen Freitexten lernt (`learned.yaml`, ADR 0028). Bleibt auf dem Gerät, lässt sich
 * aber zur Auswertung exportieren. Die Listen sind begrenzt, alte und seltene Einträge fallen zuerst weg.
 */
data class Learned(
    val words: List<LearnedWord> = emptyList(),
    val pairs: List<LearnedPair> = emptyList(),
    val texts: List<LearnedText> = emptyList(),
) {
    val isEmpty: Boolean get() = words.isEmpty() && pairs.isEmpty() && texts.isEmpty()

    /** Merkt sich einen gesprochenen Satz. */
    fun record(sentence: String, path: List<String>, pathLabels: List<String>, time: String): Learned {
        val p = Words.pairs(sentence)
        val wordMap = LinkedHashMap<String, LearnedWord>()
        words.forEach { wordMap[it.word] = it }
        for ((_, w) in p) {
            val old = wordMap[w]
            wordMap[w] = LearnedWord(w, (old?.count ?: 0) + 1, time)
        }
        val pairMap = LinkedHashMap<Pair<String, String>, LearnedPair>()
        pairs.forEach { pairMap[it.prev to it.next] = it }
        for ((prev, next) in p) {
            val old = pairMap[prev to next]
            pairMap[prev to next] = LearnedPair(prev, next, (old?.count ?: 0) + 1)
        }
        val oldText = texts.firstOrNull { it.text == sentence }
        val text = LearnedText(sentence, (oldText?.count ?: 0) + 1, oldText?.first ?: time, time, path, pathLabels)
        return Learned(
            words = wordMap.values.sortedWith(compareByDescending<LearnedWord> { it.count }.thenByDescending { it.last })
                .take(MAX_WORDS),
            pairs = pairMap.values.sortedByDescending { it.count }.take(MAX_PAIRS),
            texts = (listOf(text) + texts.filter { it.text != sentence }).take(MAX_TEXTS),
        )
    }

    companion object {
        const val SCHEMA = 1
        const val MAX_WORDS = 5000
        const val MAX_PAIRS = 10000
        const val MAX_TEXTS = 1000
    }
}

/** Liest und schreibt `learned.yaml`. Unvollständige Einträge werden übersprungen. */
object LearnedCodec {
    fun parse(yaml: String): Learned {
        val root = Yaml.default.parseToYamlNode(yaml) as? YamlMap ?: throw IllegalArgumentException("keine Zuordnung")
        fun YamlMap.node(k: String): YamlNode? = entries.entries.firstOrNull { it.key.content == k }?.value
        fun YamlMap.s(k: String): String? = (node(k) as? YamlScalar)?.content
        fun YamlMap.i(k: String): Int = s(k)?.trim()?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        fun YamlMap.list(k: String): List<String> = (node(k) as? YamlList)?.items?.mapNotNull { (it as? YamlScalar)?.content }.orEmpty()
        fun items(k: String): List<YamlMap> = (root.node(k) as? YamlList)?.items?.mapNotNull { it as? YamlMap }.orEmpty()

        val words = items("words").mapNotNull { m ->
            val w = m.s("word")?.trim()?.ifEmpty { null } ?: return@mapNotNull null
            LearnedWord(w, m.i("count"), m.s("last").orEmpty())
        }
        val pairs = items("pairs").mapNotNull { m ->
            val next = m.s("next")?.trim()?.ifEmpty { null } ?: return@mapNotNull null
            LearnedPair(m.s("prev")?.trim()?.lowercase().orEmpty(), next, m.i("count"))
        }
        val texts = items("texts").mapNotNull { m ->
            val t = m.s("text")?.trim()?.ifEmpty { null } ?: return@mapNotNull null
            LearnedText(t, m.i("count"), m.s("first").orEmpty(), m.s("last").orEmpty(), m.list("path"), m.list("path_labels"))
        }
        return Learned(words.take(Learned.MAX_WORDS), pairs.take(Learned.MAX_PAIRS), texts.take(Learned.MAX_TEXTS))
    }

    fun write(l: Learned): String = buildString {
        fun q(s: String) = ContentWriter.forceQuote(s)
        fun list(items: List<String>) = items.joinToString(", ", "[", "]") { q(it) }
        append("# Gelerntes der Tastatur (christa, ADR 0028). Enthält persönliche Sätze: nur privat aufbewahren.\n")
        append("schema: ").append(Learned.SCHEMA).append('\n')
        append("texts:").append(if (l.texts.isEmpty()) " []\n" else "\n")
        for (t in l.texts) {
            append("  - text: ").append(q(t.text)).append('\n')
            append("    count: ").append(t.count).append('\n')
            append("    first: ").append(q(t.first)).append('\n')
            append("    last: ").append(q(t.last)).append('\n')
            append("    path: ").append(list(t.path)).append('\n')
            append("    path_labels: ").append(list(t.pathLabels)).append('\n')
        }
        append("words:").append(if (l.words.isEmpty()) " []\n" else "\n")
        for (w in l.words) {
            append("  - word: ").append(q(w.word)).append('\n')
            append("    count: ").append(w.count).append('\n')
            append("    last: ").append(q(w.last)).append('\n')
        }
        append("pairs:").append(if (l.pairs.isEmpty()) " []\n" else "\n")
        for (p in l.pairs) {
            append("  - prev: ").append(q(p.prev)).append('\n')
            append("    next: ").append(q(p.next)).append('\n')
            append("    count: ").append(p.count).append('\n')
        }
    }
}
