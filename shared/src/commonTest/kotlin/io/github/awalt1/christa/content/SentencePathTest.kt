package io.github.awalt1.christa.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SentencePathTest {
    private val content = parseOk(TEST_YAML).content
    private val tree = TileTree(content)

    private fun SentencePath.level() = visibleLevel(tree, content)
    private fun SentencePath.open(label: String): Pair<SentencePath, String?> {
        val tile = level().first { it.displayLabel.startsWith(label) }
        val r = assertIs<TapResult.Opened>(tap(tile))
        return r.path to r.speak
    }

    private fun SentencePath.finish(label: String): String {
        val tile = level().first { it.displayLabel == label }
        return assertIs<TapResult.Completed>(tap(tile)).sentence
    }

    @Test
    fun themeIsNotSpokenAndStatementIsWholeSentence() {
        val (food, speak) = SentencePath().open("Essen")
        assertNull(speak)
        assertEquals(SentencePath.Header("Essen & Trinken …", orientation = true), food.header())
        assertEquals("Ich habe Durst.", food.finish("Durst"))
    }

    @Test
    fun partialStepThenWholeSentence() {
        val (food, _) = SentencePath().open("Essen")
        val (coffee, speak) = food.open("Kaffee")
        assertEquals("eine Tasse Kaffee", speak)
        assertEquals("Eine Tasse Kaffee …", coffee.header()!!.text)
        assertEquals("Eine Tasse Kaffee mit Milch, bitte.", coffee.finish("mit Milch"))
    }

    @Test
    fun sentenceReplacesPath() {
        val (food, _) = SentencePath().open("Essen")
        val (tea, _) = food.open("Tee")
        assertEquals("Einen Pfefferminztee, bitte.", tea.finish("Pfefferminz"))
    }

    @Test
    fun ellipsisOnlyOnTilesThatOpenALevel() {
        val labels = SentencePath().open("Essen").first.level().map { it.displayLabel }
        assertEquals(listOf("Durst", "Kaffee …", "Tee …"), labels)
    }

    @Test
    fun patternTileExpandsPerPersonInListOrder() {
        val (family, _) = SentencePath().open("Familie")
        val labels = family.level().map { it.displayLabel }
        assertEquals(listOf("Oma …", "unser Hund …", "Wie geht es …", "Wann kommt …"), labels)
        val oma = family.level()[0]
        assertEquals("person-page@oma", oma.key)
        assertEquals("👵", oma.motif.emoji) // Motiv der Person
    }

    @Test
    fun personPageAppliesPersonAndFilter() {
        val (family, _) = SentencePath().open("Familie")
        val (oma, _) = family.open("Oma")
        assertEquals(listOf("Wie geht es?", "Anrufen"), oma.level().map { it.displayLabel })
        assertEquals("Bitte ruf Oma an.", oma.finish("Anrufen"))

        val (dog, _) = family.open("unser Hund")
        assertEquals(listOf("Wie geht es?", "Futter"), dog.level().map { it.displayLabel })
        assertEquals("Wie geht es unserem Hund?", dog.finish("Wie geht es?"))
        // Satz beginnt mit Platzhalter: groß geschrieben
        assertEquals("Hat unser Hund schon Futter bekommen?", dog.finish("Futter"))
    }

    @Test
    fun personInsideAList() {
        val (family, _) = SentencePath().open("Familie")
        val (how, _) = family.open("Wie geht es")
        assertEquals(listOf("dir?", "Oma?", "unserem Hund?"), how.level().map { it.displayLabel })
        assertEquals("Wie geht es unserem Hund?", how.finish("unserem Hund?"))

        val (comes, _) = family.open("Wann kommt")
        assertEquals(listOf("Oma?"), comes.level().map { it.displayLabel }) // only: humans
    }

    @Test
    fun withoutPeoplePatternTilesAndEmptyBranchesDisappear() {
        val noPeople = content.copy(people = emptyList())
        val t = TileTree(noPeople)
        val family = SentencePath().visibleLevel(t, noPeople).first { it.tile.id == "family" }
        val labels = t.visible(family.tile.children, null).map { it.displayLabel }
        // Personenseite weg, „Wann kommt“ hat ohne Personen keine Kinder mehr und verschwindet.
        assertEquals(listOf("Wie geht es …"), labels)
    }

    @Test
    fun backAndHome() {
        val (food, _) = SentencePath().open("Essen")
        val (coffee, _) = food.open("Kaffee")
        assertEquals(food, coffee.back())
        assertTrue(food.back().isHome)
        assertNull(SentencePath().header())
    }

    @Test
    fun capitalize() {
        assertEquals("Unser Hund", SentencePath.capitalize("unser Hund"))
        assertEquals("„Ja“", SentencePath.capitalize("„ja“"))
        assertEquals("3 Tassen", SentencePath.capitalize("3 Tassen"))
    }
}
