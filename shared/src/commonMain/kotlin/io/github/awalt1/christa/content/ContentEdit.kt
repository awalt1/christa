package io.github.awalt1.christa.content

/**
 * Änderungen am Kachelbaum für den Editor. Unveränderlich: Jede Funktion liefert einen neuen Inhalt.
 * Eine Ebene wird über die ids der Kacheln von der Startseite aus adressiert (leere Liste = Startseite).
 */
object ContentEdit {
    /** Kacheln der Ebene unter [path], oder `null`, wenn es den Pfad nicht mehr gibt. */
    fun level(content: Content, path: List<String>): List<Tile>? {
        var list = content.tiles
        for (id in path) list = list.firstOrNull { it.id == id }?.children ?: return null
        return list
    }

    /** Ersetzt die Kacheln der Ebene unter [path]. */
    fun replaceLevel(content: Content, path: List<String>, newList: List<Tile>): Content {
        fun walk(list: List<Tile>, rest: List<String>): List<Tile> =
            if (rest.isEmpty()) newList else list.map { if (it.id == rest[0]) it.copy(children = walk(it.children, rest.drop(1))) else it }
        return content.copy(tiles = walk(content.tiles, path))
    }

    fun upsert(content: Content, path: List<String>, tile: Tile): Content {
        val list = level(content, path) ?: return content
        val i = list.indexOfFirst { it.id == tile.id }
        return replaceLevel(content, path, if (i < 0) list + tile else list.toMutableList().also { it[i] = tile })
    }

    fun delete(content: Content, path: List<String>, id: String): Content {
        val list = level(content, path) ?: return content
        return replaceLevel(content, path, list.filter { it.id != id })
    }

    fun move(content: Content, path: List<String>, id: String, delta: Int): Content {
        val list = level(content, path)?.toMutableList() ?: return content
        val i = list.indexOfFirst { it.id == id }
        val j = i + delta
        if (i < 0 || j !in list.indices) return content
        list.add(j, list.removeAt(i))
        return replaceLevel(content, path, list)
    }

    /** Anzahl aller Kacheln unterhalb (für die Rückfrage beim Löschen). */
    fun countDescendants(tile: Tile): Int = tile.children.sumOf { 1 + countDescendants(it) }

    /** Neue, im ganzen Inhalt eindeutige id aus der Beschriftung (Kleinbuchstaben, Ziffern, `-`). */
    fun newId(content: Content, label: String): String {
        val used = content.allTiles().map { it.id }.toHashSet()
        val base = slug(label).ifEmpty { "kachel" }.take(40).trim('-')
        if (base !in used) return base
        var n = 2
        while ("$base-$n" in used) n++
        return "$base-$n"
    }

    fun slug(s: String): String = s.lowercase()
        .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
        .replace(Regex("\\{(name|dative|accusative)\\}"), "person")
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
}
