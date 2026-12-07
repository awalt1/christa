package io.github.awalt1.christa.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Selbst erzeugte Töne (ADR 0012): keine Tondateien, keine Lizenzfragen.
 * 16-Bit-PCM, mono, [SAMPLE_RATE] Hz. Klang und Lautstärke werden im Test auf dem Tablet nachjustiert.
 */
object Tones {
    const val SAMPLE_RATE = 44_100

    /** Kurzer, leiser Klick beim Antippen. */
    val click: ShortArray by lazy {
        render(0.025) { t -> 0.22 * sin(2 * PI * 1800 * t) * exp(-t * 260) }
    }

    /** Angenehmer Zwei-Ton-Gong (Ding-Dong), im Nachbarzimmer hörbar, aber nicht schrill. */
    val gong: ShortArray by lazy {
        render(2.6) { t -> 0.55 * (bell(t, 659.25) + bell(t - 0.55, 523.25)) }
    }

    /** Eine Periode des Notfallsignals (wird wiederholt): deutlich, wechselnde Tonhöhe. */
    val alarm: ShortArray by lazy {
        render(1.0) { t ->
            val f = if ((t * 4).toInt() % 2 == 0) 880.0 else 660.0
            val local = t % 0.25
            val env = min(1.0, local / 0.01) * min(1.0, (0.25 - local) / 0.01)
            0.85 * env * (sin(2 * PI * f * t) + 0.3 * sin(2 * PI * 3 * f * t)) / 1.3
        }
    }

    private fun bell(t: Double, f: Double): Double {
        if (t < 0) return 0.0
        val attack = min(1.0, t / 0.006)
        return attack * exp(-t * 2.2) * (sin(2 * PI * f * t) + 0.35 * sin(2 * PI * 2.0 * f * t) * exp(-t * 3) + 0.12 * sin(2 * PI * 3.0 * f * t) * exp(-t * 5))
    }

    private fun render(seconds: Double, f: (Double) -> Double): ShortArray {
        val n = (seconds * SAMPLE_RATE).toInt()
        return ShortArray(n) { i ->
            val v = f(i.toDouble() / SAMPLE_RATE).coerceIn(-1.0, 1.0)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** Little-Endian-Bytes für Audio-APIs, die Bytes erwarten. */
    fun toBytes(samples: ShortArray): ByteArray {
        val out = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            val v = samples[i].toInt()
            out[2 * i] = (v and 0xFF).toByte()
            out[2 * i + 1] = ((v shr 8) and 0xFF).toByte()
        }
        return out
    }
}
