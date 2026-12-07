package io.github.awalt1.christa.storage

import androidx.compose.ui.graphics.ImageBitmap
import io.github.awalt1.christa.content.Emoji
import io.github.awalt1.christa.platform.ImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lädt Kachelbilder aus dem App-Speicher und Emojis aus den mitgelieferten OpenMoji-Grafiken (ADR 0008, 0024).
 * Einmal geladene Bilder bleiben im Speicher (ADR 0011: im Betrieb keine Dateien nachlesen).
 */
class JvmImageLoader(private val storage: FileAppStorage) : ImageLoader {
    private val cache = object : LinkedHashMap<String, ImageBitmap?>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap?>?) = size > MAX_ENTRIES
    }

    /** Größenstufe, damit nicht jede Pixelgröße einen eigenen Eintrag erzeugt. */
    private fun bucket(px: Int) = when {
        px <= 96 -> 96
        px <= 192 -> 192
        px <= 384 -> 384
        else -> 768
    }

    private suspend fun cached(key: String, load: () -> ImageBitmap?): ImageBitmap? {
        synchronized(cache) { if (cache.containsKey(key)) return cache[key] }
        val bmp = withContext(Dispatchers.IO) { runCatching(load).getOrNull() }
        synchronized(cache) { cache[key] = bmp }
        return bmp
    }

    override suspend fun loadContentImage(path: String, maxPx: Int): ImageBitmap? {
        val b = bucket(maxPx)
        return cached("img:$b:$path") { storage.readImageBytes(path)?.let { ImageCodec.decode(it, b) } }
    }

    override suspend fun loadEmoji(emoji: String, maxPx: Int): ImageBitmap? =
        // Die Grafiken haben 160 px; größer dekodieren bringt nichts.
        cached("emoji:$emoji") { emojiBytes(emoji)?.let { ImageCodec.decode(it, 160) } }

    /** Bytes der OpenMoji-Grafik: zuerst ohne Varianten-Selektor, dann mit (ADR 0008). */
    fun emojiBytes(emoji: String): ByteArray? {
        for (hex in listOf(Emoji.hexcode(emoji), Emoji.hexcode(emoji, keepVariationSelector = true)).distinct()) {
            val stream = JvmImageLoader::class.java.getResourceAsStream("/openmoji/$hex.png") ?: continue
            return stream.use { it.readBytes() }
        }
        return null
    }

    override fun clearContentImages() {
        synchronized(cache) { cache.keys.removeAll { it.startsWith("img:") } }
    }

    @Volatile
    private var catalog: List<io.github.awalt1.christa.platform.EmojiEntry>? = null

    /**
     * Emoji-Auswahl aus `openmoji/index.tsv`. Hauttöne und Bestandteile (z. B. Haarfarben einzeln) bleiben
     * außen vor, damit die Auswahl übersichtlich bleibt.
     */
    override suspend fun emojiCatalog(): List<io.github.awalt1.christa.platform.EmojiEntry> {
        catalog?.let { return it }
        val list = withContext(Dispatchers.IO) {
            val text = JvmImageLoader::class.java.getResourceAsStream("/openmoji/index.tsv")?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
            text.lineSequence().mapNotNull { line ->
                val f = line.split('\t')
                if (f.size < 5) return@mapNotNull null
                val hex = f[1]
                if (f[2] == "component" || Regex("1F3F[B-F]").containsMatchIn(hex)) return@mapNotNull null
                io.github.awalt1.christa.platform.EmojiEntry(f[0], f[2], f[4].lowercase(), f.getOrElse(5) { "" }.lowercase())
            }.toList()
        }
        catalog = list
        return list
    }

    companion object {
        const val MAX_ENTRIES = 600
    }
}
