package io.github.awalt1.christa.keyboard

/**
 * Schreibweise eines fertigen Worts: [word] wie getippt, [prev] das Wort davor (klein, leer am Satzanfang).
 * Liefert die Schreibung aus dem Wörterbuch („kaffee“ → „Kaffee“), unbekannte Wörter bleiben wie getippt.
 * Den Satzanfang macht [FreeText] selbst groß.
 */
typealias Caser = (word: String, prev: String) -> String

/**
 * Der Text der Tastatur (ADR 0028). Unveränderlich, jede Taste liefert einen neuen Stand.
 * Bearbeitet wird nur am Ende, es gibt keinen Cursor.
 *
 * @property spoken `true`, nachdem der Text gesprochen wurde: Er bleibt sichtbar, die nächste Buchstabentaste oder
 *   ein Vorschlag beginnt einen neuen Text. Löschen setzt das Bearbeiten des alten Texts fort.
 */
data class FreeText(val text: String = "", val spoken: Boolean = false) {
    /** Das angefangene Wort am Ende (leer nach einem Leerzeichen). */
    val partial: String get() = text.takeLastWhile { isWordChar(it) }

    /** Der Text vor dem angefangenen Wort. */
    val before: String get() = text.dropLast(partial.length)

    /** Das Wort vor dem angefangenen Wort, klein; leer am Satzanfang. */
    val prev: String get() = Words.lastPrev(before)

    val atSentenceStart: Boolean get() = prev.isEmpty()

    val isBlank: Boolean get() = text.isBlank()

    /** Eine Buchstabentaste (auch Umlaute und Apostroph). Am Satzanfang wird der erste Buchstabe groß. */
    fun type(ch: Char): FreeText {
        if (spoken) return FreeText().type(ch)
        val c = if (partial.isEmpty() && atSentenceStart) ch.uppercaseChar() else ch
        return FreeText(text + c)
    }

    /** Leertaste: schließt das Wort ab (Schreibung aus dem Wörterbuch). Doppelte Leerzeichen gibt es nicht. */
    fun space(caser: Caser): FreeText {
        if (spoken || text.isEmpty() || text.endsWith(' ')) return this
        return FreeText(completed(caser) + " ")
    }

    /** Fragezeichen: schließt das Wort und den Satz ab. */
    fun question(caser: Caser): FreeText {
        if (spoken) return this
        val t = completed(caser).trimEnd()
        if (t.isEmpty() || t.endsWith('?')) return this
        return FreeText(t.trimEnd('.', '!') + "? ")
    }

    /** Löscht das letzte Zeichen. */
    fun deleteChar(): FreeText = if (text.isEmpty()) copy(spoken = false) else FreeText(text.dropLast(1))

    /** Löscht das letzte Wort samt Leerzeichen und Satzzeichen dahinter. */
    fun deleteWord(): FreeText {
        val t = text.trimEnd().trimEnd { !isWordChar(it) && !it.isWhitespace() }.trimEnd()
        val withoutWord = t.dropLastWhile { isWordChar(it) }
        return FreeText(withoutWord)
    }

    /** Übernimmt einen Vorschlag für das angefangene oder nächste Wort, mit Leerzeichen dahinter. */
    fun applySuggestion(word: String): FreeText {
        if (spoken) return FreeText().applySuggestion(word)
        val w = if (atSentenceStart) Words.capitalize(word) else word
        return FreeText(before + w + " ")
    }

    /**
     * Der Satz zum Sprechen: letztes Wort abgeschlossen, erster Buchstabe groß, Punkt am Ende, falls kein Satzzeichen
     * dasteht. `null`, wenn nichts dasteht.
     */
    fun sentence(caser: Caser): String? {
        val t = completed(caser).trim()
        if (t.isEmpty()) return null
        val withEnd = if (t.last() in ".?!") t else "$t."
        return Words.capitalize(withEnd)
    }

    private fun completed(caser: Caser): String {
        val p = partial
        if (p.isEmpty()) return text
        val cased = caser(p, prev)
        return before + if (atSentenceStart) Words.capitalize(cased) else cased
    }

    companion object {
        /** Beginn mit dem bisherigen Pfadsatz („Ich möchte “) oder leer (ADR 0028). */
        fun start(prefix: String): FreeText = FreeText(if (prefix.isBlank()) "" else prefix.trim() + " ")

        fun isWordChar(c: Char): Boolean = c.isLetter() || c == '\'' || c == '’' || c == '-'
    }
}
