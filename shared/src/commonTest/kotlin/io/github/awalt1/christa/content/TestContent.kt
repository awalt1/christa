package io.github.awalt1.christa.content

import kotlin.test.fail

/** Kleiner, erfundener Testinhalt mit allen Kachelarten (Thema, Satzanfang, Aussage, sentence, Personen). */
val TEST_YAML = """
schema: 1
people:
  - id: oma
    name: Oma
    emoji: "👵"
  - id: dog
    name: unser Hund
    dative: unserem Hund
    accusative: unseren Hund
    animal: true
    emoji: "🐕"
tiles:
  - id: food
    label: Essen & Trinken
    speak: false
    emoji: "🍽️"
    color: "#43A047"
    children:
      - id: thirst
        label: Durst
        text: Ich habe Durst.
        emoji: "🥤"
      - id: coffee
        label: Kaffee
        text: eine Tasse Kaffee
        emoji: "☕"
        children:
          - id: coffee-milk
            label: mit Milch
            text: mit Milch, bitte.
            emoji: "🥛"
      - id: tea
        label: Tee
        text: Tee
        emoji: "🍵"
        children:
          - id: tea-mint
            label: Pfefferminz
            sentence: Einen Pfefferminztee, bitte.
            emoji: "🌿"
  - id: family
    label: Familie
    speak: false
    emoji: "👨‍👩‍👧"
    children:
      - id: person-page
        label: "{name}"
        speak: false
        emoji: "👤"
        children:
          - id: p-how
            label: Wie geht es?
            text: "Wie geht es {dative}?"
            emoji: "💬"
          - id: p-call
            label: Anrufen
            text: "Bitte ruf {accusative} an."
            only: humans
            emoji: "📞"
          - id: p-food
            label: Futter
            text: "Hat {name} schon Futter bekommen?"
            only: animals
            emoji: "🦴"
      - id: how
        label: Wie geht es
        text: Wie geht es
        emoji: "💬"
        children:
          - id: how-you
            label: dir?
            text: dir?
            emoji: "🫵"
          - id: how-person
            label: "{dative}?"
            text: "{dative}?"
            emoji: "👤"
      - id: comes
        label: Wann kommt
        text: Wann kommt
        emoji: "🕐"
        children:
          - id: comes-person
            label: "{name}?"
            text: "{name}?"
            only: humans
            emoji: "👤"
""".trimIndent()

fun parseOk(yaml: String): ParseResult.Ok = when (val r = ContentParser.parse(yaml)) {
    is ParseResult.Ok -> r
    is ParseResult.Error -> fail("Unerwarteter Fehler: ${r.error}")
}

fun parseError(yaml: String): Issue = when (val r = ContentParser.parse(yaml)) {
    is ParseResult.Ok -> fail("Fehler erwartet, aber gelesen mit Warnungen ${r.warnings}")
    is ParseResult.Error -> r.error
}
