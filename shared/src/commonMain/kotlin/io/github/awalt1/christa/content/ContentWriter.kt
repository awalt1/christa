package io.github.awalt1.christa.content

/**
 * Schreibt `content.yaml` (Export, Editor, ADR 0017).
 *
 * Eigener, kleiner Schreiber statt einer Serialisierung: Er setzt die Schlüssel in fester Reihenfolge,
 * lässt Standardwerte weg und setzt Texte immer in Anführungszeichen, wenn YAML sie sonst anders lesen würde
 * (Platzhalter, `#`, Doppelpunkt, Zahlen, Wahrheitswerte …).
 */
object ContentWriter {
    fun write(content: Content, exported: String? = null, appVersion: String? = null): String = buildString {
        append("schema: ").append(CURRENT_SCHEMA).append('\n')
        if (exported != null) append("exported: ").append(quote(exported)).append('\n')
        if (appVersion != null) append("app_version: ").append(quote(appVersion)).append('\n')
        append('\n')
        if (content.people.isEmpty()) {
            append("people: []\n")
        } else {
            append("people:\n")
            for (p in content.people) writePerson(p)
        }
        append('\n')
        if (content.tiles.isEmpty()) {
            append("tiles: []\n")
        } else {
            append("tiles:\n")
            for (t in content.tiles) writeTile(t, 1)
        }
    }

    private fun StringBuilder.writePerson(p: Person) {
        val ind = "  "
        append(ind).append("- id: ").append(p.id).append('\n')
        field(ind, "name", p.name)
        if (p.dative != p.name) field(ind, "dative", p.dative)
        if (p.accusative != p.name) field(ind, "accusative", p.accusative)
        if (p.animal) append(ind).append("  animal: true\n")
        motif(ind, p.motif)
    }

    private fun StringBuilder.writeTile(t: Tile, depth: Int) {
        val ind = "  ".repeat(depth * 2 - 1)
        append(ind).append("- id: ").append(t.id).append('\n')
        field(ind, "label", t.label)
        if (!t.speak) {
            append(ind).append("  speak: false\n")
        } else if (t.sentence != null) {
            field(ind, "sentence", t.sentence)
        } else if (t.text != null) {
            field(ind, "text", t.text)
        }
        motif(ind, t.motif)
        t.color?.let { append(ind).append("  color: \"#").append(it.toString(16).padStart(6, '0').uppercase()).append("\"\n") }
        t.only?.let { append(ind).append("  only: ").append(it.yaml).append('\n') }
        if (t.children.isNotEmpty()) {
            append(ind).append("  children:\n")
            for (c in t.children) writeTile(c, depth + 1)
        }
    }

    private fun StringBuilder.motif(ind: String, m: Motif) {
        m.image?.let { field(ind, "image", it) }
        m.emoji?.let { append(ind).append("  emoji: ").append(forceQuote(it)).append('\n') }
    }

    private fun StringBuilder.field(ind: String, key: String, value: String) {
        append(ind).append("  ").append(key).append(": ").append(quote(value)).append('\n')
    }

    private val PLAIN_SAFE = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,!?&'()/\\-–…„“]*$")
    private val RESERVED = setOf("true", "false", "yes", "no", "on", "off", "null", "~", "y", "n")

    /** Setzt Anführungszeichen nur, wenn YAML den Text sonst anders lesen würde. */
    fun quote(s: String): String {
        val needs = s.isEmpty() ||
            !PLAIN_SAFE.matches(s) ||
            s.lowercase() in RESERVED ||
            s.toDoubleOrNull() != null ||
            s.endsWith(" ") ||
            s.contains(": ") || s.contains(" #")
        return if (needs) forceQuote(s) else s
    }

    fun forceQuote(s: String): String = buildString {
        append('"')
        for (c in s) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
        append('"')
    }
}
