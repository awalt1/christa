package io.github.awalt1.christa.content

/** Höchste Schema-Version, die diese App kennt (ADR 0017). */
const val CURRENT_SCHEMA = 1

/** Der gesamte Inhalt eines Pakets: Personen und Kachelbaum (ADR 0016, 0017). */
data class Content(
    val people: List<Person> = emptyList(),
    val tiles: List<Tile> = emptyList(),
) {
    /** Alle Kacheln des Baums, Tiefe zuerst. */
    fun allTiles(): Sequence<Tile> = sequence {
        suspend fun SequenceScope<Tile>.walk(list: List<Tile>) {
            for (t in list) {
                yield(t)
                walk(t.children)
            }
        }
        walk(tiles)
    }

    /** Alle Bildpfade, auf die Kacheln oder Personen verweisen. */
    fun imagePaths(): Set<String> =
        (allTiles().mapNotNull { it.motif.image } + people.mapNotNull { it.motif.image }).toSet()

    /** Schreibt alle Bildpfade um; liefert [rename] `null`, entfällt das Bild (Platzhalter). */
    fun mapImages(rename: (String) -> String?): Content {
        fun Motif.mapped(): Motif = if (image == null) this else copy(image = rename(image))
        fun Tile.mapped(): Tile = copy(motif = motif.mapped(), children = children.map { it.mapped() })
        return copy(people = people.map { it.copy(motif = it.motif.mapped()) }, tiles = tiles.map { it.mapped() })
    }

    /** Für jeden Bildpfad die id der ersten Person oder Kachel, die ihn verwendet (für neutrale Dateinamen, ADR 0006). */
    fun imageOwners(): Map<String, String> {
        val owners = LinkedHashMap<String, String>()
        people.forEach { p -> p.motif.image?.let { owners.getOrPut(it) { p.id } } }
        allTiles().forEach { t -> t.motif.image?.let { owners.getOrPut(it) { t.id } } }
        return owners
    }

    companion object {
        val EMPTY = Content()
    }
}

/** Motiv einer Kachel oder Person: Bild oder ein bis drei Emojis (ADR 0007). Beides leer heißt Platzhalter. */
data class Motif(
    val image: String? = null,
    val emoji: String? = null,
) {
    val isEmpty: Boolean get() = image == null && emoji == null

    companion object {
        val NONE = Motif()
    }
}

/** Filter `only` (ADR 0016). */
enum class Only(val yaml: String) {
    HUMANS("humans"),
    ANIMALS("animals"),
    ;

    fun matches(person: Person): Boolean = when (this) {
        HUMANS -> !person.animal
        ANIMALS -> person.animal
    }

    companion object {
        fun fromYaml(value: String): Only? = entries.firstOrNull { it.yaml == value }
    }
}

/**
 * Eine Kachel (ADR 0017).
 *
 * @property text gesprochener Baustein; `null` bei Themenkacheln (`speak = false`) und Kacheln mit [sentence].
 * @property sentence ganzer Satz, der den Pfadsatz ersetzt (nur ohne Unterkacheln).
 * @property speak `false`: wird nicht gesprochen und gehört nicht zum Satz (nur mit Unterkacheln, ADR 0015).
 * @property color Rahmenfarbe als 0xRRGGBB, `null` für die Standardfarbe (ADR 0020).
 */
data class Tile(
    val id: String,
    val label: String,
    val text: String? = null,
    val sentence: String? = null,
    val speak: Boolean = true,
    val motif: Motif = Motif.NONE,
    val color: Int? = null,
    val only: Only? = null,
    val children: List<Tile> = emptyList(),
) {
    val hasChildren: Boolean get() = children.isNotEmpty()
}

/**
 * Eine Person oder ein Tier aus der zentralen Liste (ADR 0016).
 * [dative] und [accusative] sind immer gesetzt (Standard: [name]).
 */
data class Person(
    val id: String,
    val name: String,
    val dative: String = name,
    val accusative: String = name,
    val animal: Boolean = false,
    val motif: Motif = Motif.NONE,
)
