package io.github.awalt1.christa.content

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlNode
import com.charleskorn.kaml.YamlNull
import com.charleskorn.kaml.YamlScalar

/** Ein Hinweis aus der Prüfung, mit Zeile in der YAML, falls bekannt. */
data class Issue(val line: Int?, val message: String) {
    override fun toString(): String = if (line != null) "Zeile $line: $message" else message
}

/** Ergebnis des Einlesens: Entweder ein Inhalt (mit Warnungen) oder ein Fehler, der den Import ablehnt. */
sealed interface ParseResult {
    data class Ok(val content: Content, val warnings: List<Issue>) : ParseResult
    data class Error(val error: Issue) : ParseResult
}

/**
 * Liest und prüft `content.yaml` nach ADR 0017 (mit ADR 0015, 0016, 0018).
 * Fehler lehnen ab, alles andere sind Warnungen, und der Inhalt wird so gut wie möglich übernommen.
 */
object ContentParser {
    private val ID_PATTERN = Regex("^[a-z0-9-]+$")
    private val COLOR_PATTERN = Regex("^#[0-9A-Fa-f]{6}$")
    private val TILE_KEYS = setOf("id", "label", "text", "sentence", "speak", "image", "emoji", "color", "only", "children")
    private val PERSON_KEYS = setOf("id", "name", "dative", "accusative", "animal", "image", "emoji")
    private val TOP_KEYS = setOf("schema", "exported", "app_version", "people", "tiles")
    private val ELLIPSIS_END = Regex("\\s*(…|\\.\\.\\.)$")

    fun parse(yaml: String): ParseResult {
        val root = try {
            Yaml.default.parseToYamlNode(yaml)
        } catch (e: Exception) {
            val line = (e as? com.charleskorn.kaml.YamlException)?.line
            return ParseResult.Error(Issue(line, "YAML nicht lesbar: ${e.message?.lineSequence()?.firstOrNull() ?: e::class.simpleName}"))
        }
        if (root !is YamlMap) return ParseResult.Error(Issue(root.line, "Die Datei ist keine YAML-Zuordnung."))

        val schemaNode = root.entry("schema")
            ?: return ParseResult.Error(Issue(root.line, "Schlüssel „schema“ fehlt."))
        val schema = (schemaNode as? YamlScalar)?.content?.trim()?.toIntOrNull()
            ?: return ParseResult.Error(Issue(schemaNode.line, "„schema“ ist keine ganze Zahl."))
        if (schema > CURRENT_SCHEMA) {
            return ParseResult.Error(Issue(schemaNode.line, "Schema $schema ist neuer als diese App (kennt $CURRENT_SCHEMA). Bitte die App aktualisieren."))
        }
        if (schema < 1) return ParseResult.Error(Issue(schemaNode.line, "Unbekannte Schema-Version $schema."))

        val tilesNode = root.entry("tiles")
        if (tilesNode !is YamlList) {
            return ParseResult.Error(Issue(tilesNode?.line ?: root.line, "Unter „tiles“ steht keine Liste von Kacheln."))
        }

        val ctx = Context()
        root.entries.keys.filter { it.content !in TOP_KEYS }.forEach {
            ctx.warn(it.line, "Unbekannter Schlüssel „${it.content}“ wird ignoriert.")
        }
        val people = parsePeople(root.entry("people"), ctx)
        val tiles = parseTiles(tilesNode, ctx)
        val content = Content(people = people, tiles = tiles)
        return ParseResult.Ok(content, ctx.warnings)
    }

    private class Context {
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
        if (node == null || node is YamlNull) return emptyList()
        if (node !is YamlList) {
            ctx.warn(node.line, "„people“ ist keine Liste und wird ignoriert.")
            return emptyList()
        }
        // Erst alle gültigen ids sammeln, damit neu vergebene nicht mit späteren kollidieren.
        node.items.forEach { (it as? YamlMap)?.string("id")?.let { id -> if (ID_PATTERN.matches(id)) ctx.personIds.add(id) } }
        val seen = mutableSetOf<String>()
        return node.items.mapNotNull { item ->
            if (item !is YamlMap) {
                ctx.warn(item.line, "Eintrag in „people“ ist keine Zuordnung und wird übersprungen.")
                return@mapNotNull null
            }
            item.entries.keys.filter { it.content !in PERSON_KEYS }.forEach {
                ctx.warn(it.line, "Unbekannter Schlüssel „${it.content}“ bei einer Person wird ignoriert.")
            }
            val name = item.string("name")?.trim().orEmpty()
            if (name.isEmpty()) {
                ctx.warn(item.line, "Person ohne „name“ wird übersprungen.")
                return@mapNotNull null
            }
            val rawId = item.string("id")
            val id = if (rawId != null && ID_PATTERN.matches(rawId) && seen.add(rawId)) {
                rawId
            } else {
                ctx.warn(item.line, if (rawId == null) "Person „$name“ hat keine id, eine neue wird vergeben." else "id „$rawId“ ist ungültig oder doppelt, eine neue wird vergeben.")
                ctx.freshId("person", ctx.personIds).also { seen += it }
            }
            Person(
                id = id,
                name = name,
                dative = item.string("dative")?.trim()?.ifEmpty { null } ?: name,
                accusative = item.string("accusative")?.trim()?.ifEmpty { null } ?: name,
                animal = item.bool("animal", ctx) ?: false,
                motif = parseMotif(item, ctx, "Person „$name“", warnIfMissing = false),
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
                ctx.warn(item.line, "Eintrag ist keine Kachel (keine Zuordnung) und wird übersprungen.")
                null
            } else {
                parseTile(item, ctx, seen)
            }
        }

    private fun parseTile(map: YamlMap, ctx: Context, seen: MutableSet<String>): Tile {
        map.entries.keys.filter { it.content !in TILE_KEYS }.forEach {
            ctx.warn(it.line, "Unbekannter Schlüssel „${it.content}“ wird ignoriert.")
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
                ctx.warn(childrenNode.line, "„children“ ist keine Liste und wird ignoriert.")
                emptyList()
            }
        }
        val name = label ?: text ?: sentence ?: "(ohne Beschriftung)"
        val where = "Kachel „$name“"

        val rawId = map.string("id")
        val id = if (rawId != null && ID_PATTERN.matches(rawId) && seen.add(rawId)) {
            rawId
        } else {
            ctx.warn(map.line, if (rawId == null) "$where hat keine id, eine neue wird vergeben." else "$where: id „$rawId“ ist ungültig oder doppelt, eine neue wird vergeben.")
            ctx.freshId("tile", ctx.tileIds).also { seen += it }
        }

        if (label != null && ELLIPSIS_END.containsMatchIn(label)) {
            ctx.warn(map.line, "$where: „…“ am Ende des label wird entfernt, die App setzt es selbst (ADR 0018).")
            label = label.replace(ELLIPSIS_END, "").ifEmpty { null }
        }
        if (children.isNotEmpty() && sentence != null) {
            ctx.warn(map.line, "$where hat „children“ und „sentence“, „sentence“ wird ignoriert.")
            sentence = null
        }
        if (!speak && children.isEmpty()) {
            ctx.warn(map.line, "$where: „speak: false“ gilt nur mit „children“ und wird ignoriert.")
            speak = true
        }
        if (label == null) {
            if (text != null || sentence != null) {
                ctx.warn(map.line, "$where hat kein „label“, der Text wird angezeigt.")
                label = text ?: sentence
            } else {
                ctx.warn(map.line, "Kachel ohne „label“ und ohne Text (id „$id“).")
                label = ""
            }
        }
        if (!speak) {
            text = null
        } else if (sentence != null) {
            text = null
        } else if (text == null) {
            ctx.warn(map.line, "$where hat keinen „text“, das label wird gesprochen.")
            text = label
        }

        val color = map.string("color")?.trim()?.let {
            if (COLOR_PATTERN.matches(it)) {
                it.substring(1).toInt(16)
            } else {
                ctx.warn(map.line, "$where: Farbe „$it“ ist kein Hex-Wert #RRGGBB, es gilt die Standardfarbe.")
                null
            }
        }
        val only = map.string("only")?.trim()?.let {
            Only.fromYaml(it) ?: run {
                ctx.warn(map.line, "$where: „only: $it“ ist ungültig und gilt als „für alle“.")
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
        var image = map.string("image")?.trim()?.ifEmpty { null }
        val emojiRaw = map.string("emoji")?.trim()?.ifEmpty { null }
        if (image != null) {
            val normalized = normalizeImagePath(image)
            if (normalized == null) {
                ctx.warn(map.line, "$where: Bildpfad „$image“ ist ungültig (absolut oder mit „..“) und wird ignoriert.")
            }
            image = normalized
        }
        var emoji: String? = null
        if (emojiRaw != null) {
            val split = Emoji.split(emojiRaw)
            if (split.hadOtherText) ctx.warn(map.line, "$where: Im Feld „emoji“ steht anderer Text, er wird ignoriert.")
            if (split.emojis.size > 3) ctx.warn(map.line, "$where: Mehr als drei Emojis, es gelten die ersten drei.")
            emoji = split.emojis.take(3).joinToString("").ifEmpty { null }
        }
        if (image != null && emoji != null) {
            ctx.warn(map.line, "$where hat „image“ und „emoji“, das Bild hat Vorrang.")
            emoji = null
        }
        if (warnIfMissing && image == null && emoji == null) {
            ctx.warn(map.line, "$where hat kein Motiv, es erscheint ein Platzhalter.")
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
                ctx.warn(n.location.line, "„$key: ${n.content}“ ist kein Wahrheitswert und wird ignoriert.")
                null
            }
        }
    }
}
