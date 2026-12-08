package io.github.awalt1.christa.content

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar

/**
 * `pending.yaml`: geparkte eigene Änderungen (ADR 0032). Gleiches Format wie `content.yaml` (jede Kachel der obersten
 * Ebene ist ein Eintrag), dazu `origins` mit dem bisherigen Pfad je Eintrag.
 */
object PendingCodec {
    private const val ORIGINS = "origins"

    fun write(pending: List<PendingTile>): String = buildString {
        append(ContentWriter.write(Content(tiles = pending.map { it.tile })))
        if (pending.any { it.origin.isNotEmpty() }) {
            append('\n').append(ORIGINS).append(":\n")
            for (p in pending) {
                if (p.origin.isEmpty()) continue
                append("  ").append(p.tile.id).append(": [")
                append(p.origin.joinToString(", ") { ContentWriter.forceQuote(it) })
                append("]\n")
            }
        }
    }

    /** Liest `pending.yaml`; `null`, wenn die Datei unlesbar ist. */
    fun parse(yaml: String): List<PendingTile>? {
        val r = ContentParser.parse(yaml, extraTopKeys = setOf(ORIGINS)) as? ParseResult.Ok ?: return null
        val origins = HashMap<String, List<String>>()
        runCatching {
            val root = Yaml.default.parseToYamlNode(yaml) as YamlMap
            val node = root.entries.entries.firstOrNull { it.key.content == ORIGINS }?.value as? YamlMap
            node?.entries?.forEach { (k, v) ->
                origins[k.content] = (v as? YamlList)?.items?.mapNotNull { (it as? YamlScalar)?.content }.orEmpty()
            }
        }
        return r.content.tiles.map { PendingTile(it, origins[it.id].orEmpty()) }
    }
}
