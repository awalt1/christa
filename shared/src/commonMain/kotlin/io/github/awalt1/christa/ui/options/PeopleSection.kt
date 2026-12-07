package io.github.awalt1.christa.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.content.Emoji
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.Person
import io.github.awalt1.christa.content.SentencePath
import io.github.awalt1.christa.ui.Look
import io.github.awalt1.christa.ui.MotifView
import kotlinx.coroutines.launch

/** Personen und Tiere zentral verwalten (ADR 0016). Änderungen werden sofort gespeichert. */
@Composable
fun PeopleSection(c: AppController) {
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Person?>(null) }
    var isNew by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Person?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val people = c.content.people

    fun save(list: List<Person>) {
        scope.launch {
            try {
                c.saveContent(c.content.copy(people = list))
                error = null
            } catch (e: Exception) {
                error = "Speichern fehlgeschlagen: ${e.message}"
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Jede Person und jedes Tier wird einmal angelegt und erscheint dann überall, wo Kacheln einen Platzhalter " +
                "enthalten. Die Reihenfolge gilt in allen Listen: Wichtige Personen nach oben.",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val used = people.map { it.id }.toSet()
                var n = people.size + 1
                while ("person-$n" in used) n++
                editing = Person(id = "person-$n", name = "")
                isNew = true
            }) { Text("Person hinzufügen") }
        }
        error?.let { Text(it, color = Look.emergency) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(people, key = { _, p -> p.id }) { i, p ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Look.surface).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MotifView(p.motif, c.services.images, Modifier.size(56.dp), crop = true)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text(if (p.animal) "Tier" else "Mensch", color = Look.textMuted)
                    }
                    TextButton(enabled = i > 0, onClick = { save(people.move(i, i - 1)) }) { Text("▲ nach oben") }
                    TextButton(enabled = i < people.size - 1, onClick = { save(people.move(i, i + 1)) }) { Text("▼ nach unten") }
                    OutlinedButton(onClick = { editing = p; isNew = false }) { Text("Bearbeiten") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { deleting = p }) { Text("Löschen", color = Look.emergency) }
                }
            }
        }
    }

    editing?.let { p ->
        PersonDialog(
            c, p, isNew,
            onCancel = { editing = null },
            onSave = { updated ->
                editing = null
                save(if (isNew) people + updated else people.map { if (it.id == updated.id) updated else it })
            },
        )
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("„${p.name}“ löschen?") },
            text = { Text("Die Person verschwindet aus allen Listen und Personenseiten.") },
            confirmButton = { Button(onClick = { deleting = null; save(people.filter { it.id != p.id }) }) { Text("Löschen") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Abbrechen") } },
        )
    }
}

private fun <T> List<T>.move(from: Int, to: Int): List<T> = toMutableList().also { it.add(to, it.removeAt(from)) }

@Composable
private fun PersonDialog(c: AppController, original: Person, isNew: Boolean, onCancel: () -> Unit, onSave: (Person) -> Unit) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(original.name) }
    // Fälle nur speichern, wenn sie vom Namen abweichen; leer heißt „wie der Name“.
    var dative by remember { mutableStateOf(if (original.dative == original.name) "" else original.dative) }
    var accusative by remember { mutableStateOf(if (original.accusative == original.name) "" else original.accusative) }
    var animal by remember { mutableStateOf(original.animal) }
    var motif by remember { mutableStateOf(original.motif) }
    var emojiText by remember { mutableStateOf(original.motif.emoji.orEmpty()) }
    var grammarOpen by remember { mutableStateOf(dative.isNotEmpty() || accusative.isNotEmpty()) }
    var status by remember { mutableStateOf<String?>(null) }

    val preview = Person(
        id = original.id,
        name = name.trim(),
        dative = dative.trim().ifEmpty { name.trim() },
        accusative = accusative.trim().ifEmpty { name.trim() },
        animal = animal,
        motif = motif,
    )

    AlertDialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.88f),
        title = { Text(if (isNew) "Person hinzufügen" else "Person bearbeiten") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name (so wird die Person angesprochen)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !animal, onClick = { animal = false }, label = { Text("Mensch") })
                    FilterChip(selected = animal, onClick = { animal = true }, label = { Text("Tier") })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MotifView(motif, c.services.images, Modifier.size(72.dp), crop = true)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = {
                            scope.launch {
                                val bytes = c.services.exchange.pickImage() ?: return@launch
                                val path = c.services.storage.importImage(bytes, original.id)
                                if (path == null) status = "Das Bild ist kein lesbares JPEG oder PNG." else {
                                    motif = Motif(image = path)
                                    status = null
                                }
                            }
                        }) { Text("Foto wählen …") }
                        if (motif.image != null) TextButton(onClick = { motif = Motif.NONE }) { Text("Foto entfernen") }
                    }
                }
                OutlinedTextField(
                    emojiText,
                    {
                        emojiText = it
                        val e = Emoji.split(it).emojis.take(3).joinToString("")
                        if (motif.image == null) motif = Motif(emoji = e.ifEmpty { null })
                    },
                    label = { Text("oder Emoji (wenn kein Foto)") },
                    singleLine = true,
                    enabled = motif.image == null,
                )
                status?.let { Text(it, color = Look.emergency) }
                HorizontalDivider()
                TextButton(onClick = { grammarOpen = !grammarOpen }) { Text(if (grammarOpen) "▾ Grammatik" else "▸ Grammatik") }
                if (grammarOpen) {
                    Text(
                        "Nur nötig, wenn sich der Name im Satz ändert (z. B. „unser Hund“ → „unserem Hund“). Namen wie " +
                            "„Oma“ bleiben gleich, dann die Felder leer lassen.",
                        color = Look.textMuted,
                    )
                    OutlinedTextField(dative, { dative = it }, label = { Text("Wem? (Dativ), z. B. „unserem Hund“") }, placeholder = { Text(name) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(accusative, { accusative = it }, label = { Text("Wen? (Akkusativ), z. B. „unseren Hund“") }, placeholder = { Text(name) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                Text("Vorschau", fontWeight = FontWeight.SemiBold)
                if (preview.name.isNotEmpty()) {
                    for (s in previewSentences(preview)) Text("„$s“")
                }
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), onClick = { onSave(preview) }) { Text("Speichern") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Abbrechen") } },
    )
}

/** Beispielsätze, damit falsche Fälle sofort auffallen (ADR 0016). */
fun previewSentences(p: Person): List<String> = buildList {
    add("Wie geht es ${p.dative}?")
    if (p.animal) add("Hat ${p.name} schon Futter bekommen?") else add("Bitte ruf ${p.accusative} an.")
    add(if (p.animal) "Bitte bring ${p.accusative} zu mir." else "Wann kommt ${p.name}?")
}.map { SentencePath.capitalize(it) }
