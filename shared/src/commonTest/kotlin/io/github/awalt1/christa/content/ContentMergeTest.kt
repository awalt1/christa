package io.github.awalt1.christa.content

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/** Abgleich eigener Änderungen mit einem neuen Standard (ADR 0032). */
class ContentMergeTest {

    // ---- Bausteine ----

    /** Aussage oder Satzanfang (mit Unterkacheln). */
    private fun t(id: String, vararg kids: Tile, label: String = id.uppercase(), text: String = "$id.") =
        Tile(id = id, label = label, text = text, children = kids.toList())

    /** Themenkachel ohne Sprachausgabe. */
    private fun topic(id: String, vararg kids: Tile) =
        Tile(id = id, label = id.uppercase(), speak = false, children = kids.toList())

    private fun ids(tiles: List<Tile>): List<String> = tiles.flatMap { listOf(it.id) + ids(it.children) }

    private fun find(tiles: List<Tile>, id: String): Tile? {
        for (t in tiles) {
            if (t.id == id) return t
            find(t.children, id)?.let { return it }
        }
        return null
    }

    private fun kidsOf(tiles: List<Tile>, id: String?): List<String> =
        (if (id == null) tiles else find(tiles, id)!!.children).map { it.id }

    private fun mergeChecked(base: List<Tile>, mine: List<Tile>, neu: List<Tile>, old: List<PendingTile> = emptyList()): MergeResult {
        val r = ContentMerge.merge(base, mine, neu, old)
        val problems = MergeCheck.verify(base, mine, r, old)
        assertEquals(emptyList(), problems, problems.joinToString("\n"))
        return r
    }

    private val base = listOf(
        topic("food", t("thirst"), t("coffee", t("milk")), t("tea")),
        topic("family", t("hello"), t("bye")),
    )

    // ---- Grundgesetze ----

    @Test
    fun withoutOwnChangesTheNewDefaultComesThrough() {
        val neu = listOf(topic("food", t("tea"), t("water")), topic("care", t("cold")))
        val r = mergeChecked(base, base, neu)
        assertEquals(neu, r.tiles)
        assertEquals(emptyList(), r.pending)
        assertEquals(0, r.parked)
    }

    @Test
    fun unchangedDefaultKeepsOwnState() {
        val mine = listOf(
            topic("family", t("bye", label = "Tschüss!"), t("mine-1")),
            topic("food", t("tea"), t("coffee", t("milk"), t("sugar")), t("cake")),
        )
        val r = mergeChecked(base, mine, base)
        assertEquals(mine, r.tiles)
        assertEquals(emptyList(), r.pending)
    }

    @Test
    fun reloadingTwiceChangesNothing() {
        val mine = listOf(topic("food", t("thirst"), t("coffee", t("milk"), t("oat")), t("tea", label = "Tee!")), topic("family", t("hello")))
        val neu = listOf(topic("food", t("coffee", t("milk")), t("water"), t("tea")), topic("family", t("hello"), t("bye")))
        val first = mergeChecked(base, mine, neu)
        val second = mergeChecked(neu, first.tiles, neu, first.pending)
        assertEquals(first.tiles, second.tiles)
        assertEquals(first.pending, second.pending)
    }

    // ---- Neue Kacheln ----

    @Test
    fun ownTileIsInsertedBehindItsPredecessor() {
        val mine = listOf(topic("food", t("thirst"), t("juice"), t("coffee", t("milk")), t("tea")), base[1])
        val neu = listOf(topic("food", t("thirst"), t("water"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("thirst", "juice", "water", "coffee", "tea"), kidsOf(r.tiles, "food"))
    }

    @Test
    fun ownTileAtTheStartStaysAtTheStart() {
        val mine = listOf(topic("food", t("juice"), t("thirst"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, base)
        assertEquals(listOf("juice", "thirst", "coffee", "tea"), kidsOf(r.tiles, "food"))
    }

    @Test
    fun ownSubtreeIsKeptWhole() {
        val mine = base + topic("garden", t("roses", t("red"), t("white")), t("lawn"))
        val neu = base + topic("care", t("cold"))
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("food", "family", "garden", "care"), kidsOf(r.tiles, null))
        assertEquals(mine[2], find(r.tiles, "garden"))
    }

    @Test
    fun ownTileUnderRemovedParentIsParked() {
        val mine = listOf(topic("food", t("thirst"), t("coffee", t("milk"), t("oat", label = "Hafermilch"))), base[1])
        val neu = listOf(topic("food", t("thirst"), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(null, find(r.tiles, "oat"))
        assertEquals(listOf("oat"), r.pending.map { it.tile.id })
        assertEquals(listOf("FOOD", "COFFEE"), r.pending[0].origin)
        assertEquals("Hafermilch", r.pending[0].tile.label)
        assertEquals(1, r.parked)
    }

    @Test
    fun ownTileWithIdNowUsedByTheDefaultIsRenamed() {
        val mine = listOf(topic("food", t("thirst"), t("coffee", t("milk")), t("tea"), t("water", label = "Mein Wasser")), base[1])
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk")), t("tea")), topic("family", t("hello"), t("bye"), t("water")))
        val r = mergeChecked(base, mine, neu)
        assertEquals("Mein Wasser", find(r.tiles, "water-2")!!.label)
        assertEquals("WATER", find(r.tiles, "water")!!.label)
        assertEquals("food", r.tiles.first { "water-2" in ids(listOf(it)) }.id)
        assertEquals(mapOf("water" to "water-2"), r.renamed)
    }

    // ---- Bearbeitungen ----

    @Test
    fun renamedTileGetsOtherFieldsFromTheNewDefault() {
        val mine = listOf(topic("food", t("thirst", label = "Durst!"), t("coffee", t("milk")), t("tea")), base[1])
        val neu = listOf(topic("food", t("thirst", text = "Ich habe großen Durst.").copy(color = 0x43A047), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        val thirst = find(r.tiles, "thirst")!!
        assertEquals("Durst!", thirst.label)
        assertEquals("Ich habe großen Durst.", thirst.text)
        assertEquals(0x43A047, thirst.color)
    }

    @Test
    fun ownChangeWinsWhenTheDefaultChangedTheSameField() {
        val mine = listOf(topic("food", t("thirst", label = "Meins"), t("coffee", t("milk")), t("tea")), base[1])
        val neu = listOf(topic("food", t("thirst", label = "Neu"), t("coffee", t("milk")), t("tea")), base[1])
        assertEquals("Meins", find(mergeChecked(base, mine, neu).tiles, "thirst")!!.label)
    }

    @Test
    fun addedImageIsKept() {
        val img = Motif(image = "images/tea.jpg")
        val mine = listOf(topic("food", t("thirst"), t("coffee", t("milk")), t("tea").copy(motif = img)), base[1])
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk")), t("tea").copy(motif = Motif(emoji = "🍵"))), base[1])
        assertEquals(img, find(mergeChecked(base, mine, neu).tiles, "tea")!!.motif)
    }

    @Test
    fun changedTileRemovedFromTheDefaultIsParked() {
        val mine = listOf(topic("food", t("thirst"), t("coffee", t("milk")), t("tea", label = "Mein Tee")), base[1])
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk"))), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(null, find(r.tiles, "tea"))
        assertEquals("Mein Tee", r.pending.single().tile.label)
    }

    @Test
    fun unchangedTileRemovedFromTheDefaultIsGone() {
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk"))), base[1])
        val mine = listOf(topic("food", t("thirst", label = "Durst!"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(null, find(r.tiles, "tea"))
        assertEquals(emptyList(), r.pending)
    }

    @Test
    fun removedParentWithChangedChildParksOnlyWhatIsOwn() {
        // Das Thema „family“ entfällt im neuen Standard; eine Kachel darin wurde umbenannt, eine nicht.
        val mine = listOf(base[0], topic("family", t("hello", label = "Hallo!"), t("bye")))
        val neu = listOf(base[0])
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("hello"), r.pending.map { it.tile.id })
        assertEquals(listOf("FAMILY"), r.pending[0].origin)
    }

    @Test
    fun sentenceTileThatGainsChildrenStaysReadable() {
        val base = listOf(topic("food", t("tea")))
        val mine = listOf(topic("food", Tile("tea", "Tee", sentence = "Einen Tee, bitte.")))
        val neu = listOf(topic("food", t("tea", t("mint"))))
        val r = mergeChecked(base, mine, neu)
        val tea = find(r.tiles, "tea")!!
        assertEquals(null, tea.sentence)
        assertEquals("Einen Tee, bitte.", tea.text)
        assertEquals(listOf("mint"), tea.children.map { it.id })
    }

    // ---- Verschieben, Löschen, Reihenfolge ----

    @Test
    fun movedTileIsMovedInTheNewDefault() {
        val mine = listOf(topic("food", t("coffee", t("milk")), t("tea")), topic("family", t("hello"), t("thirst"), t("bye")))
        val neu = listOf(topic("food", t("thirst", label = "Neuer Durst"), t("water"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("hello", "thirst", "bye"), kidsOf(r.tiles, "family"))
        assertEquals(listOf("water", "coffee", "tea"), kidsOf(r.tiles, "food"))
        assertEquals("Neuer Durst", find(r.tiles, "thirst")!!.label)
    }

    @Test
    fun movedAndRenamedTileKeepsBoth() {
        val mine = listOf(topic("food", t("coffee", t("milk")), t("tea")), topic("family", t("hello"), t("bye"), t("thirst", label = "Durst!")))
        val r = mergeChecked(base, mine, base)
        assertEquals(listOf("hello", "bye", "thirst"), kidsOf(r.tiles, "family"))
        assertEquals("Durst!", find(r.tiles, "thirst")!!.label)
    }

    @Test
    fun tileMovedIntoRemovedParentIsParked() {
        val mine = listOf(topic("food", t("thirst"), t("tea"), t("coffee", t("milk"), t("hello"))), topic("family", t("bye")))
        val neu = listOf(topic("food", t("thirst"), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(null, find(r.tiles, "hello"))
        assertTrue("hello" in r.pending.flatMap { ids(listOf(it.tile)) })
    }

    @Test
    fun ownTileUnderMovedParentFollowsIt() {
        val mine = listOf(topic("food", t("thirst"), t("tea")), topic("family", t("hello"), t("bye"), t("coffee", t("milk"), t("oat"))))
        val r = mergeChecked(base, mine, base)
        assertEquals(listOf("milk", "oat"), kidsOf(r.tiles, "coffee"))
        assertEquals(listOf("hello", "bye", "coffee"), kidsOf(r.tiles, "family"))
    }

    @Test
    fun deletedTileStaysDeletedWithWhatTheDefaultAddedBelow() {
        val mine = listOf(topic("food", t("thirst"), t("tea")), base[1])
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk"), t("sugar")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(null, find(r.tiles, "coffee"))
        assertEquals(null, find(r.tiles, "sugar"))
        assertEquals(emptyList(), r.pending)
    }

    @Test
    fun ownOrderIsAppliedAndNewDefaultTilesKeepTheirSlot() {
        val mine = listOf(topic("food", t("tea"), t("coffee", t("milk")), t("thirst")), base[1])
        val neu = listOf(topic("food", t("thirst"), t("water"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("tea", "water", "coffee", "thirst"), kidsOf(r.tiles, "food"))
    }

    @Test
    fun defaultOrderComesThroughWithoutOwnReordering() {
        val neu = listOf(base[1], topic("food", t("tea"), t("thirst"), t("coffee", t("milk"))))
        val mine = listOf(topic("food", t("thirst", label = "x"), t("coffee", t("milk")), t("tea")), base[1])
        val r = mergeChecked(base, mine, neu)
        assertEquals(listOf("family", "food"), kidsOf(r.tiles, null))
        assertEquals(listOf("tea", "thirst", "coffee"), kidsOf(r.tiles, "food"))
    }

    @Test
    fun crossedMovesDoNotLoseOrDuplicateTiles() {
        // Selbst „coffee“ unter „tea“ verschoben, der Standard verschiebt „tea“ unter „coffee“: ein Kreis.
        val mine = listOf(topic("food", t("thirst"), t("tea", t("coffee", t("milk")))), base[1])
        val neu = listOf(topic("food", t("thirst"), t("coffee", t("milk"), t("tea"))), base[1])
        val r = mergeChecked(base, mine, neu)
        val everywhere = ids(r.tiles) + r.pending.flatMap { ids(listOf(it.tile)) }
        assertEquals(everywhere.size, everywhere.toSet().size)
        assertTrue("coffee" in everywhere)
    }

    // ---- Geparkte Einträge ----

    @Test
    fun earlierParkedEntriesStayAndAreRenamedOnCollision() {
        val old = listOf(PendingTile(t("water", label = "Altes Wasser"), listOf("FOOD")))
        val neu = listOf(topic("food", t("thirst"), t("water")), base[1])
        val r = mergeChecked(base, base, neu, old)
        assertEquals(listOf("water-2"), r.pending.map { it.tile.id })
        assertEquals("Altes Wasser", r.pending[0].tile.label)
    }

    @Test
    fun pendingCodecRoundTrip() {
        val p = listOf(
            PendingTile(t("oat", t("cold"), label = "Hafer: \"kalt\" # 1"), listOf("Essen", "Kaffee")),
            PendingTile(t("cake"), emptyList()),
        )
        assertEquals(p, PendingCodec.parse(PendingCodec.write(p)))
        assertEquals(emptyList(), PendingCodec.parse(PendingCodec.write(emptyList())))
        assertEquals(null, PendingCodec.parse("tiles: ["))
    }

    // ---- Kennzeichen ----

    @Test
    fun marksShowOwnAndChangedTiles() {
        val mine = listOf(topic("food", t("thirst", label = "x"), t("coffee", t("milk"), t("oat")), t("tea")), topic("family", t("bye"), t("hello")))
        val marks = ContentMerge.marks(base, mine)
        assertEquals(mapOf("thirst" to TileMark.CHANGED, "oat" to TileMark.ADDED), marks)
        val moved = listOf(topic("food", t("thirst"), t("coffee", t("milk"))), topic("family", t("hello"), t("bye"), t("tea")))
        assertEquals(mapOf("tea" to TileMark.CHANGED), ContentMerge.marks(base, moved))
    }

    // ---- Zufallstests ----

    @Test
    fun randomizedMergesKeepAllOwnWorkAndProduceValidTrees() {
        var parked = 0
        var renamed = 0
        var applied = 0
        repeat(RUNS) { run ->
            val seed = 1000L + run
            try {
                val r = randomRun(Random(seed))
                if (r.parked > 0) parked++
                if (r.renamed.isNotEmpty()) renamed++
                if (r.applied > 0) applied++
            } catch (e: Throwable) {
                fail("Zufallstest mit Startwert $seed: ${e.message}", e)
            }
        }
        // Die Läufe sollen die schwierigen Fälle auch wirklich treffen.
        assertTrue(parked > RUNS / 20, "zu selten geparkt: $parked")
        assertTrue(renamed > RUNS / 100, "zu selten umbenannt: $renamed")
        assertTrue(applied > RUNS / 2, "zu selten übernommen: $applied")
    }

    private fun randomRun(rnd: Random): MergeResult {
        val gen = Gen(rnd)
        val base = valid(gen.tree())
        val mine = valid(gen.edit(base, "m", rounds = rnd.nextInt(0, 12)))
        val neu = valid(gen.edit(base, "n", rounds = rnd.nextInt(0, 12), steal = ids(mine).filter { find(base, it) == null }))

        val r = ContentMerge.merge(base, mine, neu)
        val problems = MergeCheck.verify(base, mine, r)
        if (problems.isNotEmpty()) error(problems.joinToString("; "))

        // Grundgesetze
        assertEquals(neu, ContentMerge.merge(base, base, neu).tiles, "ohne eigene Änderungen")
        val same = ContentMerge.merge(base, mine, base)
        assertEquals(mine, same.tiles, "unveränderter Standard")
        assertEquals(emptyList(), same.pending, "unveränderter Standard parkt nichts")
        val again = ContentMerge.merge(neu, r.tiles, neu, r.pending)
        assertEquals(r.tiles, again.tiles, "zweites Neuladen")
        assertEquals(r.pending, again.pending, "zweites Neuladen")
        return r
    }

    /** Wie nach dem Speichern und erneuten Einlesen (ein gültiger, normalisierter Stand). */
    private fun valid(tiles: List<Tile>): List<Tile> {
        val r = ContentParser.parse(ContentWriter.write(Content(tiles = tiles)))
        return (r as ParseResult.Ok).content.tiles
    }

    /** Zufällige Bäume und Bearbeitungen. */
    private class Gen(val rnd: Random) {
        private var counter = 0
        private val words = listOf("Kaffee", "Tee", "Hallo", "Durst: groß", "Ja # nein", "\"Zitat\"", "Ö-Laut", "a/b", "1", "true")

        fun word() = words[rnd.nextInt(words.size)] + if (rnd.nextBoolean()) " ${rnd.nextInt(100)}" else ""

        fun tile(prefix: String, depth: Int): Tile {
            val id = "$prefix${++counter}"
            val kids = if (depth < 3 && rnd.nextInt(3) == 0) List(rnd.nextInt(1, 5)) { tile(prefix, depth + 1) } else emptyList()
            return when {
                kids.isNotEmpty() && rnd.nextBoolean() -> Tile(id, word(), speak = false, children = kids, motif = Motif(emoji = "💬"))
                rnd.nextInt(5) == 0 && kids.isEmpty() -> Tile(id, word(), sentence = word() + ".")
                else -> Tile(id, word(), text = word(), children = kids, color = if (rnd.nextBoolean()) 0x607D8B else null)
            }
        }

        fun tree(): List<Tile> = List(rnd.nextInt(1, 6)) { tile("b", 0) }

        fun allIds(tiles: List<Tile>): List<String> = tiles.flatMap { listOf(it.id) + allIds(it.children) }

        fun remove(tiles: List<Tile>, id: String): Pair<List<Tile>, Tile?> {
            var removed: Tile? = null
            fun walk(list: List<Tile>): List<Tile> = list.mapNotNull { t ->
                if (t.id == id) { removed = t; null } else t.copy(children = walk(t.children))
            }
            return walk(tiles) to removed
        }

        fun insert(tiles: List<Tile>, parent: String?, tile: Tile): List<Tile> {
            fun into(list: List<Tile>): List<Tile> = list.toMutableList().also { it.add(rnd.nextInt(it.size + 1), tile) }
            if (parent == null) return into(tiles)
            fun walk(list: List<Tile>): List<Tile> = list.map { t ->
                if (t.id == parent) t.copy(children = into(t.children)) else t.copy(children = walk(t.children))
            }
            return walk(tiles)
        }

        fun update(tiles: List<Tile>, id: String, f: (Tile) -> Tile): List<Tile> =
            tiles.map { t -> if (t.id == id) f(t) else t.copy(children = update(t.children, id, f)) }

        fun edit(start: List<Tile>, prefix: String, rounds: Int, steal: List<String> = emptyList()): List<Tile> {
            var tiles = start
            repeat(rounds) {
                val all = allIds(tiles)
                if (all.isEmpty()) {
                    tiles = listOf(tile(prefix, 0))
                    return@repeat
                }
                val pick = all[rnd.nextInt(all.size)]
                tiles = when (rnd.nextInt(9)) {
                    0, 1 -> {
                        // Neue Kachel, im Standard manchmal mit einer id, die der eigene Stand schon verwendet.
                        val t = tile(prefix, 2).let { if (steal.isNotEmpty() && rnd.nextInt(3) == 0) it.copy(id = steal.random(rnd)) else it }
                        if (t.id in all) tiles else insert(tiles, if (rnd.nextInt(4) == 0) null else pick, t)
                    }
                    2 -> remove(tiles, pick).first
                    3 -> {
                        val (rest, moved) = remove(tiles, pick)
                        val targets = allIds(rest)
                        if (moved == null) tiles
                        else insert(rest, if (targets.isEmpty() || rnd.nextInt(4) == 0) null else targets[rnd.nextInt(targets.size)], moved)
                    }
                    4 -> update(tiles, pick) { it.copy(label = word()) }
                    5 -> update(tiles, pick) { if (it.speak) it.copy(text = word(), sentence = null) else it }
                    6 -> update(tiles, pick) { it.copy(motif = if (rnd.nextBoolean()) Motif(image = "images/$pick.jpg") else Motif(emoji = "☕")) }
                    7 -> update(tiles, pick) { it.copy(color = if (rnd.nextBoolean()) 0x43A047 else null, only = if (rnd.nextInt(3) == 0) Only.HUMANS else null) }
                    else -> update(tiles, pick) { it.copy(children = it.children.shuffled(rnd)) }.let { if (rnd.nextBoolean()) it.shuffled(rnd) else it }
                }
            }
            return tiles
        }
    }

    private companion object {
        const val RUNS = 3000
    }
}
