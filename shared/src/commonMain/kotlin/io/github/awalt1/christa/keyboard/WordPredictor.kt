package io.github.awalt1.christa.keyboard

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.Person
import io.github.awalt1.christa.content.Tile
import kotlin.math.ln

/** Ein Eintrag der Häufigkeitsliste (ADR 0028). */
data class WordFreq(val word: String, val count: Long)

/** Liest eine Häufigkeitsliste: `Wort<TAB>Anzahl` je Zeile, `#` leitet Kommentare ein. */
object WordListCodec {
    fun parse(text: String): List<WordFreq> {
        val out = ArrayList<WordFreq>(50_000)
        for (line in text.lineSequence()) {
            if (line.isEmpty() || line[0] == '#') continue
            val tab = line.indexOf('\t')
            if (tab <= 0) continue
            val count = line.substring(tab + 1).trim().toLongOrNull() ?: continue
            out += WordFreq(line.substring(0, tab), count)
        }
        return out
    }
}

/**
 * Wortvorschläge der Tastatur (ADR 0028): Autovervollständigung des angefangenen Worts und Vorschläge für das
 * nächste Wort. Quellen nach Gewicht: allgemeine Häufigkeitsliste, Wörter des Inhalts und der Personen (mit Vorrang),
 * Wortpaare aus dem Inhalt und was die Person selbst gesprochen hat.
 *
 * Unveränderlich; bei neuem Inhalt oder neu Gelerntem wird ein neuer [WordPredictor] gebaut ([build]).
 */
class WordPredictor private constructor(
    /** Alle Wörter, sortiert nach Vergleichsform, für die Suche nach Anfang. */
    private val sorted: List<Candidate>,
    /** Schreibweisen je Kleinform und je Vergleichsform, für die Schreibung fertiger Wörter. */
    private val byLower: Map<String, List<Candidate>>,
    private val byFolded: Map<String, List<Candidate>>,
    /** Nächstes Wort je Vorgänger (klein, leer = Satzanfang), Gewicht absteigend. */
    private val next: Map<String, List<Pair<String, Double>>>,
) {
    class Candidate(val word: String, val folded: String, val score: Double)

    /**
     * Bis zu [n] Vorschläge. [prev] ist das Wort davor (klein, leer am Satzanfang), [partial] das angefangene Wort.
     * Am Satzanfang beginnen die Vorschläge groß. Ohne angefangenes Wort kommen nur Vorschläge für das nächste Wort.
     */
    fun suggest(prev: String, partial: String, n: Int = 4): List<String> {
        val follow = next[prev].orEmpty()
        val ranked: List<String> = if (partial.isEmpty()) {
            follow.map { it.first }
        } else {
            val fp = Words.fold(partial)
            // Bewusst getippte Umlaute oder ß: nur Wörter, die genau so beginnen („ü“ → „über“, nicht „und“).
            val exact = partial.lowercase().takeIf { it.replace('’', '\'') != fp }
            val followWeight = follow.associate { it.first to it.second }
            var i = lowerBound(fp)
            val hits = ArrayList<Pair<String, Double>>()
            while (i < sorted.size && sorted[i].folded.startsWith(fp)) {
                val c = sorted[i]
                i++
                if (exact != null && !c.word.lowercase().startsWith(exact)) continue
                val f = followWeight[c.word]
                hits += c.word to (c.score + if (f != null) FOLLOW_BONUS + ln(1 + f) else 0.0)
            }
            hits.sortedByDescending { it.second }.map { it.first }
        }
        val start = prev.isEmpty()
        val out = LinkedHashMap<String, String>()
        for (w in ranked) {
            val shown = if (start) Words.capitalize(w) else w
            out.getOrPut(shown.lowercase()) { shown }
            if (out.size >= n) break
        }
        return out.values.toList()
    }

    /** Schreibung eines fertigen Worts aus dem Wörterbuch, mit dem Vorgänger als Hinweis („das Essen“, „zu essen“). */
    val caser: Caser = caser@{ word, prev ->
        val options = byLower[word.lowercase()] ?: byFolded[Words.fold(word)] ?: return@caser word
        if (options.size == 1) return@caser options[0].word
        val follow = next[prev].orEmpty().associate { it.first to it.second }
        options.maxByOrNull { (follow[it.word]?.let { f -> FOLLOW_BONUS + ln(1 + f) } ?: 0.0) + it.score }!!.word
    }

    private fun lowerBound(key: String): Int {
        var lo = 0
        var hi = sorted.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (sorted[mid].folded < key) lo = mid + 1 else hi = mid
        }
        return lo
    }

    companion object {
        /** Gewichte der Quellen, an einer Stelle zum Nachjustieren. */
        private const val CONTENT_BONUS = 4.0
        private const val PERSON_BONUS = 6.0
        private const val LEARNED_BONUS = 3.0
        private const val LEARNED_PER_USE = 2.0
        private const val FOLLOW_BONUS = 6.0
        private const val CONTENT_PAIR = 1.0
        private const val LEARNED_PAIR = 3.0

        /** Grundwert für Wörter, die nur im Inhalt oder im Gelernten stehen. */
        private val UNLISTED = ln(1.0 + 1000)

        private val PLACEHOLDER = Regex("\\{(name|dative|accusative)\\}")

        val EMPTY: WordPredictor = build(emptyList(), Content.EMPTY, Learned())

        fun build(base: List<WordFreq>, content: Content, learned: Learned): WordPredictor {
            val scores = HashMap<String, Double>(base.size * 2)
            for (w in base) scores[w.word] = ln(1.0 + w.count)
            val baseWords = scores.keys.toHashSet()

            /** Am Satzanfang großgeschriebene Wörter, die sonst klein sind („Ich“), werden klein gemerkt. */
            fun normalized(word: String, prev: String): String {
                if (prev.isNotEmpty() || word.isEmpty() || !word[0].isUpperCase()) return word
                val lower = word.lowercase()
                return if (word !in baseWords && lower in baseWords) lower else word
            }

            fun boost(word: String, bonus: Double) {
                scores[word] = (scores[word] ?: UNLISTED) + bonus
            }

            val pairWeights = HashMap<String, HashMap<String, Double>>()
            fun pair(prev: String, word: String, weight: Double) {
                val m = pairWeights.getOrPut(prev) { HashMap() }
                m[word] = (m[word] ?: 0.0) + weight
            }

            // Inhalt: Wörter und Wortpaare entlang der Pfade, Personen eingesetzt.
            val contentWords = HashSet<String>()
            fun texts(text: String): List<String> =
                if (!PLACEHOLDER.containsMatchIn(text)) listOf(text)
                else if (content.people.isEmpty()) listOf(PLACEHOLDER.replace(text, " "))
                else content.people.map { fill(text, it) }

            fun walk(tiles: List<Tile>, prevLast: String) {
                for (tile in tiles) {
                    for (t in Words.WORD.findAll(PLACEHOLDER.replace(tile.label, " "))) contentWords += t.value
                    tile.sentence?.let { s ->
                        for (v in texts(s)) for ((p, w) in Words.pairs(v)) {
                            val nw = normalized(w, p)
                            contentWords += nw
                            pair(p, nw, CONTENT_PAIR)
                        }
                    }
                    var last = prevLast
                    val text = if (tile.speak) tile.text else null
                    if (text != null) {
                        val variants = texts(text)
                        for (v in variants) for ((p, w) in Words.pairs(v, prevLast)) {
                            val nw = normalized(w, p)
                            contentWords += nw
                            pair(p, nw, CONTENT_PAIR)
                        }
                        last = Words.lastPrev(variants.first(), prevLast)
                    }
                    walk(tile.children, last)
                }
            }
            walk(content.tiles, "")
            contentWords.forEach { boost(it, CONTENT_BONUS) }

            // Personen: alle Formen, mit Vorrang.
            val personWords = content.people.flatMap { listOf(it.name, it.dative, it.accusative) }
                .flatMap { f -> Words.WORD.findAll(f).map { it.value }.toList() }.toSet()
            personWords.forEach { boost(it, PERSON_BONUS) }

            // Gelerntes.
            // Die Satzposition ist hier unbekannt: Großgeschriebenes, das die Liste nur klein kennt, gilt als Satzanfang.
            for (w in learned.words) boost(normalized(w.word, ""), LEARNED_BONUS + LEARNED_PER_USE * ln(1.0 + w.count))
            for (p in learned.pairs) pair(p.prev, normalized(p.next, p.prev), LEARNED_PAIR * p.count)

            val candidates = scores.map { (w, s) -> Candidate(w, Words.fold(w), s) }
            val sorted = candidates.sortedBy { it.folded }
            val byLower = candidates.groupBy { it.word.lowercase() }
            val byFolded = candidates.groupBy { it.folded }
            val next = pairWeights.mapValues { (_, m) ->
                m.entries.sortedWith(
                    compareByDescending<Map.Entry<String, Double>> { it.value }.thenByDescending { scores[it.key] ?: 0.0 },
                ).map { it.key to it.value }
            }
            return WordPredictor(sorted, byLower, byFolded, next)
        }

        private fun fill(text: String, p: Person): String = PLACEHOLDER.replace(text) {
            when (it.groupValues[1]) {
                "name" -> p.name
                "dative" -> p.dative
                else -> p.accusative
            }
        }
    }
}
