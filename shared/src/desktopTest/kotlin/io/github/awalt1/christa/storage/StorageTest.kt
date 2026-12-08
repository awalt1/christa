package io.github.awalt1.christa.storage

import io.github.awalt1.christa.content.ContentParser
import io.github.awalt1.christa.content.ParseResult
import io.github.awalt1.christa.content.TEST_YAML
import io.github.awalt1.christa.content.parseOk
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.platform.VoiceOption
import io.github.awalt1.christa.settings.History
import io.github.awalt1.christa.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.imageio.ImageIO
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

class StorageTest {
    private val dir: Path = Files.createTempDirectory("christa-test")

    // Unbeschränkter Dispatcher: Hintergrund-Schreiben läuft im Test sofort.
    private fun storage() = FileAppStorage(dir, { TEST_YAML }, CoroutineScope(Dispatchers.Unconfined))

    @AfterTest
    fun cleanup() = AtomicFiles.deleteRecursively(dir)

    @Test
    fun defaultContentResourceIsValidWithoutWarnings() {
        for (language in Language.entries) {
            val r = ContentParser.parse(DefaultContent.yaml(language), language.strings)
            if (r !is ParseResult.Ok) fail("Standardinhalt ($language) abgelehnt: $r")
            assertEquals(emptyList(), r.warnings, r.warnings.joinToString("\n"))
            // Der englische Standardinhalt folgt dem überarbeiteten deutschen in einem eigenen Schritt.
            assertEquals(if (language == Language.DE) 11 else 8, r.content.tiles.size)
            assertEquals(12, r.content.people.size)
        }
    }

    @Test
    fun firstStartInstallsDefaultContent() {
        val s = storage().load()
        assertEquals(2, s.content.tiles.size)
        assertTrue(dir.resolve("content/content.yaml").exists())
        assertEquals(Settings(), s.settings)
        assertFalse(s.brokenContentKept)
        assertTrue(s.firstStart)
        assertFalse(storage().load().firstStart)
    }

    @Test
    fun defaultContentFollowsTheLanguage() {
        val seen = mutableListOf<Language>()
        val st = FileAppStorage(dir, { seen += it; TEST_YAML }, CoroutineScope(Dispatchers.Unconfined))
        st.load()
        runBlocking { st.restoreDefaultContent(Language.EN) }
        assertEquals(listOf(Language.DEFAULT, Language.EN), seen)
    }

    @Test
    fun restoreKeepsPeopleAndTheirPhotos() {
        val st = storage()
        val de = st.load().content
        runBlocking {
            val photo = st.importImage(png(40, 30), "oma")!!
            val oma = de.people[0].copy(name = "Oma Erna", motif = io.github.awalt1.christa.content.Motif(image = photo))
            st.saveContent(de.copy(people = listOf(oma), tiles = de.tiles.drop(1)))

            // Aus den Optionen: Kacheln wie im Standard, Personen und Foto bleiben.
            val restored = st.restoreDefaultContent(Language.DE, keepPeople = true)
            assertEquals(de.tiles, restored.tiles)
            assertEquals(listOf(oma), restored.people)
            assertTrue(st.resolveImage(photo)!!.exists())
            assertEquals(listOf(oma), storage().load().content.people)

            // Ohne keepPeople (Sprachwahl beim Erststart): alles wie im Standard.
            val plain = st.restoreDefaultContent(Language.DE)
            assertEquals(de.people, plain.people)
            assertFalse(st.resolveImage(photo)!!.exists())
        }
    }

    @Test
    fun eachLanguageKeepsItsOwnContent() {
        val st = FileAppStorage(dir, { TEST_YAML }, CoroutineScope(Dispatchers.Unconfined))
        val de = st.load().content
        val edited = de.copy(people = de.people.drop(1))
        runBlocking {
            st.saveContent(edited)
            // Erster Wechsel nach EN: noch kein eigener Stand, also Standardinhalt.
            val en = st.switchContentLanguage(Language.DE, Language.EN)
            assertEquals(de.people.size, en.people.size)
            // Zurück nach DE: die Änderung ist wieder da.
            assertEquals(1, st.switchContentLanguage(Language.EN, Language.DE).people.size)
        }
        // Neustart in DE liefert denselben Stand.
        assertEquals(1, FileAppStorage(dir, { TEST_YAML }, CoroutineScope(Dispatchers.Unconfined)).load().content.people.size)
    }

    @Test
    fun languageAndEmergencySentenceInSettings() {
        dir.createDirectories()
        // Vor ADR 0025 stand immer der deutsche Standardsatz in der Datei: Er folgt künftig der Sprache.
        dir.resolve("settings.yaml").writeText("emergency_sentence: \"Hilfe! Bitte komm sofort zu mir!\"\n")
        val old = storage().load().settings
        assertNull(old.language)
        assertNull(old.emergencySentence)
        assertEquals(Language.DE, old.effectiveLanguage)
        assertEquals(Language.EN.strings.defaultEmergencySentence, old.copy(language = Language.EN).effectiveEmergencySentence)

        val st = storage()
        st.saveSettings(Settings(language = Language.EN, emergencySentence = "Come here!"))
        val again = storage().load().settings
        assertEquals(Language.EN, again.language)
        assertEquals("Come here!", again.effectiveEmergencySentence)
    }

    @Test
    fun emptiedContentStaysEmpty() {
        val st = storage()
        st.load()
        st.installContent(io.github.awalt1.christa.content.Content.EMPTY, null)
        assertTrue(storage().load().content.tiles.isEmpty())
    }

    @Test
    fun brokenContentIsSetAsideAndDefaultInstalled() {
        storage().load()
        dir.resolve("content/content.yaml").writeText("schema: [kaputt")
        val s = storage().load()
        assertEquals(2, s.content.tiles.size)
        assertTrue(s.brokenContentKept)
        assertTrue(dir.resolve("content.broken/content.yaml").readText().contains("kaputt"))
    }

    @Test
    fun brokenSettingsAndHistoryAreSetAside() {
        dir.createDirectories()
        dir.resolve("settings.yaml").writeText("- keine\n- zuordnung")
        dir.resolve("history.yaml").writeText("entries: [")
        val s = storage().load()
        assertEquals(Settings(), s.settings)
        assertEquals(History(), s.history)
        assertTrue(dir.resolve("settings.yaml.broken").exists())
        assertTrue(dir.resolve("history.yaml.broken").exists())
    }

    @Test
    fun settingsAndHistoryRoundTrip() {
        val st = storage()
        st.load()
        val settings = Settings(
            partialSteps = false, lockMs = 800, columns = 3, speechRate = 0.8f,
            voiceDe = "com.google.android.tts:de-de-x-nfh#female_2-local", voiceEn = "org.example.tts:",
        )
        st.saveSettings(settings)
        st.saveHistory(History().add("Ich habe Durst.", "2026-12-07T08:00:00Z").add("Ja \"genau\"", "t"))
        val again = storage().load()
        assertEquals(settings, again.settings)
        assertEquals(listOf("Ja \"genau\"", "Ich habe Durst."), again.history.entries.map { it.text })
    }

    @Test
    fun voiceKeyParsing() {
        assertEquals("a.b" to "x:y#z", VoiceOption.parse("a.b:x:y#z"))
        assertEquals("a.b" to null, VoiceOption.parse("a.b:"))
        assertEquals(null, VoiceOption.parse(""))
        assertEquals(null, VoiceOption.parse(":stimme"))
        assertEquals(null, VoiceOption.parse(null))
        assertEquals("a.b:x", VoiceOption("a.b", "A", "x", 1).key)
        assertEquals("a.b:", VoiceOption("a.b", "A", null, 1).key)
    }

    @Test
    fun invalidSettingValuesFallBackToDefaults() {
        dir.createDirectories()
        dir.resolve("settings.yaml").writeText("lock_ms: -5\ncolumns: 99\npartial_steps: vielleicht\nfoo: bar\nspeech_rate: 1.5\n")
        val s = storage().load().settings
        assertEquals(Settings().lockMs, s.lockMs)
        assertEquals(Settings().columns, s.columns)
        assertTrue(s.partialSteps)
        assertEquals(1.5f, s.speechRate)
    }

    @Test
    fun swapAbortAtEveryStepKeepsAWholeState() {
        for (abortAt in 1..3) {
            val live = dir.resolve("live$abortAt")
            val fresh = dir.resolve("fresh$abortAt")
            val old = dir.resolve("old$abortAt")
            live.createDirectories(); live.resolve("v").writeText("alt")
            fresh.createDirectories(); fresh.resolve("v").writeText("neu")
            try {
                AtomicFiles.swapDirectories(live, fresh, old) { if (it == abortAt) throw RuntimeException("Absturz") }
            } catch (_: RuntimeException) {
            }
            AtomicFiles.recover(live, fresh, old)
            val v = live.resolve("v").readText()
            assertTrue(v == "alt" || v == "neu", "Schritt $abortAt: $v")
            assertFalse(fresh.exists())
            assertFalse(old.exists())
        }
    }

    // ---- ZIP ----

    private fun png(w: Int = 1600, h: Int = 1200): ByteArray {
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        return ByteArrayOutputStream().also { ImageIO.write(img, "png", it) }.toByteArray()
    }

    private fun zip(vararg entries: Pair<String, ByteArray>): ByteArray = ByteArrayOutputStream().also { bos ->
        ZipOutputStream(bos).use { z ->
            for ((name, bytes) in entries) {
                z.putNextEntry(ZipEntry(name)); z.write(bytes); z.closeEntry()
            }
        }
    }.toByteArray()

    private val withImage = TEST_YAML.replace(
        "    emoji: \"👵\"",
        "    image: images/Oma.PNG",
    ).replace(
        "        label: Durst\n        text: Ich habe Durst.\n        emoji: \"🥤\"",
        "        label: Durst\n        text: Ich habe Durst.\n        image: images/fehlt.jpg",
    )

    @Test
    fun importRejectsZipSlipAndBrokenFiles() {
        val st = storage().also { it.load() }
        val p = ZipPackages(st)
        val slip = p.prepare(ByteArrayInputStream(zip("content.yaml" to TEST_YAML.toByteArray(), "../boese.txt" to byteArrayOf(1))), "x.zip")
        assertNotNull(slip.error)
        assertFalse(dir.resolve("boese.txt").exists())
        assertNotNull(p.prepare(ByteArrayInputStream("kein zip".toByteArray()), "x.zip").error)
        assertNotNull(p.prepare(ByteArrayInputStream(zip("andere.yaml" to byteArrayOf(1))), "x.zip").error)
        assertNotNull(p.prepare(ByteArrayInputStream(zip("content.yaml" to "schema: 9\ntiles: []".toByteArray())), "x.zip").error)
        // Der bisherige Stand ist unverändert.
        assertEquals(2, storage().load().content.tiles.size)
    }

    @Test
    fun importWithImagesNestedFolderAndWarnings() {
        val st = storage().also { it.load() }
        val p = ZipPackages(st)
        val preview = p.prepare(
            ByteArrayInputStream(
                zip(
                    "paket/content.yaml" to withImage.toByteArray(),
                    "paket/images/oma.png" to png(),
                    "paket/images/unbenutzt.png" to png(10, 10),
                ),
            ),
            "paket.zip",
        )
        assertNull(preview.error, preview.error?.message)
        val w = preview.warnings.joinToString("\n") { it.message }
        assertTrue(w.contains("Groß-/Kleinschreibung"), w)
        assertTrue(w.contains("fehlt"), w)
        assertTrue(w.contains("nicht übernommen"), w)
        val content = p.commit(preview.token)
        assertEquals("images/oma.jpg", content.people[0].motif.image) // neutraler Name aus der id, verkleinert
        assertNull(content.allTiles().first { it.id == "thirst" }.motif.image)
        val stored = ImageIO.read(st.resolveImage("images/oma.jpg")!!.toFile())
        assertEquals(800, maxOf(stored.width, stored.height))
        assertFalse(dir.resolve("import.tmp").toFile().listFiles()?.isNotEmpty() == true)

        // Export und erneuter Import ergeben denselben Inhalt.
        val out = ByteArrayOutputStream()
        p.export(content, out, "2026-12-07T10:00:00Z", "0.1.0")
        val names = ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { z ->
            generateSequence { z.nextEntry?.name }.toList()
        }
        assertEquals(listOf("content.yaml", "images/oma.jpg"), names)
        val again = p.prepare(ByteArrayInputStream(out.toByteArray()), "export.zip")
        assertEquals(emptyList(), again.warnings.filter { !it.message.contains("Motiv") })
        assertEquals(content, p.commit(again.token))
        assertEquals(parseOk(TEST_YAML).content.tiles.size, storage().load().content.tiles.size)
    }

    @Test
    fun importImageAndCleanup() = runBlocking {
        val st = storage().also { it.load() }
        val rel = st.importImage(png(), "Neue Kachel!")
        assertEquals("images/neue-kachel.jpg", rel)
        assertTrue(st.resolveImage(rel!!)!!.exists())
        st.cleanupImages(parseOk(TEST_YAML).content)
        assertFalse(st.resolveImage(rel)!!.exists())
    }
}
