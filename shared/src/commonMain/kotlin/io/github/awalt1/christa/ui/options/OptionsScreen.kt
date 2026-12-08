package io.github.awalt1.christa.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.i18n.Language
import io.github.awalt1.christa.i18n.Strings
import io.github.awalt1.christa.platform.ImportPreview
import io.github.awalt1.christa.platform.ReloadCheckFailed
import io.github.awalt1.christa.platform.ReloadPreview
import io.github.awalt1.christa.settings.Settings
import io.github.awalt1.christa.ui.EmojiView
import io.github.awalt1.christa.ui.Look
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class Section(val title: (Strings) -> String) {
    SETTINGS({ it.sectionSettings }),
    PEOPLE({ it.sectionPeople }),
    TILES({ it.sectionTiles }),
    CONTENT({ it.sectionContent }),
    HISTORY({ it.sectionHistory }),
    INFO({ it.sectionInfo }),
}

/**
 * Optionen für Bezugspersonen (ADR 0012): nur über das gehaltene Zahnrad erreichbar.
 * Hier sind Dialoge und Meldungen erlaubt, die Alltagsansicht bleibt davon frei.
 */
@Composable
fun OptionsScreen(c: AppController) {
    var section by remember { mutableStateOf(Section.SETTINGS) }
    val str = c.strings
    Row(Modifier.fillMaxSize().background(Look.background)) {
        Column(
            Modifier.width(240.dp).fillMaxHeight().background(Look.surface).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(str.optionsTitle, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            for (s in Section.entries) {
                val selected = s == section
                Button(
                    onClick = { section = s },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                ) { Text(s.title(str), fontSize = 18.sp) }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { c.closeOptions() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) { Text(str.done, fontSize = 20.sp) }
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(24.dp)) {
            Text(section.title(str), style = MaterialTheme.typography.headlineMedium)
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

/**
 * Stimmenauswahl über alle installierten Engines (z. B. Google und SherpaTTS), gruppiert nach Engine.
 * Ein Tipp wählt die Stimme, speichert sie und spricht den Probesatz.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceChooser(c: AppController) {
    val str = c.strings
    val speech = c.services.speech
    val list by speech.voiceList.collectAsState()
    val language = c.settings.effectiveLanguage
    LaunchedEffect(language) { speech.refreshVoices() }
    // Zurück aus Browser oder Systemeinstellungen: Vielleicht wurde eine Engine oder Stimme installiert.
    var wasPaused by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        if (wasPaused) speech.refreshVoices()
        onPauseOrDispose { wasPaused = true }
    }
    val stored = c.settings.voiceFor(language)
    val selected = stored?.takeIf { key -> list.searching || list.options.any { it.key == key } }

    @Composable
    fun choice(label: String, key: String?) {
        val modifier = Modifier.height(56.dp)
        if (key == selected) {
            Button(onClick = { c.chooseVoice(key) }, modifier = modifier) { Text(label, fontSize = 18.sp) }
        } else {
            OutlinedButton(onClick = { c.chooseVoice(key) }, modifier = modifier) { Text(label, fontSize = 18.sp) }
        }
    }

    Text(str.voiceTitle, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    Text(str.voiceHint, color = Look.textMuted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        choice(str.voiceDefault, null)
    }
    for (options in list.options.groupBy { it.engine }.values) {
        Text(options.first().engineLabel, fontWeight = FontWeight.Medium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (o in options) choice(str.voiceNumber(o.number), o.key)
        }
    }
    when {
        list.searching -> Text(str.voicesSearching, color = Look.textMuted)
        list.options.isEmpty() -> Text(str.voicesNone, color = Look.textMuted)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = { speech.speak(str.speechTestSentence, c.settings.speechRate) }) { Text(str.testSpeech) }
        OutlinedButton(onClick = { speech.openSettings() }) { Text(str.moreSpeechSettings) }
    }
    val uriHandler = LocalUriHandler.current
    Text(str.betterVoiceInfo, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    TextButton(onClick = { runCatching { uriHandler.openUri(Strings.SHERPA_TTS_URL) } }) {
        Text(str.betterVoiceLink)
    }
}

@Composable
private fun SettingsSection(c: AppController) {
    val s = c.settings
    val str = c.strings
    fun set(n: Settings) = c.updateSettings(n)
    val scope = rememberCoroutineScope()
    var languageMessage by remember { mutableStateOf<String?>(null) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(str.language, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (language in Language.entries) {
                val selected = language == s.effectiveLanguage
                Button(
                    onClick = {
                        if (!selected) {
                            languageMessage = null
                            scope.launch {
                                try {
                                    c.switchLanguage(language)
                                } catch (e: Exception) {
                                    languageMessage = c.strings.error(e.message ?: e::class.simpleName.orEmpty())
                                }
                            }
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                ) {
                    EmojiView(language.flag, c.services.images, 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(language.nativeName, fontSize = 18.sp)
                }
            }
        }
        Text(str.languageHint, color = Look.textMuted)
        languageMessage?.let { Text(it, fontWeight = FontWeight.SemiBold) }
        HorizontalDivider()
        SwitchRow(str.partialStepsTitle, str.partialStepsHint, s.partialSteps) { set(s.copy(partialSteps = it)) }
        SwitchRow(str.clickSoundTitle, str.clickSoundHint, s.clickSound) { set(s.copy(clickSound = it)) }
        SwitchRow(str.vibrationTitle, str.vibrationHint, s.vibration) { set(s.copy(vibration = it)) }
        HorizontalDivider()
        SliderRow(
            str.lockTitle, str.lockValue(s.lockMs),
            s.lockMs.toFloat(), Settings.LOCK_RANGE.first.toFloat()..Settings.LOCK_RANGE.last.toFloat(), steps = 29,
        ) { set(s.copy(lockMs = (it / 100).roundToInt() * 100)) }
        HorizontalDivider()
        SwitchRow(str.otherTileTitle, str.otherTileHint, s.otherTile) { set(s.copy(otherTile = it)) }
        SliderRow(
            str.keyLockTitle, str.keyLockValue(s.keyLockMs),
            s.keyLockMs.toFloat(), Settings.KEY_LOCK_RANGE.first.toFloat()..Settings.KEY_LOCK_RANGE.last.toFloat(), steps = 19,
        ) { set(s.copy(keyLockMs = (it / 50).roundToInt() * 50)) }
        HorizontalDivider()
        SliderRow(
            str.tileSizeTitle, str.tileSizeValue(s.columns),
            s.columns.toFloat(), Settings.COLUMNS_RANGE.first.toFloat()..Settings.COLUMNS_RANGE.last.toFloat(),
            steps = Settings.COLUMNS_RANGE.last - Settings.COLUMNS_RANGE.first - 1,
        ) { set(s.copy(columns = it.roundToInt())) }
        SliderRow(
            str.speechRateTitle, "${(s.speechRate * 100).roundToInt()} %",
            s.speechRate, Settings.RATE_MIN..Settings.RATE_MAX, steps = 14,
        ) { set(s.copy(speechRate = (it * 10).roundToInt() / 10f)) }
        if (c.services.speech.canOpenSettings) {
            VoiceChooser(c)
        } else {
            OutlinedButton(onClick = { c.services.speech.speak(str.speechTestSentence, s.speechRate) }) { Text(str.testSpeech) }
        }
        SliderRow(
            str.gearHoldTitle, str.gearHoldValue(s.optionsHoldMs / 1000.0),
            s.optionsHoldMs.toFloat(), Settings.HOLD_RANGE.first.toFloat()..Settings.HOLD_RANGE.last.toFloat(), steps = 17,
        ) { set(s.copy(optionsHoldMs = (it / 500).roundToInt() * 500)) }
        HorizontalDivider()
        Text(str.emergencyHeading, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text(str.emergencyInfo, color = Look.emergency)
        var sentence by remember(s.effectiveEmergencySentence) { mutableStateOf(s.effectiveEmergencySentence) }
        OutlinedTextField(
            sentence,
            onValueChange = { sentence = it },
            label = { Text(str.emergencySentenceLabel) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val custom = Settings.customEmergencySentence(sentence)
                set(s.copy(emergencySentence = custom))
                sentence = custom ?: str.defaultEmergencySentence
            }) { Text(str.applySentence) }
            OutlinedButton(onClick = { c.services.sounds.bell() }) { Text(str.testBell) }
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
    var reloadPreview by remember { mutableStateOf<ReloadPreview?>(null) }
    var confirmBackup by remember { mutableStateOf(false) }
    var backupTime by remember { mutableStateOf(c.backupTime()) }
    val str = c.strings

    fun run(block: suspend () -> Unit) {
        busy = true
        message = null
        scope.launch {
            try {
                block()
            } catch (e: ReloadCheckFailed) {
                message = str.restoreCheckFailed
            } catch (e: Exception) {
                message = str.error(e.message ?: e::class.simpleName.orEmpty())
            } finally {
                backupTime = c.backupTime()
                busy = false
            }
        }
    }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(str.contentIntro)
        Text(str.contentCurrent(c.content.allTiles().count(), c.content.people.size), color = Look.textMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(enabled = !busy, onClick = {
                run {
                    val name = c.services.exchange.pickAndExport(c.content)
                    if (name != null) message = str.exported(name)
                }
            }) { Text(str.exportButton) }
            Button(enabled = !busy, onClick = {
                run { preview = c.services.exchange.pickAndPrepareImport(str) }
            }) { Text(str.importButton) }
        }
        Text(str.importWarning, color = Look.textMuted)
        HorizontalDivider()
        OutlinedButton(enabled = !busy, onClick = { run { reloadPreview = c.previewReload() } }) { Text(str.restoreButton) }
        backupTime?.let { time ->
            OutlinedButton(enabled = !busy, onClick = { confirmBackup = true }) { Text(str.backupButton(time)) }
        }
        if (busy) Text(str.pleaseWait)
        message?.let { Text(it, fontWeight = FontWeight.SemiBold) }
    }

    preview?.let { p ->
        ImportDialog(
            str, p,
            onCancel = {
                preview = null
                run { c.services.exchange.discardImport(p) }
            },
            onConfirm = {
                preview = null
                run {
                    val content = c.services.exchange.commitImport(p, str)
                    c.replaceContent(content)
                    c.reloadPending()
                    message = str.imported(content.allTiles().count(), content.people.size)
                }
            },
        )
    }
    reloadPreview?.let { p ->
        fun reload(keepEdits: Boolean) {
            reloadPreview = null
            run {
                val r = c.reloadDefault(keepEdits)
                message = str.restored(r.applied, r.parked)
            }
        }
        AlertDialog(
            onDismissRequest = { reloadPreview = null },
            title = { Text(str.restoreTitle) },
            text = { Text(str.restoreText(c.settings.effectiveLanguage, p.hasBase, p.applied, p.parked)) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Ohne Ausgangsstand macht „Neu laden“ dasselbe wie „Alles zurücksetzen“, behält aber Geparktes.
                    if (p.hasBase) OutlinedButton(onClick = { reload(keepEdits = false) }) { Text(str.restoreDiscardEdits) }
                    Button(onClick = { reload(keepEdits = true) }) { Text(str.restoreKeepEdits) }
                }
            },
            dismissButton = { TextButton(onClick = { reloadPreview = null }) { Text(str.cancel) } },
        )
    }
    if (confirmBackup) {
        AlertDialog(
            onDismissRequest = { confirmBackup = false },
            title = { Text(str.backupTitle) },
            text = { Text(str.backupText) },
            confirmButton = {
                Button(onClick = {
                    confirmBackup = false
                    run { message = if (c.restoreBackup()) str.backupRestored else str.backupMissing }
                }) { Text(str.replace) }
            },
            dismissButton = { TextButton(onClick = { confirmBackup = false }) { Text(str.cancel) } },
        )
    }
}

@Composable
private fun ImportDialog(str: Strings, p: ImportPreview, onCancel: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (p.error == null) str.importConfirmTitle else str.importImpossible) },
        text = {
            Column(Modifier.height(360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(p.sourceName, color = Look.textMuted)
                if (p.error != null) {
                    Text(str.issue(p.error), color = Look.emergency)
                } else {
                    Text(
                        str.importSummary(p.tileCount, p.peopleCount, p.imageCount, p.warnings.size),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(str.importReplaces)
                    for (w in p.warnings.take(200)) Text("• ${str.issue(w)}", fontSize = 14.sp)
                    if (p.warnings.size > 200) Text(str.moreWarnings(p.warnings.size - 200), fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            if (p.error == null) Button(onClick = onConfirm) { Text(str.replace) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(if (p.error == null) str.cancel else str.close) } },
    )
}

// ---- Verlauf ----

@Composable
private fun HistorySection(c: AppController) {
    var confirm by remember { mutableStateOf(false) }
    var confirmLearned by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val str = c.strings
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(str.historyInfo)
        Text(str.historyCount(c.history.entries.size), color = Look.textMuted)
        OutlinedButton(enabled = c.history.entries.isNotEmpty(), onClick = { confirm = true }) { Text(str.historyClearButton) }
        HorizontalDivider()
        // Gelerntes der Tastatur (ADR 0028): auf dem Gerät, zur Auswertung getrennt vom Inhalt exportierbar.
        Text(str.learnedHeading, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text(str.learnedInfo)
        Text(str.learnedCount(c.learned.texts.size, c.learned.words.size), color = Look.textMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(enabled = !c.learned.isEmpty, onClick = {
                message = null
                scope.launch {
                    message = try {
                        c.exportLearned()?.let { str.exported(it) }
                    } catch (e: Exception) {
                        str.error(e.message ?: e::class.simpleName.orEmpty())
                    }
                }
            }) { Text(str.learnedExportButton) }
            OutlinedButton(enabled = !c.learned.isEmpty, onClick = { confirmLearned = true }) { Text(str.learnedResetButton) }
        }
        message?.let { Text(it, fontWeight = FontWeight.SemiBold) }
    }
    if (confirmLearned) {
        AlertDialog(
            onDismissRequest = { confirmLearned = false },
            title = { Text(str.learnedResetTitle) },
            text = { Text(str.learnedResetText) },
            confirmButton = { Button(onClick = { confirmLearned = false; c.clearLearned() }) { Text(str.delete) } },
            dismissButton = { TextButton(onClick = { confirmLearned = false }) { Text(str.cancel) } },
        )
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(str.historyClearTitle) },
            text = { Text(str.historyClearText) },
            confirmButton = { Button(onClick = { confirm = false; c.clearHistory() }) { Text(str.delete) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(str.cancel) } },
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
    val str = c.strings

    Text(str.updateHeading, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    Text(str.updateInfo, color = Look.textMuted)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(enabled = !busy, onClick = {
            busy = true
            message = str.updateSearching
            offer = null
            scope.launch {
                message = try {
                    val r = updater.latest(str)
                    when {
                        r == null -> str.updateNoApk
                        installed == null || io.github.awalt1.christa.update.UpdateCheck.isNewer(r.version, installed) -> {
                            offer = r
                            str.updateAvailable(r.tag, if (r.apkSize > 0) r.apkSize / 1_000_000 else null)
                        }
                        else -> str.updateCurrent(c.services.appVersion)
                    }
                } catch (e: Exception) {
                    e.message ?: str.updateSearchFailed
                } finally {
                    busy = false
                }
            }
        }) { Text(str.updateCheckButton) }
        if (offer != null) Button(enabled = !busy, onClick = { confirm = true }) { Text(str.updateInstallButton) }
    }
    message?.let { Text(it) }
    progress?.let { Text(str.updateDownload((it * 100).roundToInt())) }

    val r = offer
    if (confirm && r != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(str.updateInstallTitle(r.tag)) },
            text = { Text(str.updateInstallText) },
            confirmButton = {
                Button(onClick = {
                    confirm = false
                    busy = true
                    progress = 0f
                    scope.launch {
                        message = try {
                            updater.downloadAndInstall(r, str) { progress = it }
                            str.updateHandedOver
                        } catch (e: Exception) {
                            e.message ?: str.updateInstallFailed
                        } finally {
                            busy = false
                            progress = null
                        }
                    }
                }) { Text(str.updateDownloadAndInstall) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(str.cancel) } },
        )
    }
}

// ---- Info ----

@Composable
private fun InfoSection(c: AppController) {
    var log by remember { mutableStateOf(c.services.storage.crashLog()) }
    val str = c.strings
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("christa ${c.services.appVersion}", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        Text(str.aboutText)
        Text(str.emojiCredits)
        Text(str.emergencyNote, color = Look.emergency)
        c.services.updater?.let {
            HorizontalDivider()
            UpdateBlock(c, it)
        }
        if (c.brokenContentKept) {
            HorizontalDivider()
            Text(str.brokenContentNote, color = Look.emergency)
        }
        if (c.loadWarnings.isNotEmpty()) {
            HorizontalDivider()
            Text(str.loadWarningsHeading, fontWeight = FontWeight.SemiBold)
            for (w in c.loadWarnings.take(50)) Text("• ${str.issue(w)}", fontSize = 14.sp)
        }
        HorizontalDivider()
        Text(str.crashLogHeading, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        if (log.isBlank()) {
            Text(str.noEntries, color = Look.textMuted)
        } else {
            Text(log.takeLast(8000), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            OutlinedButton(onClick = { c.services.storage.clearCrashLog(); log = "" }) { Text(str.clearLog) }
        }
    }
}
