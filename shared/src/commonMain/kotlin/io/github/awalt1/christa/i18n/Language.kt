package io.github.awalt1.christa.i18n

/**
 * Sprache der Bedienung, der festen Sätze und der Sprachausgabe (ADR 0025).
 * Der Inhalt (Kacheln) ist davon unabhängig, nur der Standardinhalt gibt es je Sprache.
 *
 * @property code Wert in `settings.yaml`.
 * @property flag Flaggen-Emoji für die Auswahl.
 * @property nativeName Name der Sprache in ihr selbst.
 */
enum class Language(val code: String, val flag: String, val nativeName: String) {
    DE("de", "🇩🇪", "Deutsch"),
    EN("en", "🇬🇧", "English"),
    ;

    val strings: Strings
        get() = when (this) {
            DE -> StringsDe
            EN -> StringsEn
        }

    companion object {
        /** Sprache für bestehende Installationen ohne Einstellung (vor ADR 0025 gab es nur Deutsch). */
        val DEFAULT = DE

        fun fromCode(code: String?): Language? = entries.firstOrNull { it.code == code?.trim()?.lowercase() }
    }
}
