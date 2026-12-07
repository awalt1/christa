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
    val str = c.strings

    fun save(list: List<Person>) {
        scope.launch {
            try {
                c.saveContent(c.content.copy(people = list))
                error = null
            } catch (e: Exception) {
                error = str.saveFailed(e.message)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(str.peopleIntro)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val used = people.map { it.id }.toSet()
                var n = people.size + 1
                while ("person-$n" in used) n++
                editing = Person(id = "person-$n", name = "")
                isNew = true
            }) { Text(str.addPerson) }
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
                        Text(if (p.animal) str.animal else str.human, color = Look.textMuted)
                    }
                    TextButton(enabled = i > 0, onClick = { save(people.move(i, i - 1)) }) { Text(str.moveUp) }
                    TextButton(enabled = i < people.size - 1, onClick = { save(people.move(i, i + 1)) }) { Text(str.moveDown) }
                    OutlinedButton(onClick = { editing = p; isNew = false }) { Text(str.edit) }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { deleting = p }) { Text(str.delete, color = Look.emergency) }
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
            title = { Text(str.deleteTitle(p.name)) },
            text = { Text(str.deletePersonText) },
            confirmButton = { Button(onClick = { deleting = null; save(people.filter { it.id != p.id }) }) { Text(str.delete) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(str.cancel) } },
        )
    }
}

private fun <T> List<T>.move(from: Int, to: Int): List<T> = toMutableList().also { it.add(to, it.removeAt(from)) }

@Composable
private fun PersonDialog(c: AppController, original: Person, isNew: Boolean, onCancel: () -> Unit, onSave: (Person) -> Unit) {
    val scope = rememberCoroutineScope()
    val str = c.strings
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
        title = { Text(if (isNew) str.addPerson else str.editPerson) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(str.nameLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !animal, onClick = { animal = false }, label = { Text(str.human) })
                    FilterChip(selected = animal, onClick = { animal = true }, label = { Text(str.animal) })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MotifView(motif, c.services.images, Modifier.size(72.dp), crop = true)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = {
                            scope.launch {
                                val bytes = c.services.exchange.pickImage() ?: return@launch
                                val path = c.services.storage.importImage(bytes, original.id)
                                if (path == null) status = str.imageUnreadable else {
                                    motif = Motif(image = path)
                                    status = null
                                }
                            }
                        }) { Text(str.pickPhoto) }
                        if (motif.image != null) TextButton(onClick = { motif = Motif.NONE }) { Text(str.removePhoto) }
                    }
                }
                OutlinedTextField(
                    emojiText,
                    {
                        emojiText = it
                        val e = Emoji.split(it).emojis.take(3).joinToString("")
                        if (motif.image == null) motif = Motif(emoji = e.ifEmpty { null })
                    },
                    label = { Text(str.emojiIfNoPhoto) },
                    singleLine = true,
                    enabled = motif.image == null,
                )
                status?.let { Text(it, color = Look.emergency) }
                HorizontalDivider()
                TextButton(onClick = { grammarOpen = !grammarOpen }) { Text((if (grammarOpen) "▾ " else "▸ ") + str.grammar) }
                if (grammarOpen) {
                    Text(str.grammarHint, color = Look.textMuted)
                    OutlinedTextField(dative, { dative = it }, label = { Text(str.dativeLabel) }, placeholder = { Text(name) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(accusative, { accusative = it }, label = { Text(str.accusativeLabel) }, placeholder = { Text(name) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                Text(str.preview, fontWeight = FontWeight.SemiBold)
                if (preview.name.isNotEmpty()) {
                    for (s in str.previewSentences(preview)) Text("• $s")
                }
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), onClick = { onSave(preview) }) { Text(str.save) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(str.cancel) } },
    )
}
