package io.github.awalt1.christa.content

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlNode
import com.charleskorn.kaml.YamlNull
import com.charleskorn.kaml.YamlScalar
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.i18n.StringsDe

/** Ein Hinweis aus der Prüfung, mit Zeile in der YAML, falls bekannt. Die Meldung ist bereits übersetzt (ADR 0025). */
data class Issue(val line: Int?, val message: String) {
    override fun toString(): String = StringsDe.issue(this)
}

/** Ergebnis des Einlesens: Entweder ein Inhalt (mit Warnungen) oder ein Fehler, der den Import ablehnt. */
sealed interface ParseResult {
    data class Ok(val content: Content, val warnings: List<Issue>) : ParseResult
    data class Error(val error: Issue) : ParseResult
}

/**
 * Liest und prüft `content.yaml` nach ADR 0017 (mit ADR 0015, 0016, 0018).
 * Fehler lehnen ab, alles andere sind Warnungen, und der Inhalt wird so gut wie möglich übernommen.
 * Die Meldungen kommen in der Sprache von [Strings] (ADR 0025).
 */
object ContentParser {
    private val ID_PATTERN = Regex("^[a-z0-9-]+$")
    private val COLOR_PATTERN = Regex("^#[0-9A-Fa-f]{6}$")
    private val TILE_KEYS = setOf("id", "label", "text", "sentence", "speak", "image", "emoji", "color", "only", "children")
    private val PERSON_KEYS = setOf("id", "name", "dative", "accusative", "animal", "image", "emoji")
    private val TOP_KEYS = setOf("schema", "exported", "app_version", "people", "tiles")
    private val ELLIPSIS_END = Regex("\\s*(…|\\.\\.\\.)$")

    /** [extraTopKeys]: weitere erlaubte Schlüssel der obersten Ebene (z. B. `origins` in `pending.yaml`, ADR 0032). */
    fun parse(yaml: String, s: Strings = StringsDe, extraTopKeys: Set<String> = emptySet()): ParseResult {
        val root = try {
            Yaml.default.parseToYamlNode(yaml)
        } catch (e: Exception) {
            val line = (e as? com.charleskorn.kaml.YamlException)?.line
            return ParseResult.Error(Issue(line, s.pYamlUnreadable(e.message?.lineSequence()?.firstOrNull() ?: e::class.simpleName.orEmpty())))
        }
        if (root !is YamlMap) return ParseResult.Error(Issue(root.line, s.pNotAMap))

        val schemaNode = root.entry("schema")
            ?: return ParseResult.Error(Issue(root.line, s.pSchemaMissing))
        val schema = (schemaNode as? YamlScalar)?.content?.trim()?.toIntOrNull()
            ?: return ParseResult.Error(Issue(schemaNode.line, s.pSchemaNotInt))
        if (schema > CURRENT_SCHEMA) {
            return ParseResult.Error(Issue(schemaNode.line, s.pSchemaTooNew(schema, CURRENT_SCHEMA)))
        }
        if (schema < 1) return ParseResult.Error(Issue(schemaNode.line, s.pSchemaUnknown(schema)))

        val tilesNode = root.entry("tiles")
        if (tilesNode !is YamlList) {
            return ParseResult.Error(Issue(tilesNode?.line ?: root.line, s.pTilesNotList))
        }

        val ctx = Context(s)
        root.entries.keys.filter { it.content !in TOP_KEYS && it.content !in extraTopKeys }.forEach {
            ctx.warn(it.line, s.pUnknownKey(it.content))
        }
        val people = parsePeople(root.entry("people"), ctx)
        val tiles = parseTiles(tilesNode, ctx)
        val content = Content(people = people, tiles = tiles)
        return ParseResult.Ok(content, ctx.warnings)
    }

    private class Context(val s: Strings) {
        val warnings = mutableListOf<Issue>()
        val tileIds = mutableSetOf<String>()
        val personIds = mutableSetOf<String>()
        fun warn(line: Int?, msg: String) {
            warnings += Issue(line, msg)
        }

        fun freshId(prefix: String, used: MutableSet<String>): String {
            var n = used.size + 1
            while ("$prefix-$n" in used) n++
            return "$prefix-$n".also { used += it }
        }
    }

    // ---- Personen ----

    private fun parsePeople(node: YamlNode?, ctx: Context): List<Person> {
        val s = ctx.s
        if (node == null || node is YamlNull) return emptyList()
        if (node !is YamlList) {
            ctx.warn(node.line, s.pPeopleNotList)
            return emptyList()
        }
        // Erst alle gültigen ids sammeln, damit neu vergebene nicht mit späteren kollidieren.
        node.items.forEach { (it as? YamlMap)?.string("id")?.let { id -> if (ID_PATTERN.matches(id)) ctx.personIds.add(id) } }
        val seen = mutableSetOf<String>()
        return node.items.mapNotNull { item ->
            if (item !is YamlMap) {
                ctx.warn(item.line, s.pPersonNotMap)
                return@mapNotNull null
            }
            item.entries.keys.filter { it.content !in PERSON_KEYS }.forEach {
                ctx.warn(it.line, s.pUnknownPersonKey(it.content))
            }
            val name = item.string("name")?.trim().orEmpty()
            if (name.isEmpty()) {
                ctx.warn(item.line, s.pPersonNoName)
                return@mapNotNull null
            }
            val rawId = item.string("id")
            val id = if (rawId != null && ID_PATTERN.matches(rawId) && seen.add(rawId)) {
                rawId
            } else {
                ctx.warn(item.line, if (rawId == null) s.pPersonNoId(name) else s.pInvalidId(rawId))
                ctx.freshId("person", ctx.personIds).also { seen += it }
            }
            Person(
                id = id,
                name = name,
                dative = item.string("dative")?.trim()?.ifEmpty { null } ?: name,
                accusative = item.string("accusative")?.trim()?.ifEmpty { null } ?: name,
                animal = item.bool("animal", ctx) ?: false,
                motif = parseMotif(item, ctx, s.personRef(name), warnIfMissing = false),
            )
        }
    }

    // ---- Kacheln ----

    private fun parseTiles(list: YamlList, ctx: Context): List<Tile> {
        collectIds(list, ctx)
        val seen = mutableSetOf<String>()
        return parseTileList(list, ctx, seen)
    }

    private fun collectIds(list: YamlList, ctx: Context) {
        for (item in list.items) {
            val map = item as? YamlMap ?: continue
            map.string("id")?.let { if (ID_PATTERN.matches(it)) ctx.tileIds.add(it) }
            (map.entry("children") as? YamlList)?.let { collectIds(it, ctx) }
        }
    }

    private fun parseTileList(list: YamlList, ctx: Context, seen: MutableSet<String>): List<Tile> =
        list.items.mapNotNull { item ->
            if (item !is YamlMap) {
                ctx.warn(item.line, ctx.s.pTileNotMap)
                null
            } else {
                parseTile(item, ctx, seen)
            }
        }

    private fun parseTile(map: YamlMap, ctx: Context, seen: MutableSet<String>): Tile {
        val s = ctx.s
        map.entries.keys.filter { it.content !in TILE_KEYS }.forEach {
            ctx.warn(it.line, s.pUnknownKey(it.content))
        }
        var label = map.string("label")?.trim()?.ifEmpty { null }
        var text = map.string("text")?.trim()?.ifEmpty { null }
        var sentence = map.string("sentence")?.trim()?.ifEmpty { null }
        var speak = map.bool("speak", ctx) ?: true

        val childrenNode = map.entry("children")
        val children = when (childrenNode) {
            null, is YamlNull -> emptyList()
            is YamlList -> parseTileList(childrenNode, ctx, seen)
            else -> {
                ctx.warn(childrenNode.line, s.pChildrenNotList)
                emptyList()
            }
        }
        val name = label ?: text ?: sentence ?: s.noLabel
        val where = s.tileRef(name)

        val rawId = map.string("id")
        val id = if (rawId != null && ID_PATTERN.matches(rawId) && seen.add(rawId)) {
            rawId
        } else {
            ctx.warn(map.line, if (rawId == null) s.pTileNoId(where) else s.pTileInvalidId(where, rawId))
            ctx.freshId("tile", ctx.tileIds).also { seen += it }
        }

        if (label != null && ELLIPSIS_END.containsMatchIn(label)) {
            ctx.warn(map.line, s.pEllipsis(where))
            label = label.replace(ELLIPSIS_END, "").ifEmpty { null }
        }
        if (children.isNotEmpty() && sentence != null) {
            ctx.warn(map.line, s.pChildrenAndSentence(where))
            sentence = null
        }
        if (!speak && children.isEmpty()) {
            ctx.warn(map.line, s.pSpeakFalseWithoutChildren(where))
            speak = true
        }
        if (label == null) {
            if (text != null || sentence != null) {
                ctx.warn(map.line, s.pNoLabelUsesText(where))
                label = text ?: sentence
            } else {
                ctx.warn(map.line, s.pNoLabelNoText(id))
                label = ""
            }
        }
        if (!speak) {
            text = null
        } else if (sentence != null) {
            text = null
        } else if (text == null) {
            ctx.warn(map.line, s.pNoTextUsesLabel(where))
            text = label
        }

        val color = map.string("color")?.trim()?.let {
            if (COLOR_PATTERN.matches(it)) {
                it.substring(1).toInt(16)
            } else {
                ctx.warn(map.line, s.pBadColor(where, it))
                null
            }
        }
        val only = map.string("only")?.trim()?.let {
            Only.fromYaml(it) ?: run {
                ctx.warn(map.line, s.pBadOnly(where, it))
                null
            }
        }
        return Tile(
            id = id,
            label = label ?: "",
            text = text,
            sentence = sentence,
            speak = speak,
            motif = parseMotif(map, ctx, where, warnIfMissing = true),
            color = color,
            only = only,
            children = children,
        )
    }

    // ---- Motiv ----

    private fun parseMotif(map: YamlMap, ctx: Context, where: String, warnIfMissing: Boolean): Motif {
        val s = ctx.s
        var image = map.string("image")?.trim()?.ifEmpty { null }
        val emojiRaw = map.string("emoji")?.trim()?.ifEmpty { null }
        if (image != null) {
            val normalized = normalizeImagePath(image)
            if (normalized == null) {
                ctx.warn(map.line, s.pBadImagePath(where, image))
            }
            image = normalized
        }
        var emoji: String? = null
        if (emojiRaw != null) {
            val split = Emoji.split(emojiRaw)
            if (split.hadOtherText) ctx.warn(map.line, s.pEmojiOtherText(where))
            if (split.emojis.size > 3) ctx.warn(map.line, s.pTooManyEmojis(where))
            emoji = split.emojis.take(3).joinToString("").ifEmpty { null }
        }
        if (image != null && emoji != null) {
            ctx.warn(map.line, s.pImageAndEmoji(where))
            emoji = null
        }
        if (warnIfMissing && image == null && emoji == null) {
            ctx.warn(map.line, s.pNoMotif(where))
        }
        return Motif(image = image, emoji = emoji)
    }

    /** Relativer Pfad mit `/`, ohne `..` und nicht absolut; sonst `null` (ADR 0006). */
    fun normalizeImagePath(path: String): String? {
        val p = path.replace('\\', '/')
        if (p.startsWith("/") || Regex("^[A-Za-z]:").containsMatchIn(p)) return null
        val parts = p.split('/').filter { it.isNotEmpty() && it != "." }
        if (parts.isEmpty() || parts.any { it == ".." }) return null
        return parts.joinToString("/")
    }

    // ---- Hilfen ----

    private val YamlNode.line: Int get() = location.line

    private fun YamlMap.entry(key: String): YamlNode? =
        entries.entries.firstOrNull { it.key.content == key }?.value

    private fun YamlMap.string(key: String): String? = when (val n = entry(key)) {
        is YamlScalar -> n.content
        else -> null
    }

    private fun YamlMap.bool(key: String, ctx: Context): Boolean? {
        val n = entry(key) as? YamlScalar ?: return null
        return when (n.content.trim().lowercase()) {
            "true", "yes", "on" -> true
            "false", "no", "off" -> false
            else -> {
                ctx.warn(n.location.line, ctx.s.pNotBoolean(key, n.content))
                null
            }
        }
    }
}
