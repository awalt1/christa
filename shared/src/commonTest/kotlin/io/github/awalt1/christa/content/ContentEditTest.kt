package io.github.awalt1.christa.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContentEditTest {
    private val content = parseOk(TEST_YAML).content

    @Test
    fun levelAndReplace() {
        assertEquals(listOf("thirst", "coffee", "tea"), ContentEdit.level(content, listOf("food"))!!.map { it.id })
        assertEquals(listOf("coffee-milk"), ContentEdit.level(content, listOf("food", "coffee"))!!.map { it.id })
        assertNull(ContentEdit.level(content, listOf("gibt-es-nicht")))
    }

    @Test
    fun upsertMoveDelete() {
        val t = Tile(id = "water", label = "Wasser", text = "Ein Glas Wasser, bitte.", motif = Motif(emoji = "💧"))
        var c = ContentEdit.upsert(content, listOf("food"), t)
        assertEquals(listOf("thirst", "coffee", "tea", "water"), ContentEdit.level(c, listOf("food"))!!.map { it.id })
        c = ContentEdit.move(c, listOf("food"), "water", -3)
        assertEquals(listOf("water", "thirst", "coffee", "tea"), ContentEdit.level(c, listOf("food"))!!.map { it.id })
        c = ContentEdit.move(c, listOf("food"), "water", -1) // schon vorn: unverändert
        assertEquals("water", ContentEdit.level(c, listOf("food"))!![0].id)
        c = ContentEdit.upsert(c, listOf("food"), t.copy(label = "Wasser!"))
        assertEquals("Wasser!", ContentEdit.level(c, listOf("food"))!![0].label)
        c = ContentEdit.delete(c, listOf("food"), "water")
        assertEquals(content, c)
        // Der Editor-Stand übersteht Schreiben und Lesen ohne Warnungen.
        assertEquals(emptyList(), parseOk(ContentWriter.write(c)).warnings)
    }

    @Test
    fun newIds() {
        assertEquals("kaffee-mit-milch", ContentEdit.newId(content, "Kaffee mit Milch"))
        assertEquals("coffee-2", ContentEdit.newId(content, "Coffee"))
        assertEquals("gruesse-an-person", ContentEdit.newId(content, "Grüße an {name}"))
        assertEquals("kachel", ContentEdit.newId(content, "…"))
        assertEquals(5, ContentEdit.countDescendants(content.tiles[0])) // Durst, Kaffee (+1), Tee (+1)
    }
}
