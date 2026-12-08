package io.github.awalt1.christa.content

/**
 * Prüft ein Abgleichsergebnis, bevor es gespeichert wird (ADR 0032). Liefert die gefundenen Probleme, leer heißt in
 * Ordnung. Schlägt die Prüfung fehl, wird nichts gespeichert.
 *
 * - Alle ids im Baum und in den geparkten Einträgen sind eindeutig.
 * - Baum und geparkte Einträge werden genau so wieder eingelesen, wie sie geschrieben werden.
 * - Jede eigene neue oder geänderte Kachel steht im Baum oder in den geparkten Einträgen, mit den eigenen Werten.
 * - Kein früher geparkter Eintrag geht verloren.
 */
object MergeCheck {
    fun verify(
        base: List<Tile>,
        mine: List<Tile>,
        result: MergeResult,
        oldPending: List<PendingTile> = emptyList(),
    ): List<String> {
        val problems = mutableListOf<String>()

        val all = HashMap<String, Tile>()
        fun collect(t: Tile) {
            if (all.put(t.id, t) != null) problems += "id doppelt: ${t.id}"
            t.children.forEach { collect(it) }
        }
        result.tiles.forEach { collect(it) }
        result.pending.forEach { collect(it.tile) }

        val written = ContentWriter.write(Content(tiles = result.tiles))
        when (val r = ContentParser.parse(written)) {
            is ParseResult.Ok -> if (r.content.tiles != result.tiles) problems += "Baum wird nicht unverändert eingelesen"
            is ParseResult.Error -> problems += "Baum unlesbar: ${r.error.message}"
        }
        val reread = PendingCodec.parse(PendingCodec.write(result.pending))
        if (reread == null || reread.map { it.tile } != result.pending.map { it.tile }) {
            problems += "Geparkte Einträge werden nicht unverändert eingelesen"
        }

        fun index(t: Tile, parent: String?, into: HashMap<String, Pair<Tile, String?>>) {
            into.getOrPut(t.id) { t to parent }
            t.children.forEach { index(it, t.id, into) }
        }
        val b = HashMap<String, Pair<Tile, String?>>().also { mm -> base.forEach { index(it, null, mm) } }
        val m = HashMap<String, Pair<Tile, String?>>().also { mm -> mine.forEach { index(it, null, mm) } }

        for ((id, pair) in m) {
            val (mineTile, mineParent) = pair
            val old = b[id]
            val own = old == null
            val changed = old != null && (old.second != mineParent || fieldsDiffer(old.first, mineTile))
            if (!own && !changed) continue
            val finalId = if (own) result.renamed[id] ?: id else id
            val found = all[finalId]
            if (found == null) {
                problems += "eigene Kachel verloren: $id"
                continue
            }
            fun check(name: String, differs: Boolean) {
                if (differs) problems += "eigener Wert „$name“ verloren: $id"
            }
            val ref = old?.first
            if (ref == null || ref.label != mineTile.label) check("label", ContentMerge.normalize(mineTile.copy(children = found.children)).label != found.label)
            if (ref == null || ref.motif != mineTile.motif) check("motif", mineTile.motif != found.motif)
            if (ref == null || ref.color != mineTile.color) check("color", mineTile.color != found.color)
            if (ref == null || ref.only != mineTile.only) check("only", mineTile.only != found.only)
            val speechChanged = ref == null || ref.speak != mineTile.speak || ref.text != mineTile.text || ref.sentence != mineTile.sentence
            if (speechChanged && mineTile.hasChildren == found.hasChildren) {
                val expected = ContentMerge.normalize(mineTile.copy(children = found.children))
                check("text", expected.speak != found.speak || expected.text != found.text || expected.sentence != found.sentence)
            }
        }

        if (result.pending.size < oldPending.size) problems += "früher geparkte Einträge verloren"
        return problems
    }

    private fun fieldsDiffer(a: Tile, b: Tile): Boolean =
        a.label != b.label || a.speak != b.speak || a.text != b.text || a.sentence != b.sentence ||
            a.motif != b.motif || a.color != b.color || a.only != b.only
}
