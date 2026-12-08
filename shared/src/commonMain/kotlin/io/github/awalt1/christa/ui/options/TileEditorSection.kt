package io.github.awalt1.christa.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.content.ContentEdit
import io.github.awalt1.christa.content.ContentMerge
import io.github.awalt1.christa.content.PendingTile
import io.github.awalt1.christa.content.TileMark
import io.github.awalt1.christa.content.Emoji
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.Only
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.content.TileTree
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.platform.EmojiEntry
import io.github.awalt1.christa.ui.EmojiView
import io.github.awalt1.christa.ui.Look
import io.github.awalt1.christa.ui.MotifView
import io.github.awalt1.christa.ui.TileCard
import io.github.awalt1.christa.ui.tileColor
import kotlinx.coroutines.launch

/** Farbvorschläge für den Rand (Themenfarben des Standardinhalts, ADR 0020). Rot bleibt dem Notfall vorbehalten. */
private val PALETTE = listOf(0x607D8B, 0x1E88E5, 0xFB8C00, 0x43A047, 0xF9A825, 0x8E24AA, 0xD81B60, 0x00897B, 0x6D4C41)

/** Kacheln anlegen, bearbeiten, sortieren und löschen (ADR 0007, 0015, 0016, 0017). Änderungen werden sofort gespeichert. */
@Composable
fun TileEditorSection(c: AppController) {
    val scope = rememberCoroutineScope()
    var path by remember { mutableStateOf(listOf<String>()) }
    var editing by remember { mutableStateOf<Tile?>(null) }
    var isNew by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Tile?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPending by remember { mutableStateOf(false) }
    var placing by remember { mutableStateOf<PendingTile?>(null) }
    var discarding by remember { mutableStateOf<PendingTile?>(null) }
    val str = c.strings

    // Kennzeichen „eigene“ / „geändert“ gegenüber dem Ausgangsstand (ADR 0032). Der wird nur neu gelesen, wenn der
    // Inhalt als Ganzes ersetzt wurde.
    val baseTiles by produceState<List<Tile>?>(null, c.baseGeneration, c.settings.effectiveLanguage) {
        value = runCatching { c.services.storage.loadBaseTiles(c.settings.effectiveLanguage) }.getOrNull()
    }
    val marks = remember(baseTiles, c.content) {
        baseTiles?.let { ContentMerge.marks(it, c.content.tiles) }.orEmpty()
    }

    fun pendingAction(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
                error = null
            } catch (e: Exception) {
                error = str.saveFailed(e.message)
            }
        }
    }

    val currentLevel = ContentEdit.level(c.content, path)
    // Pfad gibt es nicht mehr (z. B. nach einem Import): zurück zur Startseite.
    androidx.compose.runtime.LaunchedEffect(currentLevel == null) { if (currentLevel == null) path = emptyList() }
    val level = currentLevel ?: c.content.tiles
    val crumbs = buildList {
        var list = c.content.tiles
        for (id in path) {
            val t = list.firstOrNull { it.id == id } ?: break
            add(t)
            list = t.children
        }
    }

    fun save(transform: (io.github.awalt1.christa.content.Content) -> io.github.awalt1.christa.content.Content) {
        scope.launch {
            try {
                c.saveContent(transform(c.content))
                error = null
            } catch (e: Exception) {
                error = str.saveFailed(e.message)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        placing?.let { p ->
            // Einsortieren: Ebene öffnen, dann hier ablegen.
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Look.surface).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(str.pendingPlacing(p.tile.label.ifEmpty { str.noLabel }), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Button(onClick = {
                    placing = null
                    pendingAction { c.placePending(p, path) }
                }) { Text(str.pendingPlaceHere) }
                TextButton(onClick = { placing = null }) { Text(str.cancel) }
            }
        }
        if (c.pending.isNotEmpty() && placing == null) {
            OutlinedButton(onClick = { showPending = !showPending }) {
                Text((if (showPending) "▾ " else "▸ ") + str.pendingHint(c.pending.size), color = Look.emergency)
            }
            if (showPending) {
                Text(str.pendingInfo, color = Look.textMuted)
                for (p in c.pending) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Look.surface)
                            .border(width = 2.dp, color = tileColor(p.tile.color), shape = RoundedCornerShape(10.dp)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MotifView(p.tile.motif, c.services.images, Modifier.size(44.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            val label = if (p.tile.hasChildren) TileTree.withEllipsis(p.tile.label) else p.tile.label
                            Text(label.ifEmpty { str.noLabel }, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            Text(str.pendingOrigin(p.origin.joinToString(" › ")), color = Look.textMuted, maxLines = 1)
                        }
                        OutlinedButton(onClick = { placing = p; showPending = false }) { Text(str.pendingPlace) }
                        TextButton(onClick = { discarding = p }) { Text(str.pendingDiscard, color = Look.emergency) }
                    }
                }
                HorizontalDivider()
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { path = emptyList() }) { Text(str.home, fontSize = 16.sp) }
            crumbs.forEachIndexed { i, t ->
                Text("›", color = Look.textMuted)
                TextButton(onClick = { path = path.take(i + 1) }) { Text(t.label.ifEmpty { str.noLabel }, fontSize = 16.sp) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val parentColor = crumbs.lastOrNull()?.color
                editing = Tile(id = "", label = "", text = "", color = parentColor)
                isNew = true
            }) { Text(str.addTile) }
            if (path.isNotEmpty()) OutlinedButton(onClick = { path = path.dropLast(1) }) { Text(str.levelUp) }
        }
        if (crumbs.isNotEmpty() && level.isEmpty()) {
            Text(str.noChildrenHint, color = Look.textMuted)
        }
        error?.let { Text(it, color = Look.emergency) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(level, key = { _, t -> t.id }) { i, t ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Look.surface)
                        .border(width = 4.dp, color = tileColor(t.color), shape = RoundedCornerShape(10.dp)).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MotifView(t.motif, c.services.images, Modifier.size(52.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (t.hasChildren) TileTree.withEllipsis(t.label) else t.label, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            marks[t.id]?.let { m ->
                                Text(
                                    if (m == TileMark.ADDED) str.markAdded else str.markChanged,
                                    Modifier.clip(RoundedCornerShape(6.dp)).background(Look.textMuted.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                    fontSize = 13.sp,
                                    color = Look.textMuted,
                                )
                            }
                        }
                        Text(describe(str, t), color = Look.textMuted, maxLines = 1)
                    }
                    TextButton(enabled = i > 0, onClick = { save { ContentEdit.move(it, path, t.id, -1) } }) { Text("▲") }
                    TextButton(enabled = i < level.size - 1, onClick = { save { ContentEdit.move(it, path, t.id, 1) } }) { Text("▼") }
                    OutlinedButton(onClick = { path = path + t.id }) { Text(if (t.hasChildren) str.openChildren(t.children.size) else str.addChildren) }
                    Spacer(Modifier.width(6.dp))
                    OutlinedButton(onClick = { editing = t; isNew = false }) { Text(str.edit) }
                    TextButton(onClick = { deleting = t }) { Text(str.delete, color = Look.emergency) }
                }
            }
        }
    }

    editing?.let { t ->
        TileDialog(
            c, t, isNew,
            onCancel = { editing = null },
            onSave = { updated ->
                editing = null
                save { content ->
                    val withId = if (isNew) updated.copy(id = ContentEdit.newId(content, updated.label)) else updated
                    ContentEdit.upsert(content, path, withId)
                }
            },
        )
    }
    discarding?.let { p ->
        AlertDialog(
            onDismissRequest = { discarding = null },
            title = { Text(str.pendingDiscardTitle(p.tile.label)) },
            text = { Text(str.pendingDiscardText) },
            confirmButton = {
                Button(onClick = {
                    discarding = null
                    pendingAction { c.discardPending(p) }
                }) { Text(str.pendingDiscard) }
            },
            dismissButton = { TextButton(onClick = { discarding = null }) { Text(str.cancel) } },
        )
    }
    deleting?.let { t ->
        val n = ContentEdit.countDescendants(t)
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(str.deleteTitle(t.label)) },
            text = { Text(str.deleteTileText(n)) },
            confirmButton = { Button(onClick = { deleting = null; save { ContentEdit.delete(it, path, t.id) } }) { Text(str.delete) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(str.cancel) } },
        )
    }
}

private fun describe(s: Strings, t: Tile): String = when {
    !t.speak -> s.describeTopic
    t.sentence != null -> s.describeSentence(t.sentence)
    t.hasChildren -> s.describeStart(t.text)
    else -> s.describeSpeaks(t.text)
} + when (t.only) {
    Only.HUMANS -> s.onlyHumansSuffix
    Only.ANIMALS -> s.onlyAnimalsSuffix
    null -> ""
}

private enum class SpeakMode(val title: (Strings) -> String) {
    TEXT({ it.modeText }),
    SENTENCE({ it.modeSentence }),
    NONE({ it.modeNone }),
}

@Composable
private fun TileDialog(c: AppController, original: Tile, isNew: Boolean, onCancel: () -> Unit, onSave: (Tile) -> Unit) {
    val scope = rememberCoroutineScope()
    val str = c.strings
    var label by remember { mutableStateOf(original.label) }
    var mode by remember {
        mutableStateOf(
            when {
                !original.speak -> SpeakMode.NONE
                original.sentence != null -> SpeakMode.SENTENCE
                else -> SpeakMode.TEXT
            },
        )
    }
    var spoken by remember { mutableStateOf(original.sentence ?: original.text.orEmpty()) }
    // Beim Anlegen folgt der gesprochene Text der Beschriftung, bis man ihn selbst ändert (ADR 0017).
    var spokenTouched by remember { mutableStateOf(!isNew) }
    var color by remember { mutableStateOf(original.color) }
    var only by remember { mutableStateOf(original.only) }
    var motif by remember { mutableStateOf(original.motif) }
    var picking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val hasChildren = original.hasChildren

    val result = original.copy(
        label = label.trim(),
        text = if (mode == SpeakMode.TEXT) spoken.trim() else null,
        sentence = if (mode == SpeakMode.SENTENCE) spoken.trim() else null,
        speak = mode != SpeakMode.NONE,
        color = color,
        only = only,
        motif = motif,
    )
    val valid = result.label.isNotEmpty() && !motif.isEmpty && (mode == SpeakMode.NONE || spoken.isNotBlank())

    AlertDialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.88f),
        title = { Text(if (isNew) str.addTile else str.editTile) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        label,
                        {
                            label = it
                            if (!spokenTouched) spoken = it
                        },
                        label = { Text(str.labelField) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(str.spokenOnTap, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == SpeakMode.TEXT, onClick = { mode = SpeakMode.TEXT }, label = { Text(SpeakMode.TEXT.title(str)) })
                        FilterChip(
                            selected = mode == SpeakMode.SENTENCE, enabled = !hasChildren,
                            onClick = { mode = SpeakMode.SENTENCE }, label = { Text(SpeakMode.SENTENCE.title(str)) },
                        )
                        FilterChip(
                            selected = mode == SpeakMode.NONE, enabled = hasChildren,
                            onClick = { mode = SpeakMode.NONE }, label = { Text(SpeakMode.NONE.title(str)) },
                        )
                    }
                    Text(
                        when (mode) {
                            SpeakMode.TEXT -> str.modeTextHint
                            SpeakMode.SENTENCE -> str.modeSentenceHint
                            SpeakMode.NONE -> str.modeNoneHint
                        } + if (!hasChildren) str.modeNoneNeedsChildren else "",
                        color = Look.textMuted, fontSize = 14.sp,
                    )
                    if (mode != SpeakMode.NONE) {
                        OutlinedTextField(
                            spoken,
                            {
                                spoken = it
                                spokenTouched = true
                            },
                            label = { Text(if (mode == SpeakMode.SENTENCE) str.sentenceField else str.textField) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(str.insertPerson, color = Look.textMuted, fontSize = 14.sp)
                            val placeholders = listOf("{name}" to str.placeholderName, "{dative}" to str.placeholderDative, "{accusative}" to str.placeholderAccusative)
                            // Dativ und Akkusativ gibt es nur im Deutschen (ADR 0016, 0025).
                            for ((p, hint) in if (c.settings.effectiveLanguage == io.github.awalt1.christa.i18n.Language.DE) placeholders else placeholders.take(1)) {
                                TextButton(onClick = { spoken = (spoken.trimEnd() + " " + p).trim(); spokenTouched = true }) { Text("$p ($hint)") }
                            }
                        }
                    }
                    HorizontalDivider()
                    Text(str.motif, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { picking = true }) { Text(str.pickEmoji) }
                        OutlinedButton(onClick = {
                            scope.launch {
                                val bytes = c.services.exchange.pickImage() ?: return@launch
                                val p = c.services.storage.importImage(bytes, ContentEdit.slug(label).ifEmpty { "kachel" })
                                if (p == null) status = str.imageUnreadable else {
                                    motif = Motif(image = p)
                                    status = null
                                }
                            }
                        }) { Text(str.pickImage) }
                        if (motif.isEmpty) Text(str.chooseMotif, color = Look.emergency, fontSize = 14.sp)
                    }
                    status?.let { Text(it, color = Look.emergency) }
                    HorizontalDivider()
                    Text(str.borderColor, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ColorDot(Look.defaultTileColor, color == null) { color = null }
                        for (p in PALETTE) ColorDot(tileColor(p), color == p) { color = p }
                    }
                    Text(str.forWhichPeople, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = only == null, onClick = { only = null }, label = { Text(str.all) })
                        FilterChip(selected = only == Only.HUMANS, onClick = { only = Only.HUMANS }, label = { Text(str.onlyHumans) })
                        FilterChip(selected = only == Only.ANIMALS, onClick = { only = Only.ANIMALS }, label = { Text(str.onlyAnimals) })
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(str.preview, color = Look.textMuted)
                    TileCard(
                        label = if (hasChildren) TileTree.withEllipsis(result.label) else result.label,
                        motif = motif,
                        color = tileColor(color),
                        images = c.services.images,
                        flashTrigger = null,
                        modifier = Modifier.size(200.dp),
                    )
                }
            }
        },
        confirmButton = { Button(enabled = valid, onClick = { onSave(result) }) { Text(str.save) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(str.cancel) } },
    )

    if (picking) {
        EmojiPicker(c, initial = motif.emoji, onCancel = { picking = false }) {
            picking = false
            motif = Motif(emoji = it)
        }
    }
}

@Composable
private fun ColorDot(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(color)
            .border(if (selected) 4.dp else 1.dp, if (selected) Look.text else Look.buttonBorder, CircleShape)
            .clickable(onClick = onClick),
    )
}

/** OpenMoji-Gruppen in der Reihenfolge der Auswahl. */
private val GROUPS = listOf(
    "smileys-emotion", "people-body", "animals-nature", "food-drink", "travel-places", "activities", "objects", "symbols", "flags",
)

/** Auswahl aus allen Emojis mit Textsuche in der eingestellten Sprache und Kategorien; ein bis drei Emojis (ADR 0007, 0025). */
@Composable
fun EmojiPicker(c: AppController, initial: String?, onCancel: () -> Unit, onPick: (String) -> Unit) {
    val catalog by produceState(emptyList<EmojiEntry>()) { value = c.services.images.emojiCatalog() }
    val str = c.strings
    val language = c.settings.effectiveLanguage
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf(GROUPS[0]) }
    var chosen by remember { mutableStateOf(initial?.let { Emoji.split(it).emojis.take(3) } ?: emptyList()) }
    val shown = remember(catalog, query, group, language) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            catalog.filter { it.group == group }
        } else {
            // Treffer am Wortanfang zuerst.
            val words = q.split(' ').filter { it.isNotEmpty() }
            catalog.filter { e -> words.all { e.keywords(language).contains(it) } }
                .sortedBy { e -> if (e.keywords(language).split(" | ").any { k -> k.startsWith(words[0]) }) 0 else 1 }
        }
    }

    AlertDialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.88f),
        title = { Text(str.emojiPickerTitle) },
        text = {
            Column(Modifier.height(560.dp).width(760.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(str.emojiChosen, fontWeight = FontWeight.SemiBold)
                    if (chosen.isEmpty()) Text(str.emojiNoneYet, color = Look.textMuted)
                    chosen.forEachIndexed { i, e ->
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).clickable { chosen = chosen.filterIndexed { j, _ -> j != i } }) {
                            EmojiView(e, c.services.images, 44.dp)
                        }
                    }
                    if (chosen.isNotEmpty()) Text(str.emojiTapToRemove, color = Look.textMuted, fontSize = 13.sp)
                }
                OutlinedTextField(query, { query = it }, label = { Text(str.emojiSearch) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (query.isBlank()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GROUPS) { id -> FilterChip(selected = group == id, onClick = { group = id }, label = { Text(str.emojiGroup(id) ?: id) }) }
                    }
                }
                if (catalog.isEmpty()) Text(str.loading, color = Look.textMuted)
                LazyVerticalGrid(GridCells.Adaptive(60.dp), Modifier.weight(1f)) {
                    items(shown, key = { it.emoji }) { e ->
                        Box(
                            Modifier.padding(3.dp).clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = chosen.size < 3) { chosen = chosen + e.emoji }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) { EmojiView(e.emoji, c.services.images, 48.dp) }
                    }
                }
            }
        },
        confirmButton = { Button(enabled = chosen.isNotEmpty(), onClick = { onPick(chosen.joinToString("")) }) { Text(str.apply) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(str.cancel) } },
    )
}
