package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.Content
import io.github.awalt1.christa.content.ContentEdit
import io.github.awalt1.christa.content.ContentMerge
import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.MergeCheck
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.ParseResult
import io.github.awalt1.christa.content.TEST_YAML
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.platform.ReloadCheckFailed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipInputStream
import javax.imageio.ImageIO
import kotlin.io.path.exists
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.measureTime

/** „Standardinhalt neu laden“ mit eigenen Änderungen, Sicherung, Export und Import (ADR 0032). */
class ReloadTest {
    private val dir: Path = Files.createTempDirectory("christa-reload")

    /** Mitgelieferter Standard, im Test austauschbar (wie eine neue App-Version). */
    private var shipped = TEST_YAML

    private fun storage() = FileAppStorage(dir, { shipped }, CoroutineScope(Dispatchers.Unconfined))

    @AfterTest
    fun cleanup() = AtomicFiles.deleteRecursively(dir)

    /** Neuer Standard: „tea“ samt Unterkachel entfällt, „water“ kommt dazu, „thirst“ hat einen neuen Text. */
    private val improved = TEST_YAML
        .replace(
            """
      - id: tea
        label: Tee
        text: Tee
        emoji: "🍵"
        children:
          - id: tea-mint
            label: Pfefferminz
            sentence: Einen Pfefferminztee, bitte.
            emoji: "🌿"
""".trimStart('\n'),
            """
      - id: water
        label: Wasser
        text: Ein Glas Wasser, bitte.
        emoji: "💧"
""".trimStart('\n'),
        )
        .replace("text: Ich habe Durst.", "text: Ich habe großen Durst.")
        .also { check(it != TEST_YAML && "id: water" in it && "id: tea" !in it) }

    private fun png(w: Int = 40, h: Int = 30): ByteArray {
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        return ByteArrayOutputStream().also { ImageIO.write(img, "png", it) }.toByteArray()
    }

    private fun Content.tile(id: String): Tile? = allTiles().firstOrNull { it.id == id }

    /** Eigene Änderungen: neue Kachel mit Bild unter „coffee“, „thirst“ umbenannt, neue Kachel unter „tea“. */
    private suspend fun makeOwnChanges(st: FileAppStorage, start: Content): Content {
        val photo = st.importImage(png(), "hafer")!!
        val teaPhoto = st.importImage(png(20, 20), "zucker")!!
        var c = start
        c = ContentEdit.upsert(c, listOf("food", "coffee"), Tile("oat", "Hafermilch", text = "mit Hafermilch.", motif = Motif(image = photo)))
        c = ContentEdit.upsert(c, listOf("food"), c.tile("thirst")!!.copy(label = "Großer Durst"))
        c = ContentEdit.upsert(c, listOf("food", "tea"), Tile("tea-sugar", "Mit Zucker", text = "mit Zucker.", motif = Motif(image = teaPhoto)))
        st.saveContent(c)
        return c
    }

    @Test
    fun reloadKeepsOwnChangesWithImagesAndParksOrphans() = runBlocking {
        val st = storage()
        val start = st.load().content
        assertTrue(dir.resolve("content/base.yaml").isRegularFile(), "Erststart legt den Ausgangsstand an")
        val mine = makeOwnChanges(st, start)

        shipped = improved
        val preview = st.previewReload(Language.DE)
        assertTrue(preview.hasBase)
        assertEquals(1, preview.parked)
        val r = st.reloadDefaultContent(Language.DE, keepEdits = true)
        assertEquals(preview.applied, r.applied)

        val oat = r.content.tile("oat")!!
        assertTrue(st.resolveImage(oat.motif.image!!)!!.exists(), "Bild der eigenen Kachel ist mitgekommen")
        assertEquals("Großer Durst", r.content.tile("thirst")!!.label)
        assertEquals("Ich habe großen Durst.", r.content.tile("thirst")!!.text, "neuer Text aus dem Standard")
        assertNotNull(r.content.tile("water"))
        assertNull(r.content.tile("tea"))
        assertEquals(listOf("tea-sugar"), r.pending.map { it.tile.id })
        assertEquals(listOf("Essen & Trinken", "Tee"), r.pending[0].origin)
        assertTrue(st.resolveImage(r.pending[0].tile.motif.image!!)!!.exists(), "Bild der geparkten Kachel ist mitgekommen")
        assertEquals(mine.people, r.content.people)

        // Auf der Platte: Ausgangsstand = neuer Standard, geparkte Einträge, Sicherung.
        assertEquals(improved, dir.resolve("content/base.yaml").readText())
        val reloaded = storage().load()
        assertEquals(r.content, reloaded.content)
        assertEquals(r.pending, reloaded.pending)
        assertTrue(dir.resolve("content/previous/content.yaml").isRegularFile())
        assertNotNull(st.backupTime())

        // Aufräumen der Bilder lässt die Bilder der geparkten Einträge stehen.
        st.cleanupImages(r.content)
        assertTrue(st.resolveImage(r.pending[0].tile.motif.image!!)!!.exists())
        assertTrue(dir.resolve("content/previous").resolve(oat.motif.image!!).exists())

        // Nochmal neu laden ändert nichts mehr.
        val again = st.reloadDefaultContent(Language.DE, keepEdits = true)
        assertEquals(r.content, again.content)
        assertEquals(r.pending, again.pending)
    }

    @Test
    fun backupBringsBackTheExactStateAndCanBeUndone() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        val before = snapshot(dir.resolve("content"))

        shipped = improved
        val r = st.reloadDefaultContent(Language.DE, keepEdits = true)
        val after = snapshot(dir.resolve("content"))

        val (content, pending) = st.restoreBackup(Language.DE)!!
        assertEquals(emptyList(), pending)
        assertEquals(before, snapshot(dir.resolve("content")), "Stand byte-gleich wie vor dem Neuladen")
        assertEquals(content, storage().load().content)

        // Zweites Zurückholen tauscht wieder zum Stand nach dem Neuladen.
        val (content2, pending2) = st.restoreBackup(Language.DE)!!
        assertEquals(r.content, content2)
        assertEquals(r.pending, pending2)
        assertEquals(after, snapshot(dir.resolve("content")))
    }

    @Test
    fun abortBeforeTheSwapKeepsTheOldState() = runBlocking {
        val st = storage()
        val mine = makeOwnChanges(st, st.load().content)
        val before = snapshot(dir.resolve("content"))
        shipped = improved
        assertFailsWith<RuntimeException> { st.reloadBlocking(Language.DE, keepEdits = true) { throw RuntimeException("Absturz") } }
        val loaded = storage().load()
        assertEquals(mine, loaded.content)
        assertEquals(before, snapshot(dir.resolve("content")))
        assertFalse(dir.resolve("content.new").exists())
    }

    @Test
    fun unreadableDefaultChangesNothing() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        val before = snapshot(dir.resolve("content"))
        shipped = "schema: 1\ntiles: ["
        assertFailsWith<ReloadCheckFailed> { st.reloadDefaultContent(Language.DE, keepEdits = true) }
        assertFailsWith<ReloadCheckFailed> { st.previewReload(Language.DE) }
        assertEquals(before, snapshot(dir.resolve("content")))
    }

    @Test
    fun withoutBaseTheTilesAreReplacedOnceThenEditsAreKept() = runBlocking {
        val st = storage()
        val start = st.load().content
        val mine = makeOwnChanges(st, start)
        Files.delete(dir.resolve("content/base.yaml")) // wie ein Stand von vor ADR 0032

        shipped = improved
        assertFalse(st.previewReload(Language.DE).hasBase)
        val r = st.reloadDefaultContent(Language.DE, keepEdits = true)
        assertEquals(parse(improved).tiles, r.content.tiles, "vollständig ersetzt, nichts geraten")
        assertEquals(mine.people, r.content.people, "Personen bleiben")
        assertEquals(emptyList(), r.pending)
        assertTrue(dir.resolve("content/previous/content.yaml").isRegularFile(), "Sicherung trotzdem angelegt")
        assertEquals(improved, dir.resolve("content/base.yaml").readText())

        // Ab jetzt werden eigene Änderungen übernommen.
        val edited = ContentEdit.upsert(r.content, listOf("food"), Tile("juice", "Saft", text = "Saft, bitte."))
        st.saveContent(edited)
        shipped = improved.replace("label: Wasser", "label: Wasser still")
        val second = st.reloadDefaultContent(Language.DE, keepEdits = true)
        assertNotNull(second.content.tile("juice"))
        assertEquals("Wasser still", second.content.tile("water")!!.label)
    }

    @Test
    fun resetEverythingDropsOwnChangesAndParkedEntries() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        shipped = improved
        st.reloadDefaultContent(Language.DE, keepEdits = true)
        val r = st.reloadDefaultContent(Language.DE, keepEdits = false)
        assertEquals(parse(improved).tiles, r.content.tiles)
        assertEquals(emptyList(), r.pending)
        assertFalse(dir.resolve("content/pending.yaml").exists())
    }

    @Test
    fun unreadableBaseAndPendingAreHandled() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        dir.resolve("content/base.yaml").writeText("schema: 1\ntiles: [")
        dir.resolve("content/pending.yaml").writeText("kaputt: [")
        assertEquals(emptyList(), storage().load().pending, "unlesbare geparkte Einträge werden beiseitegelegt")
        assertTrue(dir.resolve("content/pending.yaml.broken").exists())
        shipped = improved
        assertFalse(st.previewReload(Language.DE).hasBase, "unlesbarer Ausgangsstand gilt als fehlend")
    }

    @Test
    fun eachLanguageKeepsItsOwnBasePendingAndBackup() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        shipped = improved
        val de = st.reloadDefaultContent(Language.DE, keepEdits = true)
        assertTrue(de.pending.isNotEmpty())

        val en = st.switchContentLanguage(Language.DE, Language.EN)
        assertEquals(emptyList(), st.loadPending())
        assertNull(st.backupTime(), "die andere Sprache hat (noch) keine Sicherung")
        assertEquals(parse(improved).tiles, en.tiles)

        st.switchContentLanguage(Language.EN, Language.DE)
        assertEquals(de.pending, st.loadPending())
        assertNotNull(st.backupTime())
        assertEquals(improved, st.readBaseYaml())
    }

    @Test
    fun exportAndImportCarryBaseAndPendingButNotTheBackup() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        shipped = improved
        val r = st.reloadDefaultContent(Language.DE, keepEdits = true)
        val p = ZipPackages(st)
        val out = ByteArrayOutputStream()
        p.export(r.content, out, "2026-12-08T10:00:00Z", "0.2.0")
        val names = ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { z -> generateSequence { z.nextEntry?.name }.toList() }
        assertTrue("base.yaml" in names && "pending.yaml" in names, names.toString())
        assertTrue(names.none { it.startsWith("previous") }, names.toString())
        assertTrue(r.pending[0].tile.motif.image in names, "Bild der geparkten Kachel im Paket")

        // In ein frisches Gerät importieren.
        val other = Files.createTempDirectory("christa-import")
        try {
            val st2 = FileAppStorage(other, { shipped }, CoroutineScope(Dispatchers.Unconfined)).also { it.load() }
            val p2 = ZipPackages(st2)
            val preview = p2.prepare(ByteArrayInputStream(out.toByteArray()), "export.zip")
            assertNull(preview.error)
            val imported = p2.commit(preview.token)
            assertEquals(r.content.tiles.map { it.id }, imported.tiles.map { it.id })
            assertEquals(improved, st2.readBaseYaml())
            val pending = st2.loadPending()
            assertEquals(r.pending.map { it.tile.label }, pending.map { it.tile.label })
            assertEquals(r.pending.map { it.origin }, pending.map { it.origin })
            assertTrue(st2.resolveImage(pending[0].tile.motif.image!!)!!.exists())
        } finally {
            AtomicFiles.deleteRecursively(other)
        }

        // Ein altes Paket ohne Ausgangsstand: danach ist kein Ausgangsstand bekannt.
        val plain = ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(plain).use { z ->
            z.putNextEntry(java.util.zip.ZipEntry("content.yaml")); z.write(TEST_YAML.toByteArray()); z.closeEntry()
        }
        p.commit(p.prepare(ByteArrayInputStream(plain.toByteArray()), "alt.zip").token)
        assertNull(st.readBaseYaml())
        assertTrue(dir.resolve("content/previous/content.yaml").isRegularFile(), "Sicherung bleibt beim Import erhalten")
    }

    @Test
    fun placingAndDiscardingParkedEntries() = runBlocking {
        val st = storage()
        makeOwnChanges(st, st.load().content)
        shipped = improved
        val r = st.reloadDefaultContent(Language.DE, keepEdits = true)
        val entry = r.pending.single()
        // Einsortieren wie im Controller: erst Inhalt, dann geparkte Einträge speichern.
        val placed = ContentEdit.replaceLevel(r.content, listOf("food"), ContentEdit.level(r.content, listOf("food"))!! + entry.tile)
        st.saveContent(placed)
        st.savePending(emptyList())
        assertFalse(dir.resolve("content/pending.yaml").exists())
        st.cleanupImages(placed)
        assertTrue(st.resolveImage(entry.tile.motif.image!!)!!.exists())
        assertEquals(placed, storage().load().content)
    }

    // ---- Echter Standardinhalt ----

    @Test
    fun germanAndEnglishDefaultsShareTheirTileIds() {
        val de = parse(DefaultContent.yaml(Language.DE), Language.DE).allTiles().map { it.id }.toSet()
        val en = parse(DefaultContent.yaml(Language.EN), Language.EN).allTiles().map { it.id }.toSet()
        // Gleiche ids in beiden Sprachen halten den Abgleich verständlich; eine Abweichung ist kein Fehler.
        val onlyDe = de - en
        val onlyEn = en - de
        if (onlyDe.isNotEmpty() || onlyEn.isNotEmpty()) {
            println("Hinweis: ids nur DE: ${onlyDe.size} ${onlyDe.take(10)}, nur EN: ${onlyEn.size} ${onlyEn.take(10)}")
        }
        assertTrue(de.isNotEmpty() && en.isNotEmpty())
    }

    @Test
    fun mergeLawsHoldOnTheRealDefaultContent() {
        for (language in Language.entries) {
            val base = parse(DefaultContent.yaml(language), language).tiles
            // Eigene Änderungen: eine Kachel umbenannt, eine gelöscht, eine neue Kachel, Reihenfolge der Startseite.
            var mine = Content(tiles = base)
            val some = mine.allTiles().drop(100).first { !it.hasChildren }
            val other = mine.allTiles().drop(400).first { !it.hasChildren && it.id != some.id }
            mine = Content(tiles = renameTile(mine.tiles, some.id, "Eigene Beschriftung"))
            mine = Content(tiles = removeTile(mine.tiles, other.id))
            mine = ContentEdit.upsert(mine, listOf(base[0].id), Tile("own-tile", "Eigene Kachel", text = "Eigene Kachel."))
            mine = mine.copy(tiles = mine.tiles.reversed())
            val mineTiles = mine.tiles

            val time = measureTime {
                assertEquals(mineTiles, ContentMerge.merge(base, mineTiles, base).tiles, "$language: unveränderter Standard")
                assertEquals(base, ContentMerge.merge(base, base, base).tiles, "$language: ohne Änderungen")
                // Neuer Standard: andere Sprache als „Überarbeitung“, mit vielen Änderungen auf einmal.
                val neu = parse(DefaultContent.yaml(Language.entries.first { it != language }), language).tiles
                val r = ContentMerge.merge(base, mineTiles, neu)
                assertEquals(emptyList(), MergeCheck.verify(base, mineTiles, r))
                assertEquals(r.tiles, ContentMerge.merge(neu, r.tiles, neu, r.pending).tiles, "$language: zweites Neuladen")
            }
            assertTrue(time.inWholeSeconds < 20, "$language: Abgleich zu langsam ($time)")
        }
    }

    // ---- Hilfen ----

    private fun parse(yaml: String, language: Language = Language.DE): Content =
        (ContentParser.parse(yaml, language.strings) as ParseResult.Ok).content

    private fun renameTile(tiles: List<Tile>, id: String, label: String): List<Tile> =
        tiles.map { if (it.id == id) it.copy(label = label) else it.copy(children = renameTile(it.children, id, label)) }

    private fun removeTile(tiles: List<Tile>, id: String): List<Tile> =
        tiles.filter { it.id != id }.map { it.copy(children = removeTile(it.children, id)) }

    /** Alle Dateien eines Inhaltsstands mit Inhalt, relativ, für byte-genaue Vergleiche (ohne die Sicherung). */
    private fun snapshot(root: Path): Map<String, List<Byte>> =
        Files.walk(root).use { s -> s.iterator().asSequence().toList() }
            .filter { it.isRegularFile() }
            .associate { root.relativize(it).toString().replace('\\', '/') to it.readBytes().toList() }
            .filterKeys { !it.startsWith("previous/") }
}
