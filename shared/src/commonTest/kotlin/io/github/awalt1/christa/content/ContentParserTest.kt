package io.github.awalt1.christa.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContentParserTest {
    @Test
    fun testContentParsesWithoutWarnings() {
        val r = parseOk(TEST_YAML)
        assertEquals(emptyList(), r.warnings)
        assertEquals(2, r.content.people.size)
        assertEquals(2, r.content.tiles.size)
        val food = r.content.tiles[0]
        assertFalse(food.speak)
        assertNull(food.text)
        assertEquals(0x43A047, food.color)
        assertEquals("unserem Hund", r.content.people[1].dative)
        assertEquals("Oma", r.content.people[0].accusative)
        assertTrue(r.content.people[1].animal)
    }

    @Test
    fun errors() {
        assertTrue(parseError("tiles: [").message.startsWith("YAML nicht lesbar"))
        assertTrue(parseError("tiles: []").message.contains("schema"))
        assertTrue(parseError("schema: zwei\ntiles: []").message.contains("ganze Zahl"))
        assertTrue(parseError("schema: 2\ntiles: []").message.contains("neuer"))
        assertTrue(parseError("schema: 1").message.contains("tiles"))
        assertTrue(parseError("schema: 1\ntiles: hallo").message.contains("tiles"))
        assertTrue(parseError("- a\n- b").message.contains("Zuordnung"))
    }

    @Test
    fun emptyContentIsValid() {
        val r = parseOk("schema: 1\ntiles: []")
        assertTrue(r.content.tiles.isEmpty())
        assertTrue(r.content.people.isEmpty())
        assertEquals(emptyList(), r.warnings)
    }

    @Test
    fun lenientTileRules() {
        val r = parseOk(
            """
            schema: 1
            extra: 1
            tiles:
              - id: a
                label: Nur Label
                emoji: "🙂"
              - id: a
                text: Nur Text
                emoji: "🙂"
              - label: Thema ohne Kinder
                speak: false
                emoji: "🙂"
              - id: c
                label: Beides
                text: x
                sentence: Satz.
                emoji: "🙂"
                children:
                  - id: c1
                    label: Kind
                    text: Kind.
                    image: images/a.png
                    emoji: "🙂"
              - id: d
                label: Farbe und Filter…
                text: d
                color: "rot"
                only: aliens
              - id: E
                label: Pfad
                text: e
                image: ../geheim.png
              - id: f
                label: Viele
                text: f
                emoji: "🙂🙂🙂🙂 abc"
            """.trimIndent(),
        )
        val t = r.content.tiles
        val w = r.warnings.joinToString("\n") { it.message }
        assertTrue(w.contains("Unbekannter Schlüssel „extra“"), w)
        assertEquals("Nur Label", t[0].text) // text fehlt → label wird gesprochen
        assertEquals("Nur Text", t[1].label) // label fehlt → text wird angezeigt
        assertTrue(t[1].id != "a") // doppelte id → neue
        assertTrue(t[2].speak) // speak: false ohne children wird ignoriert
        assertEquals("Thema ohne Kinder", t[2].text)
        assertNull(t[3].sentence) // children gewinnt
        assertEquals("images/a.png", t[3].children[0].motif.image) // Bild hat Vorrang
        assertNull(t[3].children[0].motif.emoji)
        assertEquals("Farbe und Filter", t[4].label) // „…“ entfernt
        assertNull(t[4].color)
        assertNull(t[4].only)
        assertTrue(t[5].id != "E") // ungültige id
        assertNull(t[5].motif.image) // ../ abgelehnt
        assertEquals("🙂🙂🙂", t[6].motif.emoji)
        assertTrue(w.contains("anderer Text"), w)
        assertTrue(w.contains("Mehr als drei"), w)
        assertTrue(w.contains("kein Motiv"), w)
        // Alle ids eindeutig
        val ids = r.content.allTiles().map { it.id }.toList()
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun peopleRules() {
        val r = parseOk(
            """
            schema: 1
            people:
              - id: x
                name: Anna
              - id: x
                name: Bert
              - name: ""
              - name: Carla
                animal: vielleicht
            tiles: []
            """.trimIndent(),
        )
        val p = r.content.people
        assertEquals(listOf("Anna", "Bert", "Carla"), p.map { it.name })
        assertEquals(3, p.map { it.id }.toSet().size)
        assertFalse(p[2].animal)
        assertTrue(r.warnings.any { it.message.contains("ohne „name“") })
    }

    @Test
    fun imagePathNormalization() {
        assertEquals("images/a/b.png", ContentParser.normalizeImagePath("images\\a\\b.png"))
        assertEquals("images/b.png", ContentParser.normalizeImagePath("./images//b.png"))
        assertNull(ContentParser.normalizeImagePath("/etc/passwd"))
        assertNull(ContentParser.normalizeImagePath("C:/x.png"))
        assertNull(ContentParser.normalizeImagePath("images/../../x.png"))
    }

    @Test
    fun writerRoundTrip() {
        val original = parseOk(TEST_YAML).content
        val yaml = ContentWriter.write(original, exported = "2026-12-07T10:00:00Z", appVersion = "0.1.0")
        val again = parseOk(yaml)
        assertEquals(emptyList(), again.warnings, yaml)
        assertEquals(original, again.content)
    }

    @Test
    fun writerQuotesWhatYamlWouldMisread() {
        assertEquals("\"{name}\"", ContentWriter.quote("{name}"))
        assertEquals("\"true\"", ContentWriter.quote("true"))
        assertEquals("\"12\"", ContentWriter.quote("12"))
        assertEquals("\"a: b\"", ContentWriter.quote("a: b"))
        assertEquals("\"#1\"", ContentWriter.quote("#1"))
        assertEquals("Ich habe Durst.", ContentWriter.quote("Ich habe Durst."))
        assertEquals("Essen & Trinken", ContentWriter.quote("Essen & Trinken"))
    }

    @Test
    fun emojiSplit() {
        assertEquals(listOf("🍵", "🍋"), Emoji.split("🍵🍋").emojis)
        assertEquals(1, Emoji.split("👨‍👩‍👧").emojis.size)
        assertEquals(1, Emoji.split("👍🏽").emojis.size)
        assertEquals(1, Emoji.split("🇩🇪").emojis.size)
        assertEquals(2, Emoji.split("🇩🇪🇦🇹").emojis.size)
        assertEquals(1, Emoji.split("🍽️").emojis.size)
        assertEquals(1, Emoji.split("1️⃣").emojis.size)
        assertTrue(Emoji.split("Tee").hadOtherText)
        assertEquals("1F37D", Emoji.hexcode("🍽️"))
        assertEquals("0031-20E3", Emoji.hexcode("1️⃣"))
        assertEquals("0031-FE0F-20E3", Emoji.hexcode("1️⃣", keepVariationSelector = true))
        assertEquals("1F468-200D-1F469-200D-1F467", Emoji.hexcode("👨‍👩‍👧"))
    }
}
