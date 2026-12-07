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
import io.github.awalt1.christa.content.Emoji
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.Only
import io.github.awalt1.christa.content.Tile
import io.github.awalt1.christa.content.TileTree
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
                error = "Speichern fehlgeschlagen: ${e.message}"
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { path = emptyList() }) { Text("Startseite", fontSize = 16.sp) }
            crumbs.forEachIndexed { i, t ->
                Text("›", color = Look.textMuted)
                TextButton(onClick = { path = path.take(i + 1) }) { Text(t.label.ifEmpty { "(ohne Beschriftung)" }, fontSize = 16.sp) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val parentColor = crumbs.lastOrNull()?.color
                editing = Tile(id = "", label = "", text = "", color = parentColor)
                isNew = true
            }) { Text("Kachel hinzufügen") }
            if (path.isNotEmpty()) OutlinedButton(onClick = { path = path.dropLast(1) }) { Text("Eine Ebene hoch") }
        }
        if (crumbs.isNotEmpty() && level.isEmpty()) {
            Text(
                "Diese Kachel hat noch keine Unterkacheln. Sobald hier Kacheln stehen, öffnet sie eine Ebene, statt einen Satz zu sprechen.",
                color = Look.textMuted,
            )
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
                        Text(if (t.hasChildren) TileTree.withEllipsis(t.label) else t.label, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text(describe(t), color = Look.textMuted, maxLines = 1)
                    }
                    TextButton(enabled = i > 0, onClick = { save { ContentEdit.move(it, path, t.id, -1) } }) { Text("▲") }
                    TextButton(enabled = i < level.size - 1, onClick = { save { ContentEdit.move(it, path, t.id, 1) } }) { Text("▼") }
                    OutlinedButton(onClick = { path = path + t.id }) { Text(if (t.hasChildren) "Öffnen (${t.children.size})" else "Unterkacheln") }
                    Spacer(Modifier.width(6.dp))
                    OutlinedButton(onClick = { editing = t; isNew = false }) { Text("Bearbeiten") }
                    TextButton(onClick = { deleting = t }) { Text("Löschen", color = Look.emergency) }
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
    deleting?.let { t ->
        val n = ContentEdit.countDescendants(t)
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("„${t.label}“ löschen?") },
            text = { Text(if (n > 0) "Mit der Kachel werden auch ihre $n Unterkacheln gelöscht." else "Die Kachel wird gelöscht.") },
            confirmButton = { Button(onClick = { deleting = null; save { ContentEdit.delete(it, path, t.id) } }) { Text("Löschen") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Abbrechen") } },
        )
    }
}

private fun describe(t: Tile): String = when {
    !t.speak -> "Thema (wird nicht gesprochen)"
    t.sentence != null -> "Ganzer Satz: „${t.sentence}“"
    t.hasChildren -> "Satzanfang: „${t.text}“"
    else -> "Spricht: „${t.text}“"
} + when (t.only) {
    Only.HUMANS -> " · nur Menschen"
    Only.ANIMALS -> " · nur Tiere"
    null -> ""
}

private enum class SpeakMode(val title: String) { TEXT("Baustein"), SENTENCE("Ganzer Satz"), NONE("Nichts (Thema)") }

@Composable
private fun TileDialog(c: AppController, original: Tile, isNew: Boolean, onCancel: () -> Unit, onSave: (Tile) -> Unit) {
    val scope = rememberCoroutineScope()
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
        title = { Text(if (isNew) "Kachel hinzufügen" else "Kachel bearbeiten") },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        label,
                        {
                            label = it
                            if (!spokenTouched) spoken = it
                        },
                        label = { Text("Beschriftung (wird angezeigt, nie gesprochen)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Beim Antippen wird gesprochen:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == SpeakMode.TEXT, onClick = { mode = SpeakMode.TEXT }, label = { Text(SpeakMode.TEXT.title) })
                        FilterChip(
                            selected = mode == SpeakMode.SENTENCE, enabled = !hasChildren,
                            onClick = { mode = SpeakMode.SENTENCE }, label = { Text(SpeakMode.SENTENCE.title) },
                        )
                        FilterChip(
                            selected = mode == SpeakMode.NONE, enabled = hasChildren,
                            onClick = { mode = SpeakMode.NONE }, label = { Text(SpeakMode.NONE.title) },
                        )
                    }
                    Text(
                        when (mode) {
                            SpeakMode.TEXT -> "Der Baustein wird mit den Bausteinen davor zu einem Satz verbunden, z. B. „eine Tasse Kaffee“ → „mit Milch, bitte.“"
                            SpeakMode.SENTENCE -> "Dieser Satz wird allein gesprochen, der Pfad davor entfällt."
                            SpeakMode.NONE -> "Die Kachel öffnet nur die nächste Ebene und gehört nicht zum Satz (Thema)."
                        } + if (!hasChildren) " „Nichts (Thema)“ geht erst, wenn die Kachel Unterkacheln hat." else "",
                        color = Look.textMuted, fontSize = 14.sp,
                    )
                    if (mode != SpeakMode.NONE) {
                        OutlinedTextField(
                            spoken,
                            {
                                spoken = it
                                spokenTouched = true
                            },
                            label = { Text(if (mode == SpeakMode.SENTENCE) "Ganzer Satz" else "Gesprochener Baustein") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Person einsetzen:", color = Look.textMuted, fontSize = 14.sp)
                            for ((p, hint) in listOf("{name}" to "wer", "{dative}" to "wem", "{accusative}" to "wen")) {
                                TextButton(onClick = { spoken = (spoken.trimEnd() + " " + p).trim(); spokenTouched = true }) { Text("$p ($hint)") }
                            }
                        }
                    }
                    HorizontalDivider()
                    Text("Motiv", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { picking = true }) { Text("Emoji wählen …") }
                        OutlinedButton(onClick = {
                            scope.launch {
                                val bytes = c.services.exchange.pickImage() ?: return@launch
                                val p = c.services.storage.importImage(bytes, ContentEdit.slug(label).ifEmpty { "kachel" })
                                if (p == null) status = "Das Bild ist kein lesbares JPEG oder PNG." else {
                                    motif = Motif(image = p)
                                    status = null
                                }
                            }
                        }) { Text("Bild wählen …") }
                        if (motif.isEmpty) Text("Bitte ein Motiv wählen.", color = Look.emergency, fontSize = 14.sp)
                    }
                    status?.let { Text(it, color = Look.emergency) }
                    HorizontalDivider()
                    Text("Randfarbe", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ColorDot(Look.defaultTileColor, color == null) { color = null }
                        for (p in PALETTE) ColorDot(tileColor(p), color == p) { color = p }
                    }
                    Text("Für welche Personen (nur bei Personen-Platzhaltern wichtig)", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = only == null, onClick = { only = null }, label = { Text("Alle") })
                        FilterChip(selected = only == Only.HUMANS, onClick = { only = Only.HUMANS }, label = { Text("Nur Menschen") })
                        FilterChip(selected = only == Only.ANIMALS, onClick = { only = Only.ANIMALS }, label = { Text("Nur Tiere") })
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Vorschau", color = Look.textMuted)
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
        confirmButton = { Button(enabled = valid, onClick = { onSave(result) }) { Text("Speichern") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Abbrechen") } },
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

private val GROUPS = listOf(
    "smileys-emotion" to "Gesichter",
    "people-body" to "Menschen",
    "animals-nature" to "Tiere & Natur",
    "food-drink" to "Essen & Trinken",
    "travel-places" to "Orte & Reisen",
    "activities" to "Aktivitäten",
    "objects" to "Gegenstände",
    "symbols" to "Symbole",
    "flags" to "Flaggen",
)

/** Auswahl aus allen Emojis mit deutscher Textsuche und Kategorien; ein bis drei Emojis (ADR 0007). */
@Composable
fun EmojiPicker(c: AppController, initial: String?, onCancel: () -> Unit, onPick: (String) -> Unit) {
    val catalog by produceState(emptyList<EmojiEntry>()) { value = c.services.images.emojiCatalog() }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf(GROUPS[0].first) }
    var chosen by remember { mutableStateOf(initial?.let { Emoji.split(it).emojis.take(3) } ?: emptyList()) }
    val shown = remember(catalog, query, group) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            catalog.filter { it.group == group }
        } else {
            // Treffer am Wortanfang zuerst.
            val words = q.split(' ').filter { it.isNotEmpty() }
            catalog.filter { e -> words.all { e.keywords.contains(it) } }
                .sortedBy { e -> if (e.keywords.split(" | ").any { k -> k.startsWith(words[0]) }) 0 else 1 }
        }
    }

    AlertDialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.88f),
        title = { Text("Emoji wählen (bis zu drei)") },
        text = {
            Column(Modifier.height(560.dp).width(760.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gewählt:", fontWeight = FontWeight.SemiBold)
                    if (chosen.isEmpty()) Text("noch keins", color = Look.textMuted)
                    chosen.forEachIndexed { i, e ->
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).clickable { chosen = chosen.filterIndexed { j, _ -> j != i } }) {
                            EmojiView(e, c.services.images, 44.dp)
                        }
                    }
                    if (chosen.isNotEmpty()) Text("(antippen zum Entfernen)", color = Look.textMuted, fontSize = 13.sp)
                }
                OutlinedTextField(query, { query = it }, label = { Text("Suchen, z. B. „Tee“, „Hund“, „Bett“") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (query.isBlank()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GROUPS) { (id, title) -> FilterChip(selected = group == id, onClick = { group = id }, label = { Text(title) }) }
                    }
                }
                if (catalog.isEmpty()) Text("Lade …", color = Look.textMuted)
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
        confirmButton = { Button(enabled = chosen.isNotEmpty(), onClick = { onPick(chosen.joinToString("")) }) { Text("Übernehmen") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Abbrechen") } },
    )
}
