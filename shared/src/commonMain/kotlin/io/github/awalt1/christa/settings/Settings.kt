package io.github.awalt1.christa.settings

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar
import io.github.awalt1.christa.i18n.Language

/**
 * Einstellungen dieses Geräts (`settings.yaml`, ADR 0011). Nicht Teil des Pakets.
 * Werte, die im Prototyp mit der Person geprüft werden, sind bewusst hier einstellbar (CLAUDE.md).
 */
data class Settings(
    /**
     * Sprache der Bedienung und der Sprachausgabe (ADR 0025). `null`: noch nicht gewählt; beim ersten Start wird
     * gefragt, bestehende Installationen gelten als Deutsch.
     */
    val language: Language? = null,
    /** Teilschritte sprechen (ADR 0012). Am Pfadende wird immer der ganze Satz gesprochen (ADR 0019). */
    val partialSteps: Boolean = true,
    /** Sperrzeit nach einer Auslösung gegen Doppelauslösung, in Millisekunden (ADR 0012). */
    val lockMs: Int = 600,
    /** Kachelgröße als Zahl der Spalten im Querformat (ADR 0005, 0013). */
    val columns: Int = 4,
    /** Kurzer Klick-Ton beim Antippen (ADR 0012). */
    val clickSound: Boolean = true,
    /** Vibration beim Antippen, falls das Gerät sie bietet (ADR 0012). */
    val vibration: Boolean = true,
    /** Sprechgeschwindigkeit, 1.0 = normal. */
    val speechRate: Float = 1.0f,
    /** Haltedauer am Zahnrad, bis die Optionen öffnen, in Millisekunden (ADR 0012). */
    val optionsHoldMs: Int = 3000,
    /**
     * Eigener Satz für den Notfall (ADR 0012). `null`: der feste Satz der gewählten Sprache, damit er beim
     * Sprachwechsel mitwechselt (ADR 0025).
     */
    val emergencySentence: String? = null,
    /**
     * Gewählte Stimme je Sprache als `engine:stimme` (`VoiceOption.key`, z. B. `com.google.android.tts:de-de-x-deb-local`).
     * `null`: der Standard des Systems. Fehlen Engine oder Stimme auf dem Gerät, gilt ebenfalls der Standard.
     */
    val voiceDe: String? = null,
    val voiceEn: String? = null,
    /** Kachel „anderes…“ am Ende jeder Ebene, öffnet die Tastatur (ADR 0028). */
    val otherTile: Boolean = true,
    /** Sperrzeit der Tastatur, kürzer als bei Kacheln, damit Doppelbuchstaben gehen (ADR 0028). */
    val keyLockMs: Int = 250,
) {
    val effectiveLanguage: Language get() = language ?: Language.DEFAULT

    fun voiceFor(language: Language): String? = when (language) {
        Language.DE -> voiceDe
        Language.EN -> voiceEn
    }

    fun withVoice(language: Language, voice: String?): Settings = when (language) {
        Language.DE -> copy(voiceDe = voice)
        Language.EN -> copy(voiceEn = voice)
    }

    /** Der Satz, der beim Notfall gesprochen wird. */
    val effectiveEmergencySentence: String get() = emergencySentence ?: effectiveLanguage.strings.defaultEmergencySentence

    companion object {
        val LOCK_RANGE = 0..3000
        val KEY_LOCK_RANGE = 0..1000
        val COLUMNS_RANGE = 2..6
        val HOLD_RANGE = 1000..10000
        const val RATE_MIN = 0.5f
        const val RATE_MAX = 2.0f

        /** Ein eigener Notfallsatz, der einem der festen Sätze gleicht, wird nicht gespeichert (folgt der Sprache). */
        fun customEmergencySentence(text: String): String? {
            val t = text.trim()
            return if (t.isEmpty() || Language.entries.any { it.strings.defaultEmergencySentence == t }) null else t
        }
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
            language = Language.fromCode(s("language")),
            partialSteps = b("partial_steps", d.partialSteps),
            lockMs = i("lock_ms", d.lockMs, Settings.LOCK_RANGE),
            columns = i("columns", d.columns, Settings.COLUMNS_RANGE),
            clickSound = b("click_sound", d.clickSound),
            vibration = b("vibration", d.vibration),
            speechRate = s("speech_rate")?.toFloatOrNull()?.takeIf { it in Settings.RATE_MIN..Settings.RATE_MAX } ?: d.speechRate,
            optionsHoldMs = i("options_hold_ms", d.optionsHoldMs, Settings.HOLD_RANGE),
            // Vor ADR 0025 stand hier immer ein Satz, meist der deutsche Standardsatz: Der zählt nicht als eigener.
            emergencySentence = s("emergency_sentence")?.let { Settings.customEmergencySentence(it) },
            voiceDe = s("voice_de")?.takeIf { it.isNotEmpty() },
            voiceEn = s("voice_en")?.takeIf { it.isNotEmpty() },
            otherTile = b("other_tile", d.otherTile),
            keyLockMs = i("key_lock_ms", d.keyLockMs, Settings.KEY_LOCK_RANGE),
        )
    }

    fun write(s: Settings): String = buildString {
        append("# Einstellungen dieses Geräts (Christa). Unbekannte oder ungültige Werte werden ignoriert.\n")
        s.language?.let { append("language: ").append(it.code).append('\n') }
        append("partial_steps: ").append(s.partialSteps).append('\n')
        append("lock_ms: ").append(s.lockMs).append('\n')
        append("columns: ").append(s.columns).append('\n')
        append("click_sound: ").append(s.clickSound).append('\n')
        append("vibration: ").append(s.vibration).append('\n')
        append("speech_rate: ").append(s.speechRate).append('\n')
        append("options_hold_ms: ").append(s.optionsHoldMs).append('\n')
        append("other_tile: ").append(s.otherTile).append('\n')
        append("key_lock_ms: ").append(s.keyLockMs).append('\n')
        s.emergencySentence?.let {
            append("emergency_sentence: ").append(io.github.awalt1.christa.content.ContentWriter.forceQuote(it)).append('\n')
        }
        s.voiceDe?.let { append("voice_de: ").append(io.github.awalt1.christa.content.ContentWriter.forceQuote(it)).append('\n') }
        s.voiceEn?.let { append("voice_en: ").append(io.github.awalt1.christa.content.ContentWriter.forceQuote(it)).append('\n') }
    }
}

