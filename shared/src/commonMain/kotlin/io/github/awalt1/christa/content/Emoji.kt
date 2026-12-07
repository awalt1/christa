package io.github.awalt1.christa.content

/**
 * Zerlegt Emoji-Text in einzelne Emojis (ADR 0007).
 *
 * Bewusst einfache, plattformunabhängige Regeln statt einer vollständigen Unicode-Segmentierung:
 * Verbindungszeichen (ZWJ), Varianten-Selektoren, Hauttöne, Tastenkappen, Tag-Sequenzen und Flaggen
 * (Paare von Regionalbuchstaben) bleiben beim vorhergehenden Zeichen.
 */
object Emoji {
    private const val ZWJ = 0x200D
    private const val KEYCAP = 0x20E3

    /** Ergebnis der Zerlegung: erkannte Emojis und ob anderer Text dabei war. */
    data class Split(val emojis: List<String>, val hadOtherText: Boolean)

    fun split(text: String): Split {
        val clusters = mutableListOf<MutableList<Int>>()
        var joinNext = false
        for (cp in codePoints(text)) {
            val current = clusters.lastOrNull()
            val attaches = current != null && (
                joinNext ||
                    cp == ZWJ ||
                    cp == 0xFE0F || cp == 0xFE0E ||
                    cp in 0x1F3FB..0x1F3FF ||
                    cp == KEYCAP ||
                    cp in 0xE0020..0xE007F ||
                    (isRegional(cp) && current.size == 1 && isRegional(current[0]))
                )
            if (attaches) {
                current!!.add(cp)
            } else {
                clusters.add(mutableListOf(cp))
            }
            joinNext = cp == ZWJ
        }
        var other = false
        val emojis = mutableListOf<String>()
        for (c in clusters) {
            if (c.size == 1 && isWhitespace(c[0])) continue
            if (isEmojiCluster(c)) emojis.add(fromCodePoints(c)) else other = true
        }
        return Split(emojis, other)
    }

    /** Dateiname-Kennung nach OpenMoji-Art: Code-Punkte als Hex, mit `-` verbunden (z. B. `1F468-200D-1F469`). */
    fun hexcode(emoji: String, keepVariationSelector: Boolean = false): String =
        codePoints(emoji)
            .filter { keepVariationSelector || it != 0xFE0F }
            .joinToString("-") { it.toString(16).uppercase().padStart(4, '0') }

    private fun isRegional(cp: Int) = cp in 0x1F1E6..0x1F1FF

    private fun isWhitespace(cp: Int) = cp == 0x20 || cp == 0x09 || cp == 0x0A || cp == 0x0D || cp == 0xA0

    private fun isEmojiCluster(c: List<Int>): Boolean {
        if (c.any { it == 0xFE0F || it == KEYCAP }) return true
        val b = c[0]
        return b in 0x1F000..0x1FAFF ||
            b in 0x2600..0x27BF ||
            b in 0x2300..0x23FF ||
            b in 0x2B00..0x2BFF ||
            b in 0x2190..0x21FF ||
            b in 0x25AA..0x25FE ||
            b == 0x00A9 || b == 0x00AE || b == 0x203C || b == 0x2049 || b == 0x2122 || b == 0x2139 ||
            b == 0x2934 || b == 0x2935 || b == 0x3030 || b == 0x303D || b == 0x3297 || b == 0x3299 || b == 0x24C2
    }

    internal fun codePoints(s: String): List<Int> {
        val out = ArrayList<Int>(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c.isHighSurrogate() && i + 1 < s.length && s[i + 1].isLowSurrogate()) {
                out.add(((c.code - 0xD800) shl 10) + (s[i + 1].code - 0xDC00) + 0x10000)
                i += 2
            } else {
                out.add(c.code)
                i++
            }
        }
        return out
    }

    internal fun fromCodePoints(cps: List<Int>): String = buildString {
        for (cp in cps) {
            if (cp >= 0x10000) {
                val v = cp - 0x10000
                append(Char(0xD800 + (v shr 10)))
                append(Char(0xDC00 + (v and 0x3FF)))
            } else {
                append(Char(cp))
            }
        }
    }
}
