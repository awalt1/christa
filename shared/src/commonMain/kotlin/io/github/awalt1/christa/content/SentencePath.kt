package io.github.awalt1.christa.content

/** Ergebnis eines Tipps auf eine Kachel. */
sealed interface TapResult {
    /** Die Kachel hat eine Ebene geöffnet. [speak] ist der Teilschritt, falls die Kachel gesprochen wird. */
    data class Opened(val path: SentencePath, val speak: String?) : TapResult

    /** Pfadende: [sentence] ist der ganze Satz (ADR 0019). Danach geht es zurück zur Startseite (ADR 0012). */
    data class Completed(val sentence: String) : TapResult
}

/**
 * Der gewählte Pfad durch den Kachelbaum (ADR 0004). Unveränderlich, jeder Schritt liefert einen neuen Pfad.
 * [steps] enthält die geöffneten Kacheln, die oberste Ebene ist der leere Pfad.
 */
data class SentencePath(val steps: List<VisibleTile> = emptyList()) {
    val isHome: Boolean get() = steps.isEmpty()

    /** Die auf dem Pfad gewählte Person; sie gilt im ganzen Zweig (ADR 0016). */
    val person: Person? get() = steps.lastOrNull { it.person != null }?.person

    fun levelTiles(content: Content): List<Tile> = steps.lastOrNull()?.tile?.children ?: content.tiles

    fun visibleLevel(tree: TileTree, content: Content): List<VisibleTile> = tree.visible(levelTiles(content), person)

    fun back(): SentencePath = if (steps.isEmpty()) this else SentencePath(steps.dropLast(1))

    fun tap(tile: VisibleTile): TapResult {
        if (tile.opensLevel) return TapResult.Opened(SentencePath(steps + tile), tile.spokenText)
        val sentence = tile.spokenSentence ?: join(steps.mapNotNull { it.spokenText } + listOfNotNull(tile.spokenText))
        return TapResult.Completed(capitalize(sentence))
    }

    /**
     * Anzeige in der Kopfleiste während des Pfads: der bisher gesprochene Satzanfang. Solange nur Themen gewählt sind,
     * steht dort ihr Label zur Orientierung ([Header.orientation] = `true`, ADR 0015).
     */
    fun header(): Header? {
        if (steps.isEmpty()) return null
        val spoken = steps.mapNotNull { it.spokenText }
        return if (spoken.isNotEmpty()) {
            Header(capitalize(join(spoken)) + " …", orientation = false)
        } else {
            Header(steps.last().displayLabel, orientation = true)
        }
    }

    data class Header(val text: String, val orientation: Boolean)

    /** Der bisher gesprochene Satzanfang für die Tastatur („Ich möchte“), leer auf der Startseite und bei Themen (ADR 0028). */
    fun prefix(): String = capitalize(join(steps.mapNotNull { it.spokenText }))

    companion object {
        fun join(parts: List<String>): String = parts.filter { it.isNotBlank() }.joinToString(" ") { it.trim() }

        /** Erster Buchstabe groß (ADR 0016, 0017). */
        fun capitalize(s: String): String {
            val i = s.indexOfFirst { it.isLetterOrDigit() }
            if (i < 0 || !s[i].isLetter()) return s
            return s.substring(0, i) + s[i].uppercaseChar() + s.substring(i + 1)
        }
    }
}
