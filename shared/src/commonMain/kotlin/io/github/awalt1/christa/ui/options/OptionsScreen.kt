package io.github.awalt1.christa.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.platform.ImportPreview
import io.github.awalt1.christa.settings.Settings
import io.github.awalt1.christa.ui.Look
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class Section(val title: String) {
    SETTINGS("Einstellungen"),
    PEOPLE("Personen"),
    TILES("Kacheln"),
    CONTENT("Import & Export"),
    HISTORY("Verlauf"),
    INFO("Info"),
}

/**
 * Optionen für Bezugspersonen (ADR 0012): nur über das gehaltene Zahnrad erreichbar.
 * Hier sind Dialoge und Meldungen erlaubt, die Alltagsansicht bleibt davon frei.
 */
@Composable
fun OptionsScreen(c: AppController) {
    var section by remember { mutableStateOf(Section.SETTINGS) }
    Row(Modifier.fillMaxSize().background(Look.background)) {
        Column(
            Modifier.width(240.dp).fillMaxHeight().background(Look.surface).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Optionen", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            for (s in Section.entries) {
                val selected = s == section
                Button(
                    onClick = { section = s },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                ) { Text(s.title, fontSize = 18.sp) }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { c.closeOptions() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) { Text("Fertig", fontSize = 20.sp) }
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(24.dp)) {
            Text(section.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            when (section) {
                Section.SETTINGS -> SettingsSection(c)
                Section.PEOPLE -> PeopleSection(c)
                Section.TILES -> TileEditorSection(c)
                Section.CONTENT -> ContentSection(c)
                Section.HISTORY -> HistorySection(c)
                Section.INFO -> InfoSection(c)
            }
        }
    }
}

// ---- Einstellungen ----

@Composable
private fun SettingsSection(c: AppController) {
    val s = c.settings
    fun set(n: Settings) = c.updateSettings(n)
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SwitchRow("Teilschritte sprechen", "Beim Antippen einer weiterführenden Kachel ihren Baustein sprechen. Am Ende wird immer der ganze Satz gesprochen.", s.partialSteps) { set(s.copy(partialSteps = it)) }
        SwitchRow("Klick-Ton", "Kurzer, leiser Ton beim Antippen.", s.clickSound) { set(s.copy(clickSound = it)) }
        SwitchRow("Vibration", "Kurze Vibration beim Antippen, falls das Gerät sie bietet.", s.vibration) { set(s.copy(vibration = it)) }
        HorizontalDivider()
        SliderRow(
            "Sperrzeit nach dem Antippen", "${s.lockMs} ms – so lange werden weitere Berührungen ignoriert (gegen Doppelauslösung).",
            s.lockMs.toFloat(), Settings.LOCK_RANGE.first.toFloat()..Settings.LOCK_RANGE.last.toFloat(), steps = 29,
        ) { set(s.copy(lockMs = (it / 100).roundToInt() * 100)) }
        SliderRow(
            "Kachelgröße", "${s.columns} Kacheln nebeneinander (weniger = größere Kacheln).",
            s.columns.toFloat(), Settings.COLUMNS_RANGE.first.toFloat()..Settings.COLUMNS_RANGE.last.toFloat(),
            steps = Settings.COLUMNS_RANGE.last - Settings.COLUMNS_RANGE.first - 1,
        ) { set(s.copy(columns = it.roundToInt())) }
        SliderRow(
            "Sprechgeschwindigkeit", "${(s.speechRate * 100).roundToInt()} %",
            s.speechRate, Settings.RATE_MIN..Settings.RATE_MAX, steps = 14,
        ) { set(s.copy(speechRate = (it * 10).roundToInt() / 10f)) }
        SliderRow(
            "Zahnrad halten", "${s.optionsHoldMs / 1000.0} s, bis die Optionen öffnen.",
            s.optionsHoldMs.toFloat(), Settings.HOLD_RANGE.first.toFloat()..Settings.HOLD_RANGE.last.toFloat(), steps = 17,
        ) { set(s.copy(optionsHoldMs = (it / 500).roundToInt() * 500)) }
        HorizontalDivider()
        Text("Notfall", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text(
            "Der Notfall-Knopf spielt ein lautes Signal und spricht den folgenden Satz. Er alarmiert niemanden: " +
                "Es wird kein Anruf, keine Nachricht und kein Notruf ausgelöst.",
            color = Look.emergency,
        )
        var sentence by remember(s.emergencySentence) { mutableStateOf(s.emergencySentence) }
        OutlinedTextField(
            sentence,
            onValueChange = { sentence = it },
            label = { Text("Notfall-Satz") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { set(s.copy(emergencySentence = sentence.trim().ifEmpty { Settings.DEFAULT_EMERGENCY_SENTENCE })) }) { Text("Satz übernehmen") }
            OutlinedButton(onClick = { c.services.speech.speak("Das ist ein Test der Sprachausgabe.", s.speechRate) }) { Text("Sprachausgabe testen") }
            OutlinedButton(onClick = { c.services.sounds.bell() }) { Text("Klingel testen") }
        }
    }
}

@Composable
private fun SwitchRow(title: String, hint: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Text(hint, color = Look.textMuted)
        }
        Switch(checked, onChange)
    }
}

@Composable
private fun SliderRow(title: String, value: String, current: Float, range: ClosedFloatingPointRange<Float>, steps: Int, onChange: (Float) -> Unit) {
    Column {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text(value, color = Look.textMuted)
        Slider(current, onChange, valueRange = range, steps = steps, modifier = Modifier.fillMaxWidth(0.7f))
    }
}

// ---- Import & Export ----

@Composable
private fun ContentSection(c: AppController) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<ImportPreview?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }

    fun run(block: suspend () -> Unit) {
        busy = true
        message = null
        scope.launch {
            try {
                block()
            } catch (e: Exception) {
                message = "Fehler: ${e.message ?: e::class.simpleName}"
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Ein Paket ist eine ZIP-Datei mit content.yaml und dem Ordner images/. Es enthält die Kacheln, die Personen und " +
                "die Bilder, aber keine Einstellungen und keinen Verlauf.",
        )
        Text("Aktuell: ${c.content.allTiles().count()} Kacheln, ${c.content.people.size} Personen.", color = Look.textMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(enabled = !busy, onClick = {
                run {
                    val name = c.services.exchange.pickAndExport(c.content)
                    if (name != null) message = "Exportiert: $name"
                }
            }) { Text("Exportieren …") }
            Button(enabled = !busy, onClick = {
                run { preview = c.services.exchange.pickAndPrepareImport() }
            }) { Text("Importieren …") }
        }
        Text(
            "Ein Import ersetzt den kompletten Inhalt. Änderungen, die nur auf diesem Gerät gemacht und nicht exportiert " +
                "wurden, gehen dabei verloren. Vorher exportieren!",
            color = Look.textMuted,
        )
        HorizontalDivider()
        OutlinedButton(enabled = !busy, onClick = { confirmRestore = true }) { Text("Standardinhalt wiederherstellen …") }
        if (busy) Text("Bitte warten …")
        message?.let { Text(it, fontWeight = FontWeight.SemiBold) }
    }

    preview?.let { p ->
        ImportDialog(
            p,
            onCancel = {
                preview = null
                run { c.services.exchange.discardImport(p) }
            },
            onConfirm = {
                preview = null
                run {
                    val content = c.services.exchange.commitImport(p)
                    c.replaceContent(content)
                    message = "Importiert: ${content.allTiles().count()} Kacheln, ${content.people.size} Personen."
                }
            },
        )
    }
    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text("Standardinhalt wiederherstellen?") },
            text = { Text("Der aktuelle Inhalt (Kacheln und Personen) wird durch den mitgelieferten Standardinhalt ersetzt. Vorher exportieren, wenn er erhalten bleiben soll.") },
            confirmButton = {
                Button(onClick = {
                    confirmRestore = false
                    run {
                        c.replaceContent(c.services.storage.restoreDefaultContent())
                        message = "Standardinhalt wiederhergestellt."
                    }
                }) { Text("Ersetzen") }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("Abbrechen") } },
        )
    }
}

@Composable
private fun ImportDialog(p: ImportPreview, onCancel: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (p.error == null) "Paket importieren?" else "Import nicht möglich") },
        text = {
            Column(Modifier.height(360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(p.sourceName, color = Look.textMuted)
                if (p.error != null) {
                    Text(p.error.toString(), color = Look.emergency)
                } else {
                    Text(
                        "${p.tileCount} Kacheln, ${p.peopleCount} Personen, ${p.imageCount} Bilder" +
                            if (p.warnings.isEmpty()) ", keine Warnungen." else ", ${p.warnings.size} Warnungen.",
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text("Der bisherige Inhalt wird vollständig ersetzt.")
                    for (w in p.warnings.take(200)) Text("• $w", fontSize = 14.sp)
                    if (p.warnings.size > 200) Text("… und ${p.warnings.size - 200} weitere.", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            if (p.error == null) Button(onClick = onConfirm) { Text("Ersetzen") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(if (p.error == null) "Abbrechen" else "Schließen") } },
    )
}

// ---- Verlauf ----

@Composable
private fun HistorySection(c: AppController) {
    var confirm by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Der Verlauf enthält die zuletzt gesprochenen Sätze (höchstens 50). Er bleibt auf diesem Gerät und wird nie exportiert.")
        Text("Einträge: ${c.history.entries.size}", color = Look.textMuted)
        OutlinedButton(enabled = c.history.entries.isNotEmpty(), onClick = { confirm = true }) { Text("Verlauf löschen …") }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Verlauf löschen?") },
            text = { Text("Alle gespeicherten Sätze werden gelöscht.") },
            confirmButton = { Button(onClick = { confirm = false; c.clearHistory() }) { Text("Löschen") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Abbrechen") } },
        )
    }
}

// ---- Update (ADR 0010) ----

/** Manuelle Update-Prüfung. Nie automatisch; Meldungen nur hier im Admin-Bereich. */
@Composable
private fun UpdateBlock(c: AppController, updater: io.github.awalt1.christa.update.Updater) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var offer by remember { mutableStateOf<io.github.awalt1.christa.update.Release?>(null) }
    var progress by remember { mutableStateOf<Float?>(null) }
    var confirm by remember { mutableStateOf(false) }
    val installed = io.github.awalt1.christa.update.UpdateCheck.parseVersion(c.services.appVersion)

    Text("Update", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    Text(
        "Sucht nach einer neuen Version auf GitHub. Dafür ist kurz eine Internetverbindung nötig, sonst arbeitet die App offline.",
        color = Look.textMuted,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(enabled = !busy, onClick = {
            busy = true
            message = "Suche …"
            offer = null
            scope.launch {
                message = try {
                    val r = updater.latest()
                    when {
                        r == null -> "Das neueste Release enthält keine App-Datei."
                        installed == null || io.github.awalt1.christa.update.UpdateCheck.isNewer(r.version, installed) -> {
                            offer = r
                            "Neue Version verfügbar: ${r.tag}" + if (r.apkSize > 0) " (${r.apkSize / 1_000_000} MB)" else ""
                        }
                        else -> "Die App ist aktuell (${c.services.appVersion})."
                    }
                } catch (e: Exception) {
                    e.message ?: "Suche fehlgeschlagen."
                } finally {
                    busy = false
                }
            }
        }) { Text("Nach Update suchen") }
        if (offer != null) Button(enabled = !busy, onClick = { confirm = true }) { Text("Installieren …") }
    }
    message?.let { Text(it) }
    progress?.let { Text("Download: ${(it * 100).roundToInt()} %") }

    val r = offer
    if (confirm && r != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("${r.tag} installieren?") },
            text = {
                Text(
                    "Die Daten der App bleiben erhalten. Zur Sicherheit vorher unter „Import & Export“ den aktuellen Stand " +
                        "exportieren. Danach fragt Android, ob die App aktualisiert werden soll. Beim ersten Mal muss dort " +
                        "„Unbekannte Apps installieren“ für christa erlaubt werden.",
                )
            },
            confirmButton = {
                Button(onClick = {
                    confirm = false
                    busy = true
                    progress = 0f
                    scope.launch {
                        message = try {
                            updater.downloadAndInstall(r) { progress = it }
                            "Installation an Android übergeben. Bitte im System-Dialog bestätigen."
                        } catch (e: Exception) {
                            e.message ?: "Installation fehlgeschlagen."
                        } finally {
                            busy = false
                            progress = null
                        }
                    }
                }) { Text("Herunterladen und installieren") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Abbrechen") } },
        )
    }
}

// ---- Info ----

@Composable
private fun InfoSection(c: AppController) {
    var log by remember { mutableStateOf(c.services.storage.crashLog()) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("christa ${c.services.appVersion}", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        Text("App für Unterstützte Kommunikation. Copyright (C) 2026 awalt1. Lizenz: GNU GPL 3.0. Quellcode: https://github.com/awalt1/christa")
        Text("Emoji-Grafiken: OpenMoji (https://openmoji.org), Lizenz CC BY-SA 4.0, verkleinert. Deutsche Emoji-Suchbegriffe: Unicode CLDR, Unicode License v3.")
        Text("Der Notfall-Knopf alarmiert niemanden. Er spielt nur ein lautes Signal und spricht einen Satz.", color = Look.emergency)
        c.services.updater?.let {
            HorizontalDivider()
            UpdateBlock(c, it)
        }
        if (c.brokenContentKept) {
            HorizontalDivider()
            Text(
                "Hinweis: Ein unlesbarer Inhalt wurde im App-Speicher als „content.broken“ beiseitegelegt und durch den " +
                    "Standardinhalt ersetzt. Bitte das zuletzt exportierte Paket importieren.",
                color = Look.emergency,
            )
        }
        if (c.loadWarnings.isNotEmpty()) {
            HorizontalDivider()
            Text("Warnungen beim Laden des Inhalts:", fontWeight = FontWeight.SemiBold)
            for (w in c.loadWarnings.take(50)) Text("• $w", fontSize = 14.sp)
        }
        HorizontalDivider()
        Text("Absturzprotokoll", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        if (log.isBlank()) {
            Text("Keine Einträge.", color = Look.textMuted)
        } else {
            Text(log.takeLast(8000), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            OutlinedButton(onClick = { c.services.storage.clearCrashLog(); log = "" }) { Text("Protokoll löschen") }
        }
    }
}
