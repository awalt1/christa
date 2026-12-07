package io.github.awalt1.christa.content

/** Platzhalter für Personen (ADR 0016, 0017). */
object Placeholders {
    private val ANY = Regex("\\{(name|dative|accusative)\\}")

    fun contains(text: String?): Boolean = text != null && ANY.containsMatchIn(text)

    /** Setzt die Formen der Person ein. Ohne Person bleibt der Text unverändert. */
    fun fill(text: String, person: Person?): String {
        if (person == null) return text
        return ANY.replace(text) {
            when (it.groupValues[1]) {
                "name" -> person.name
                "dative" -> person.dative
                else -> person.accusative
            }
        }
    }
}

/**
 * Eine Kachel, wie sie auf dem Bildschirm erscheint: nach dem Einsetzen der Personen und dem Filter `only`.
 *
 * @property person die auf diesem Zweig gewählte Person (bei erzeugten Kacheln die erzeugende Person).
 * @property key eindeutige Kennung, aus der id der Kachel und ggf. der Person abgeleitet (ADR 0016).
 * @property displayLabel Beschriftung, bei weiterführenden Kacheln mit „…“ (ADR 0018).
 * @property opensLevel `true`, wenn die Kachel sichtbare Unterkacheln hat.
 */
data class VisibleTile(
    val tile: Tile,
    val person: Person?,
    val key: String,
    val displayLabel: String,
    val motif: Motif,
    val opensLevel: Boolean,
) {
    /** Gesprochener Baustein mit eingesetzter Person, `null` bei Themenkacheln oder Kacheln mit `sentence`. */
    val spokenText: String? get() = tile.text?.let { Placeholders.fill(it, person) }

    /** Ganzer Satz mit eingesetzter Person, falls die Kachel einen hat. */
    val spokenSentence: String? get() = tile.sentence?.let { Placeholders.fill(it, person) }
}

/**
 * Berechnet die sichtbaren Kacheln einer Ebene (ADR 0016, 0018).
 *
 * - Ist auf dem Pfad noch keine Person gewählt, wird eine Musterkachel (Platzhalter in `label` oder `text`)
 *   einmal je passender Person aufgefächert, in der Reihenfolge der Personenliste.
 * - Im Zweig einer gewählten Person blendet `only` Kacheln ein oder aus.
 * - Kacheln mit Unterkacheln, von denen keine sichtbar bleibt, verschwinden.
 */
class TileTree(private val content: Content) {
    private val emptyCache = HashMap<Pair<String, String?>, Boolean>()

    val people: List<Person> get() = content.people

    fun visible(tiles: List<Tile>, person: Person?): List<VisibleTile> {
        val out = ArrayList<VisibleTile>(tiles.size)
        for (tile in tiles) {
            if (person == null && isPattern(tile)) {
                for (p in content.people) {
                    if (tile.only != null && !tile.only.matches(p)) continue
                    make(tile, p, generated = true)?.let(out::add)
                }
            } else {
                if (person != null && tile.only != null && !tile.only.matches(person)) continue
                // Platzhalter im Satz ohne Person auf dem Pfad: nicht anzeigen (ADR 0016).
                if (person == null && Placeholders.contains(tile.sentence)) continue
                make(tile, person, generated = false)?.let(out::add)
            }
        }
        return out
    }

    private fun make(tile: Tile, person: Person?, generated: Boolean): VisibleTile? {
        val opens = tile.hasChildren
        if (opens && !hasVisibleChildren(tile, person)) return null
        val label = Placeholders.fill(tile.label, person)
        val motif = if (generated && person != null && !person.motif.isEmpty) person.motif else tile.motif
        return VisibleTile(
            tile = tile,
            person = person,
            key = if (generated && person != null) "${tile.id}@${person.id}" else tile.id,
            displayLabel = if (opens) withEllipsis(label) else label,
            motif = motif,
            opensLevel = opens,
        )
    }

    fun hasVisibleChildren(tile: Tile, person: Person?): Boolean =
        emptyCache.getOrPut(tile.id to person?.id) { visible(tile.children, person).isNotEmpty() }

    companion object {
        /** „…“ mit geschütztem Leerzeichen, damit es beim Umbruch beim letzten Wort bleibt (ADR 0018). */
        fun withEllipsis(label: String): String = if (label.isEmpty()) "…" else "$label …"

        fun isPattern(tile: Tile): Boolean = Placeholders.contains(tile.label) || Placeholders.contains(tile.text)
    }
}
