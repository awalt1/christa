package io.github.awalt1.christa.keyboard

import io.github.awalt1.christa.content.TEST_YAML
import io.github.awalt1.christa.content.parseOk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeyboardTest {
    /** Kleine, erfundene Häufigkeitsliste. */
    private val base = WordListCodec.parse(
        """
        # Kommentar
        ich	1000000
        das	900000
        möchte	50000
        mochte	20000
        Essen	30000
        essen	25000
        zu	800000
        Kaffee	20000
        kalt	15000
        kann	300000
        Straße	9000
        """.trimIndent(),
    )
    private val content = parseOk(TEST_YAML).content
    private val predictor = WordPredictor.build(base, content, Learned())
    private val caser = predictor.caser

    private fun FreeText.typeAll(s: String): FreeText = s.fold(this) { t, c -> if (c == ' ') t.space(caser) else t.type(c) }

    @Test
    fun typingCapitalizesSentenceStartAndCasesWordsFromDictionary() {
        val t = FreeText().typeAll("ich möchte kaffee ")
        assertEquals("Ich möchte Kaffee ", t.text)
        assertEquals("Ich möchte Kaffee.", t.sentence(caser))
    }

    @Test
    fun pathSentenceIsPrefilled() {
        val t = FreeText.start("Ich möchte").typeAll("kaffee")
        assertEquals("Ich möchte kaffee", t.text)
        assertEquals("Ich möchte Kaffee.", t.sentence(caser))
        assertEquals("", FreeText.start("  ").text)
    }

    @Test
    fun questionMarkEndsSentenceAndNextWordStartsCapitalized() {
        val t = FreeText().typeAll("kalt").question(caser).typeAll("ich")
        assertEquals("Kalt? Ich", t.text)
        assertEquals("Kalt? Ich.", t.sentence(caser))
        assertEquals(t.text, FreeText("Kalt? ").question(caser).typeAll("ich").text)
    }

    @Test
    fun noDoubleSpacesAndEmptyTextHasNoSentence() {
        assertEquals("", FreeText().space(caser).text)
        assertEquals("Ich ", FreeText("Ich ").space(caser).text)
        assertNull(FreeText("   ").sentence(caser))
    }

    @Test
    fun deleteCharAndWord() {
        assertEquals("Ich möcht", FreeText("Ich möchte").deleteChar().text)
        assertEquals("Ich ", FreeText("Ich möchte ").deleteWord().text)
        assertEquals("Ich ", FreeText("Ich möchte? ").deleteWord().text)
        assertEquals("", FreeText("Ich").deleteWord().text)
        assertEquals("", FreeText().deleteWord().text)
    }

    @Test
    fun afterSpeakingNextLetterStartsNewTextButDeleteContinues() {
        val spoken = FreeText("Ich möchte Kaffee.", spoken = true)
        assertEquals("K", spoken.type('k').text)
        assertEquals(FreeText("Ich möchte Kaffee"), spoken.deleteChar())
        assertEquals("Kaffee ", spoken.applySuggestion("Kaffee").text)
    }

    @Test
    fun suggestionReplacesPartialWord() {
        assertEquals("Ich möchte ", FreeText("Ich mö").applySuggestion("möchte").text)
        assertEquals("Möchte ", FreeText("mö").applySuggestion("möchte").text)
    }

    @Test
    fun completionFindsUmlautsFromPlainLetters() {
        val s = predictor.suggest(prev = "ich", partial = "mo")
        assertEquals("möchte", s.first())
        assertTrue("mochte" in s)
    }

    @Test
    fun typedUmlautOnlyMatchesUmlaut() {
        assertEquals(listOf("möchte"), predictor.suggest(prev = "ich", partial = "mö"))
    }

    @Test
    fun completionAtSentenceStartIsCapitalizedWithoutDuplicates() {
        val s = predictor.suggest(prev = "", partial = "es")
        assertEquals("Essen", s.first())
        assertEquals(s.size, s.map { it.lowercase() }.toSet().size)
    }

    @Test
    fun contentAndPeopleComeFirst() {
        // „Kaffee“ steht im Inhalt, „kann“ ist allgemein häufiger.
        assertEquals("Kaffee", predictor.suggest(prev = "x", partial = "ka").first())
        // Personen aus dem Inhalt: „Oma“ ist nicht in der Liste, kommt aber trotzdem.
        assertEquals("Oma", predictor.suggest(prev = "x", partial = "o").first())
    }

    @Test
    fun nextWordFromContentPairsAndPlaceholders() {
        // Im Testinhalt folgt „Tasse“ auf „eine“ und „Milch“ auf „mit“.
        assertEquals("Tasse", predictor.suggest(prev = "eine", partial = "").first())
        assertEquals("Milch", predictor.suggest(prev = "mit", partial = "").first())
        // Satzanfang: „Ich“ aus dem Inhalt, groß.
        assertTrue("Ich" in predictor.suggest(prev = "", partial = ""))
    }

    @Test
    fun casingUsesContextForAmbiguousWords() {
        val p = WordPredictor.build(base, content, Learned().record("Ich möchte zu essen.", emptyList(), emptyList(), "t"))
        assertEquals("essen", p.caser("essen", "zu"))
        assertEquals("Essen", caser("essen", "das"))
        assertEquals("Straße", p.caser("strasse", "die"))
        assertEquals("xyz", p.caser("xyz", ""))
    }

    @Test
    fun learnedWordsAndPairsAreSuggested() {
        val learned = Learned().record("Ich brauche den Rollator.", listOf("help"), listOf("Hilfe"), "2026-12-07T10:00:00+01:00")
        val p = WordPredictor.build(base, content, learned)
        assertEquals("Rollator", p.suggest(prev = "den", partial = "").first())
        assertEquals("Rollator", p.suggest(prev = "x", partial = "rol").first())
        // „Ich“ am Satzanfang wird als „ich“ gelernt, die Liste kennt es nur klein.
        assertEquals("ich", p.suggest(prev = "x", partial = "ic").first())
    }

    @Test
    fun learnedRoundTripAndCounting() {
        val l = Learned()
            .record("Ich möchte Tee.", listOf("food", "tea"), listOf("Essen & Trinken", "Tee"), "t1")
            .record("Ich möchte Tee.", listOf("food", "tea"), listOf("Essen & Trinken", "Tee"), "t2")
            .record("Sag \"Hallo\".", emptyList(), emptyList(), "t3")
        assertEquals(2, l.texts.size)
        assertEquals("Sag \"Hallo\".", l.texts.first().text)
        val tea = l.texts.first { it.text == "Ich möchte Tee." }
        assertEquals(2, tea.count)
        assertEquals("t1", tea.first)
        assertEquals("t2", tea.last)
        assertEquals(2, l.words.first { it.word == "möchte" }.count)
        assertEquals(2, l.pairs.first { it.prev == "" && it.next == "Ich" }.count)
        val parsed = LearnedCodec.parse(LearnedCodec.write(l))
        assertEquals(l, parsed)
        assertEquals(Learned(), LearnedCodec.parse(LearnedCodec.write(Learned())))
    }
}
