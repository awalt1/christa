package io.github.awalt1.christa.settings

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar

/**
 * Einstellungen dieses Geräts (`settings.yaml`, ADR 0011). Nicht Teil des Pakets.
 * Werte, die im Prototyp mit der Person geprüft werden, sind bewusst hier einstellbar (CLAUDE.md).
 */
data class Settings(
    /** Teilschritte sprechen (ADR 0012). Am Pfadende wird immer der ganze Satz gesprochen (ADR 0019). */
    val partialSteps: Boolean = true,
    /** Sperrzeit nach einer Auslösung gegen Doppelauslösung, in Millisekunden (ADR 0012). */
    val lockMs: Int = 600,
    /** Kachelgröße als Zahl der Spalten im Querformat (ADR 0005, 0013). */
    val columns: Int = 4,
    /** Linkes Panel ausgeklappt (ADR 0013). */
    val panelExpanded: Boolean = true,
    /** Kurzer Klick-Ton beim Antippen (ADR 0012). */
    val clickSound: Boolean = true,
    /** Vibration beim Antippen, falls das Gerät sie bietet (ADR 0012). */
    val vibration: Boolean = true,
    /** Sprechgeschwindigkeit, 1.0 = normal. */
    val speechRate: Float = 1.0f,
    /** Haltedauer am Zahnrad, bis die Optionen öffnen, in Millisekunden (ADR 0012). */
    val optionsHoldMs: Int = 3000,
    /** Satz, der beim Notfall gesprochen wird (ADR 0012). Fest in der App, hier anpassbar. */
    val emergencySentence: String = DEFAULT_EMERGENCY_SENTENCE,
) {
    companion object {
        const val DEFAULT_EMERGENCY_SENTENCE = "Hilfe! Bitte komm sofort zu mir!"
        val LOCK_RANGE = 0..3000
        val COLUMNS_RANGE = 2..6
        val HOLD_RANGE = 1000..10000
        const val RATE_MIN = 0.5f
        const val RATE_MAX = 2.0f
    }
}

/** Liest und schreibt `settings.yaml`. Ungültige Werte werden durch Standardwerte ersetzt, unbekannte ignoriert. */
object SettingsCodec {
    fun parse(yaml: String): Settings {
        val root = Yaml.default.parseToYamlNode(yaml) as? YamlMap ?: throw IllegalArgumentException("keine Zuordnung")
        val d = Settings()
        fun s(key: String) = (root.entries.entries.firstOrNull { it.key.content == key }?.value as? YamlScalar)?.content?.trim()
        fun b(key: String, def: Boolean) = when (s(key)?.lowercase()) {
            "true" -> true
            "false" -> false
            else -> def
        }
        fun i(key: String, def: Int, range: IntRange) = s(key)?.toIntOrNull()?.takeIf { it in range } ?: def
        return Settings(
            partialSteps = b("partial_steps", d.partialSteps),
            lockMs = i("lock_ms", d.lockMs, Settings.LOCK_RANGE),
            columns = i("columns", d.columns, Settings.COLUMNS_RANGE),
            panelExpanded = b("panel_expanded", d.panelExpanded),
            clickSound = b("click_sound", d.clickSound),
            vibration = b("vibration", d.vibration),
            speechRate = s("speech_rate")?.toFloatOrNull()?.takeIf { it in Settings.RATE_MIN..Settings.RATE_MAX } ?: d.speechRate,
            optionsHoldMs = i("options_hold_ms", d.optionsHoldMs, Settings.HOLD_RANGE),
            emergencySentence = s("emergency_sentence")?.ifEmpty { null } ?: d.emergencySentence,
        )
    }

    fun write(s: Settings): String = buildString {
        append("# Einstellungen dieses Geräts (christa). Unbekannte oder ungültige Werte werden ignoriert.\n")
        append("partial_steps: ").append(s.partialSteps).append('\n')
        append("lock_ms: ").append(s.lockMs).append('\n')
        append("columns: ").append(s.columns).append('\n')
        append("panel_expanded: ").append(s.panelExpanded).append('\n')
        append("click_sound: ").append(s.clickSound).append('\n')
        append("vibration: ").append(s.vibration).append('\n')
        append("speech_rate: ").append(s.speechRate).append('\n')
        append("options_hold_ms: ").append(s.optionsHoldMs).append('\n')
        append("emergency_sentence: ").append(io.github.awalt1.christa.content.ContentWriter.forceQuote(s.emergencySentence)).append('\n')
    }
}
