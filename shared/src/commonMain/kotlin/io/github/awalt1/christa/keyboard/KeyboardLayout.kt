package io.github.awalt1.christa.keyboard

/** Zusatztaste rechts in der mittleren Reihe (ADR 0028). */
enum class ExtraKey {
    /** Deutsch: Die nächste Taste a, o, u oder s schreibt ä, ö, ü oder ß. */
    UMLAUT,

    /** Englisch: Apostroph für „don't“. */
    APOSTROPHE,
}

/** Buchstabenreihen der Tastatur je Sprache, ohne Umschalttaste (ADR 0028). */
data class KeyboardLayout(val rows: List<String>, val extra: ExtraKey) {
    companion object {
        val QWERTZ = KeyboardLayout(listOf("qwertzuiop", "asdfghjkl", "yxcvbnm"), ExtraKey.UMLAUT)
        val QWERTY = KeyboardLayout(listOf("qwertyuiop", "asdfghjkl", "zxcvbnm"), ExtraKey.APOSTROPHE)

        /** Buchstaben, die mit der Umlaut-Taste zu Umlauten werden. */
        val UMLAUTS = mapOf('a' to 'ä', 'o' to 'ö', 'u' to 'ü', 's' to 'ß')
    }
}
