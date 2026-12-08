package io.github.awalt1.christa.content

/**
 * Eine eigene Änderung, die sich beim Neuladen des Standards nicht zuordnen ließ (ADR 0032).
 * [tile] enthält den eigenen Stand samt Unterkacheln, [origin] den bisherigen Pfad als Beschriftungen zur Orientierung.
 */
data class PendingTile(val tile: Tile, val origin: List<String>)

/** Kennzeichen einer Kachel im Editor: selbst angelegt oder gegenüber dem Standard geändert (ADR 0032). */
enum class TileMark { ADDED, CHANGED }

/**
 * Ergebnis des Abgleichs: neuer Kachelbaum, geparkte Änderungen und Zahlen für die Vorschau.
 * [applied] zählt eigene Änderungen (neue, geänderte, verschobene, gelöschte Kacheln), die übernommen wurden,
 * [parked] die Kacheln, die neu geparkt wurden.
 */
data class MergeResult(
    val tiles: List<Tile>,
    val pending: List<PendingTile>,
    val applied: Int,
    val parked: Int,
    /** Eigene neue Kacheln, deren id der neue Standard inzwischen selbst verwendet: alte id → neue id. */
    val renamed: Map<String, String> = emptyMap(),
)

/**
 * Überträgt eigene Änderungen auf einen neuen Standardinhalt (ADR 0032): Abgleich mit drei Ständen.
 *
 * - `base`: der Standard, aus dem der eigene Stand entstanden ist
 * - `mine`: der eigene Stand
 * - `neu`: der neue Standard
 *
 * Die eigenen Änderungen sind der Unterschied von `base` zu `mine`, erkannt über die festen Kachel-ids. Sie werden auf
 * `neu` angewendet. Was keinen Platz findet, wird geparkt statt verworfen. Reine Funktion ohne Dateizugriff.
 */
object ContentMerge {
    /** Elternschlüssel der Startseite. Kachel-ids bestehen nur aus `[a-z0-9-]`, ein Zusammenstoß ist ausgeschlossen. */
    private const val ROOT = "/"

    /** Eine Kachel ohne Unterkacheln, mit Elternteil und den ids ihrer Unterkacheln in Reihenfolge. */
    private class Node(val tile: Tile, val parent: String, val kids: List<String>)

    private class Index(tiles: List<Tile>) {
        val nodes = LinkedHashMap<String, Node>()
        val rootKids: List<String> = tiles.map { it.id }

        init {
            fun walk(list: List<Tile>, parent: String) {
                for (t in list) {
                    if (t.id in nodes) continue // doppelte id: erste gewinnt (der Parser verhindert das ohnehin)
                    nodes[t.id] = Node(t.copy(children = emptyList()), parent, t.children.map { it.id })
                    walk(t.children, t.id)
                }
            }
            walk(tiles, ROOT)
        }

        operator fun contains(id: String) = id in nodes
        operator fun get(id: String): Node? = nodes[id]
        fun kids(parent: String): List<String> = if (parent == ROOT) rootKids else nodes[parent]?.kids.orEmpty()
    }

    // ---- Felder ----

    /** Felder, die gemeinsam verglichen werden. Die Sprachausgabe gilt als ein Feld, weil ihre Teile zusammenhängen. */
    private fun speechOf(t: Tile) = Triple(t.speak, t.text, t.sentence)

    private fun changedFields(base: Tile, mine: Tile): Boolean =
        base.label != mine.label || speechOf(base) != speechOf(mine) || base.motif != mine.motif ||
            base.color != mine.color || base.only != mine.only

    /** Nimmt [neu] und überschreibt jedes Feld, das in [mine] gegenüber [base] geändert wurde. */
    private fun applyFields(neu: Tile, base: Tile, mine: Tile): Tile {
        var t = neu
        if (base.label != mine.label) t = t.copy(label = mine.label)
        if (speechOf(base) != speechOf(mine)) t = t.copy(speak = mine.speak, text = mine.text, sentence = mine.sentence)
        if (base.motif != mine.motif) t = t.copy(motif = mine.motif)
        if (base.color != mine.color) t = t.copy(color = mine.color)
        if (base.only != mine.only) t = t.copy(only = mine.only)
        return t
    }

    // ---- Kennzeichen ----

    /** Kennzeichen für den Editor: Welche Kacheln aus [mine] sind neu oder gegenüber [base] geändert bzw. verschoben. */
    fun marks(base: List<Tile>, mine: List<Tile>): Map<String, TileMark> {
        val b = Index(base)
        val m = Index(mine)
        val out = HashMap<String, TileMark>()
        for ((id, node) in m.nodes) {
            val old = b[id]
            when {
                old == null -> out[id] = TileMark.ADDED
                old.parent != node.parent || changedFields(old.tile, node.tile) -> out[id] = TileMark.CHANGED
            }
        }
        return out
    }

    // ---- Abgleich ----

    fun merge(base: List<Tile>, mine: List<Tile>, neu: List<Tile>, oldPending: List<PendingTile> = emptyList()): MergeResult {
        val b = Index(base)
        val n = Index(neu)
        val mineIndex = Index(mine)

        // Eigene neue Kacheln, deren id der neue Standard inzwischen selbst verwendet, bekommen eine neue id.
        val used = HashSet<String>().apply {
            addAll(b.nodes.keys); addAll(n.nodes.keys); addAll(mineIndex.nodes.keys)
            oldPending.forEach { p -> collectIds(p.tile, this) }
        }
        val renames = HashMap<String, String>()
        for (id in mineIndex.nodes.keys) {
            if (id !in b && id in n) renames[id] = fresh(id, used)
        }
        val m = if (renames.isEmpty()) mineIndex else Index(renameTree(mine, renames))

        val deleted = b.nodes.keys.filter { it !in m }.toHashSet()
        val added = m.nodes.keys.filter { it !in b }.toHashSet()
        val common = m.nodes.keys.filter { it in b }
        val moved = common.filter { m[it]!!.parent != b[it]!!.parent }.toHashSet()
        val fieldsChanged = common.filter { changedFields(b[it]!!.tile, m[it]!!.tile) }.toHashSet()
        val customized = (moved + fieldsChanged).toHashSet()

        // Kandidaten: alles aus dem neuen Standard außer selbst gelöschten Kacheln, eigene neue Kacheln und gemeinsame
        // Kacheln, die der neue Standard nicht mehr hat. Letztere werden nie in den Baum gesetzt (höchstens geparkt).
        val candidates = LinkedHashSet<String>()
        n.nodes.keys.filterTo(candidates) { it !in deleted }
        m.nodes.keys.filterTo(candidates) { it in added || (it in b && it !in n) }
        val forcedUnplaced = common.filter { it !in n }.toHashSet()

        fun desiredParent(id: String): String = when {
            id in added -> m[id]!!.parent
            id in m && id in b -> when {
                id in moved -> m[id]!!.parent
                id in n -> n[id]!!.parent
                else -> m[id]!!.parent
            }
            else -> n[id]!!.parent
        }

        fun mergedTile(id: String): Tile = when {
            id in added -> m[id]!!.tile
            id in m && id in b && id in n -> applyFields(n[id]!!.tile, b[id]!!.tile, m[id]!!.tile)
            id in m -> m[id]!!.tile
            else -> n[id]!!.tile
        }

        val parentOf = candidates.associateWith { desiredParent(it) }
        val childrenOf = HashMap<String, MutableList<String>>()
        for (id in candidates) childrenOf.getOrPut(parentOf[id]!!) { mutableListOf() } += id

        // Von der Startseite aus erreichbare Kandidaten kommen in den Baum (Eltern vor Kindern, ohne Zyklen).
        val placed = HashSet<String>()
        fun place(parent: String) {
            for (id in childrenOf[parent].orEmpty()) {
                if (id in forcedUnplaced || !placed.add(id)) continue
                place(id)
            }
        }
        place(ROOT)

        fun ordered(parent: String): List<String> {
            val finalKids = childrenOf[parent].orEmpty().filter { it in placed }
            val finalSet = finalKids.toHashSet()
            val list = n.kids(parent).filter { it in finalSet }.toMutableList()
            // Eigene Reihenfolge der gemeinsamen Geschwister übernehmen, falls sie geändert wurde.
            val inBase = b.kids(parent).toHashSet()
            val inMine = m.kids(parent).toHashSet()
            val sharedSlots = list.indices.filter { list[it] in inBase && list[it] in inMine }
            val shared = sharedSlots.map { list[it] }.toHashSet()
            val baseOrder = b.kids(parent).filter { it in shared }
            val mineOrder = m.kids(parent).filter { it in shared }
            if (baseOrder != mineOrder) sharedSlots.forEachIndexed { i, slot -> list[slot] = mineOrder[i] }
            // Eigene neue und hierher verschobene Kacheln hinter ihrem bisherigen Vorgänger einfügen.
            val present = list.toHashSet()
            val rest = finalKids.filter { it !in present }.toHashSet()
            var anchor: String? = null
            for (id in m.kids(parent)) {
                if (id in rest) {
                    val at = if (anchor == null) 0 else list.indexOf(anchor) + 1
                    list.add(at, id)
                    rest.remove(id)
                    anchor = id
                } else if (id in present) {
                    anchor = id
                }
            }
            list += finalKids.filter { it in rest } // Sicherheitsnetz, sollte leer sein
            return list
        }

        fun build(id: String): Tile = normalize(mergedTile(id).copy(children = ordered(id).map { build(it) }))
        val tiles = ordered(ROOT).map { build(it) }

        // Nicht untergebrachte Kacheln: Geparkt wird nur eigene Arbeit (neue oder geänderte Kacheln). Unveränderte
        // Standardkacheln darüber entfallen, der bisherige Pfad steht als Orientierung dabei.
        val unplaced = candidates.filter { it !in placed }
        val keep = unplaced.filter { it in added || it in customized }.toHashSet()

        val taken = HashSet<String>()
        fun buildPending(id: String): Tile {
            taken += id
            val mineOrder = m.kids(id)
            val kids = childrenOf[id].orEmpty().filter { it in keep && it !in taken }
                .sortedBy { k -> mineOrder.indexOf(k).let { if (it < 0) Int.MAX_VALUE else it } }
            return normalize(mergedTile(id).copy(children = kids.mapNotNull { if (it in taken) null else buildPending(it) }))
        }
        val newPending = mutableListOf<PendingTile>()
        // Zuerst echte Wurzeln (Elternteil nicht geparkt), dann Reste aus Zyklen.
        val roots = unplaced.filter { it in keep && parentOf[it]!!.let { p -> p !in keep } } +
            unplaced.filter { it in keep }
        for (id in roots) {
            if (id in taken) continue
            newPending += PendingTile(buildPending(id), originOf(id, m, b))
        }

        // Ältere geparkte Einträge bleiben erhalten; ids, die inzwischen vergeben sind, werden umbenannt.
        val inUse = HashSet<String>()
        tiles.forEach { collectIds(it, inUse) }
        newPending.forEach { collectIds(it.tile, inUse) }
        val keptOld = oldPending.map { p -> p.copy(tile = renameCollisions(p.tile, inUse)) }

        val parkedCount = keep.size
        val changes = added.size + customized.size + deleted.size
        return MergeResult(
            tiles = tiles,
            pending = keptOld + newPending,
            applied = (changes - parkedCount).coerceAtLeast(0),
            parked = parkedCount,
            renamed = renames,
        )
    }

    /** Bisheriger Pfad einer Kachel als Beschriftungen (aus dem eigenen Stand, sonst aus dem Ausgangsstand). */
    private fun originOf(id: String, m: Index, b: Index): List<String> {
        val idx = if (id in m) m else b
        val out = ArrayList<String>()
        var p = idx[id]?.parent ?: ROOT
        val seen = HashSet<String>()
        while (p != ROOT && seen.add(p)) {
            val node = idx[p] ?: break
            out.add(0, node.tile.label)
            p = node.parent
        }
        return out
    }

    // ---- Hilfen ----

    private fun collectIds(t: Tile, into: MutableSet<String>) {
        into += t.id
        t.children.forEach { collectIds(it, into) }
    }

    private fun fresh(id: String, used: MutableSet<String>): String {
        var k = 2
        while ("$id-$k" in used) k++
        return "$id-$k".also { used += it }
    }

    private fun renameTree(tiles: List<Tile>, renames: Map<String, String>): List<Tile> =
        tiles.map { t -> t.copy(id = renames[t.id] ?: t.id, children = renameTree(t.children, renames)) }

    /** Benennt ids in [t] um, die in [inUse] schon vorkommen, und trägt alle ids in [inUse] ein. */
    fun renameCollisions(t: Tile, inUse: MutableSet<String>): Tile {
        val id = if (t.id in inUse) fresh(t.id, inUse) else t.id.also { inUse += it }
        return t.copy(id = id, children = t.children.map { renameCollisions(it, inUse) })
    }

    /**
     * Bringt eine Kachel in die Form, die der Parser beim Einlesen herstellt (ADR 0015, 0017), damit der gespeicherte
     * Stand genau so wieder eingelesen wird. Nötig, wenn eigene Felder und neue Unterkacheln zusammentreffen.
     */
    fun normalize(t: Tile): Tile {
        var label = t.label.trim().replace(Regex("\\s*(…|\\.\\.\\.)$"), "")
        var speak = t.speak
        var text = t.text?.trim()?.ifEmpty { null }
        var sentence = t.sentence?.trim()?.ifEmpty { null }
        if (t.children.isNotEmpty() && sentence != null) {
            text = text ?: sentence
            sentence = null
        }
        if (!speak && t.children.isEmpty()) speak = true
        if (label.isEmpty()) label = text ?: sentence ?: ""
        if (!speak || sentence != null) text = null else if (text == null) text = label
        return t.copy(label = label, speak = speak, text = text, sentence = sentence)
    }
}
