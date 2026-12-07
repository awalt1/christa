package io.github.awalt1.christa.keyboard

/** Hilfen rund um Wörter für Tastatur und Wortvorschläge (ADR 0028). */
object Words {
    /** Ein Wort: Buchstaben, darin auch Apostroph und Bindestrich („don't“, „E-Mail“). */
    val WORD = Regex("\\p{L}[\\p{L}'’-]*")

    /** Satzende: Danach beginnt ein neuer Satz. */
    private val SENTENCE_END = Regex("[.!?]")

    /** Vergleichsform: klein, Umlaute ohne Punkte, „ß“ als „ss“. So findet „mo“ auch „möchte“. */
    fun fold(s: String): String {
        val sb = StringBuilder(s.length + 2)
        for (ch in s.lowercase()) {
            when (ch) {
                'ä' -> sb.append('a')
                'ö' -> sb.append('o')
                'ü' -> sb.append('u')
                'ß' -> sb.append("ss")
                '’' -> sb.append('\'')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Erster Buchstabe groß. */
    fun capitalize(s: String): String =
        if (s.isEmpty() || !s[0].isLowerCase()) s else s[0].uppercaseChar() + s.substring(1)

    /**
     * Zerlegt einen Text in Wörter. Ein leerer String als Vorgänger steht für den Satzanfang:
     * Liefert Paare (Vorgänger klein, Wort), z. B. für „Ich möchte.“ → ("", "Ich"), ("ich", "möchte").
     */
    fun pairs(text: String, startPrev: String = ""): List<Pair<String, String>> {
        val out = ArrayList<Pair<String, String>>()
        var prev = startPrev
        var lastEnd = 0
        for (m in WORD.findAll(text)) {
            if (SENTENCE_END.containsMatchIn(text.substring(lastEnd, m.range.first))) prev = ""
            out += prev to m.value
            prev = m.value.lowercase()
            lastEnd = m.range.last + 1
        }
        return out
    }

    /** Vorgänger nach dem letzten Wort von [text]: klein, oder leer, wenn danach ein Satz endet. */
    fun lastPrev(text: String, startPrev: String = ""): String {
        var prev = startPrev
        var lastEnd = 0
        for (m in WORD.findAll(text)) {
            if (SENTENCE_END.containsMatchIn(text.substring(lastEnd, m.range.first))) prev = ""
            prev = m.value.lowercase()
            lastEnd = m.range.last + 1
        }
        if (SENTENCE_END.containsMatchIn(text.substring(lastEnd))) prev = ""
        return prev
    }
}
