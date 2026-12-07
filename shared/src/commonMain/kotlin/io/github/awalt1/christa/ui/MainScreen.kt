package io.github.awalt1.christa.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.Screen
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.content.VisibleTile
import io.github.awalt1.christa.platform.SpeechState
import kotlin.math.ceil
import kotlin.math.max

/** Alltagsansicht (ADR 0013): Kopfleiste, Panel links, Kachelfläche, Blättern rechts. */
@Composable
fun MainScreen(c: AppController) {
    Column(Modifier.fillMaxSize().background(Look.background)) {
        Header(c)
        Row(Modifier.weight(1f).fillMaxWidth().padding(end = Look.gap, bottom = Look.gap)) {
            Panel(c)
            Spacer(Modifier.width(Look.gap))
            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                val areaWidth = maxWidth - Look.pagingWidth - Look.gap
                when (c.screen) {
                    Screen.HISTORY -> HistoryArea(c, areaWidth, maxHeight)
                    else -> TileArea(c, areaWidth, maxHeight)
                }
            }
        }
    }
}

// ---- Kopfleiste ----

@Composable
private fun Header(c: AppController) {
    val speech by c.services.speech.state.collectAsState()
    Row(
        Modifier.fillMaxWidth().height(Look.headerHeight).padding(Look.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderButton(c, "repeat", "Nochmal sagen", "🔁", Modifier.width(Look.headerButtonWidth)) { c.repeat() }
        Spacer(Modifier.width(Look.gap))
        Box(
            Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(Look.surface)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val header = c.path.header()
            val (text, muted) = when {
                c.screen == Screen.HISTORY -> "Verlauf" to true
                header != null -> header.text to header.orientation
                else -> (c.lastSentence ?: "") to false
            }
            BasicText(
                text,
                modifier = Modifier.fillMaxWidth().padding(end = if (speech == SpeechState.UNAVAILABLE) 44.dp else 0.dp),
                style = TextStyle(
                    color = if (muted) Look.textMuted else Look.text,
                    fontWeight = if (muted) FontWeight.Normal else FontWeight.SemiBold,
                ),
                maxLines = 2,
                autoSize = TextAutoSize.StepBased(minFontSize = Look.sentenceMin, maxFontSize = Look.sentenceMax, stepSize = 1.sp),
            )
            if (speech == SpeechState.UNAVAILABLE) {
                // Kleines, nicht blockierendes Zeichen: Sprachausgabe nicht verfügbar (ADR 0014).
                Box(Modifier.align(Alignment.CenterEnd).size(36.dp)) {
                    EmojiView("🔇", c.services.images, 36.dp)
                }
            }
        }
        Spacer(Modifier.width(Look.gap))
        HeaderButton(c, "back", "Zurück", "⬅️", Modifier.width(Look.headerButtonWidth)) {
            if (c.screen == Screen.HISTORY) c.closeHistory() else c.back()
        }
        Spacer(Modifier.width(Look.gap))
        Gear(c)
    }
}

@Composable
private fun HeaderButton(c: AppController, key: String, label: String, emoji: String, modifier: Modifier, action: () -> Unit) {
    FlatButton(c, key, label, modifier.fillMaxHeight(), action = action) {
        EmojiView(emoji, c.services.images, 44.dp)
    }
}

/** Zahnrad: öffnet die Optionen erst nach etwa 3 Sekunden Halten (ADR 0012). Ein Ring zeigt den Fortschritt. */
@Composable
private fun Gear(c: AppController) {
    var holding by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        if (holding) 1f else 0f,
        if (holding) tween(c.settings.optionsHoldMs, easing = LinearEasing) else tween(150),
    )
    Box(
        Modifier.width(Look.gearWidth).fillMaxHeight()
            .onLongHold(c.settings.optionsHoldMs.toLong(), { holding = it }) { c.openOptions() },
        contentAlignment = Alignment.Center,
    ) {
        EmojiView("⚙️", c.services.images, 32.dp)
        if (progress > 0f) {
            Canvas(Modifier.size(52.dp)) {
                drawArc(Look.textMuted, -90f, 360f * progress, useCenter = false, style = Stroke(5.dp.toPx()))
            }
        }
    }
}

// ---- Panel ----

@Composable
private fun Panel(c: AppController) {
    val expanded = c.settings.panelExpanded
    val emergency by c.services.sounds.emergencyActive.collectAsState()
    Row(Modifier.fillMaxHeight().width(if (expanded) Look.panelWidth else Look.panelCollapsedWidth)) {
        if (expanded) {
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(start = Look.gap),
                verticalArrangement = Arrangement.spacedBy(Look.gap),
            ) {
                val m = Modifier.weight(1f).fillMaxWidth()
                PanelButton(c, "home", "Startseite", "🏠", m) { c.home() }
                PanelButton(c, "history", "Verlauf", "🕘", m) { c.openHistory() }
                PanelButton(c, "bell", "Klingel", "🔔", m) { c.bell() }
                PanelButton(
                    c, "emergency", if (emergency) "Stopp" else "Notfall", "🚨", m,
                    background = if (emergency) Look.emergencyActive else Look.surface,
                    border = Look.emergency,
                    textColor = if (emergency) Color.White else Look.emergency,
                ) { c.toggleEmergency() }
                PanelButton(c, "yes", "Ja", "👍", m) { c.yes() }
                PanelButton(c, "no", "Nein", "👎", m) { c.no() }
            }
        }
        // Griff zum Ein- und Ausklappen; der Zustand bleibt gespeichert (ADR 0013).
        FlatButton(
            c, "panel", if (expanded) "Panel einklappen" else "Panel ausklappen",
            Modifier.width(if (expanded) 34.dp else Look.panelCollapsedWidth - 8.dp).fillMaxHeight()
                .padding(start = if (expanded) 6.dp else Look.gap),
            background = Look.background,
            border = Color.Transparent,
            action = { c.togglePanel() },
        ) {
            Chevron(pointsRight = !expanded)
        }
    }
}

@Composable
private fun PanelButton(
    c: AppController,
    key: String,
    label: String,
    emoji: String,
    modifier: Modifier,
    background: Color = Look.surface,
    border: Color = Look.buttonBorder,
    textColor: Color = Look.text,
    action: () -> Unit,
) {
    FlatButton(c, key, label, modifier, background = background, border = border, action = action) {
        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiView(emoji, c.services.images, 40.dp)
            Spacer(Modifier.width(8.dp))
            BasicText(
                label,
                style = TextStyle(color = textColor, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 24.sp, stepSize = 1.sp),
            )
        }
    }
}

/** Schlichte Schaltfläche mit Auslösung beim Berühren; die ganze Fläche ist Klickfläche (ADR 0012). */
@Composable
fun FlatButton(
    c: AppController,
    key: String,
    label: String,
    modifier: Modifier,
    background: Color = Look.surface,
    border: Color = Look.buttonBorder,
    enabled: Boolean = true,
    action: () -> Unit,
    content: @Composable () -> Unit,
) {
    var flashing by remember { mutableStateOf(false) }
    val trigger = if (c.flashKey == key) c.flashCounter else null
    LaunchedEffect(trigger) {
        if (trigger != null) {
            flashing = true
            kotlinx.coroutines.delay(Look.FLASH_MS.toLong())
            flashing = false
        }
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier.clip(shape)
            .background(if (flashing) Look.flash else if (enabled) background else Look.background)
            .border(2.dp, if (enabled) border else Look.disabled, shape)
            .onTouchDown(label, enabled) { c.trigger(key, action) },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun Chevron(pointsRight: Boolean) {
    Canvas(Modifier.size(width = 18.dp, height = 40.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            if (pointsRight) {
                moveTo(w * 0.2f, h * 0.1f); lineTo(w * 0.8f, h * 0.5f); lineTo(w * 0.2f, h * 0.9f)
            } else {
                moveTo(w * 0.8f, h * 0.1f); lineTo(w * 0.2f, h * 0.5f); lineTo(w * 0.8f, h * 0.9f)
            }
        }
        drawPath(p, Look.textMuted, style = Stroke(4.dp.toPx()))
    }
}

// ---- Kachelfläche ----

/** Raster aus quadratischen Kacheln; Zeilen ergeben sich aus der Spaltenzahl und der Höhe (ADR 0005, 0013). */
private data class Grid(val cols: Int, val rows: Int, val edge: Dp) {
    val perPage: Int get() = cols * rows
}

private fun grid(width: Dp, height: Dp, cols: Int): Grid {
    val edgeW = (width - Look.gap * (cols - 1)) / cols
    val rows = max(1, ((height + Look.gap) / (edgeW + Look.gap)).toInt())
    val edge = minOf(edgeW, (height - Look.gap * (rows - 1)) / rows)
    return Grid(cols, rows, edge)
}

@Composable
private fun TileArea(c: AppController, width: Dp, height: Dp) {
    val tiles = remember(c.path, c.tree) { c.visibleLevel }
    val g = grid(width, height, c.settings.columns)
    val pageCount = max(1, ceil(tiles.size / g.perPage.toDouble()).toInt())
    LaunchedEffect(pageCount) { c.clampPage(pageCount) }
    val pageTiles = tiles.drop(c.page * g.perPage).take(g.perPage)
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(width).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Look.gap)) {
            for (r in 0 until g.rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(Look.gap)) {
                    for (col in 0 until g.cols) {
                        val t = pageTiles.getOrNull(r * g.cols + col)
                        if (t == null) Spacer(Modifier.size(g.edge)) else Tile(c, t, g.edge)
                    }
                }
            }
            if (tiles.isEmpty() && c.loaded) {
                BasicText("Keine Kacheln vorhanden.", style = TextStyle(color = Look.textMuted, fontSize = 24.sp))
            }
        }
        Spacer(Modifier.width(Look.gap))
        Paging(c, pageCount, Modifier.width(Look.pagingWidth).fillMaxHeight())
    }
}

@Composable
private fun Tile(c: AppController, t: VisibleTile, edge: Dp) {
    val key = "tile:" + t.key
    TileCard(
        label = t.displayLabel,
        motif = t.motif,
        color = tileColor(t.tile.color),
        images = c.services.images,
        flashTrigger = if (c.flashKey == key) c.flashCounter else null,
        modifier = Modifier.size(edge).onTouchDown(t.displayLabel) { c.trigger(key) { c.tapTile(t) } },
    )
}

/** Große Blätter-Buttons mit Seitenanzeige rechts (ADR 0012). */
@Composable
private fun Paging(c: AppController, pageCount: Int, modifier: Modifier, onUp: () -> Unit = { c.pageUp() }, onDown: () -> Unit = { c.pageDown(pageCount) }, page: Int = c.page) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Look.gap)) {
        val canUp = page > 0
        val canDown = page < pageCount - 1
        FlatButton(c, "page-up", "Seite zurück", Modifier.weight(1f).fillMaxWidth(), enabled = canUp, action = onUp) {
            Triangle(up = true, color = if (canUp) Look.text else Look.disabled)
        }
        BasicText(
            "${page + 1} / $pageCount",
            style = TextStyle(color = Look.text, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
        )
        FlatButton(c, "page-down", "Seite weiter", Modifier.weight(1f).fillMaxWidth(), enabled = canDown, action = onDown) {
            Triangle(up = false, color = if (canDown) Look.text else Look.disabled)
        }
    }
}

@Composable
private fun Triangle(up: Boolean, color: Color) {
    Canvas(Modifier.size(56.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            if (up) {
                moveTo(w / 2, h * 0.2f); lineTo(w * 0.9f, h * 0.8f); lineTo(w * 0.1f, h * 0.8f)
            } else {
                moveTo(w * 0.1f, h * 0.2f); lineTo(w * 0.9f, h * 0.2f); lineTo(w / 2, h * 0.8f)
            }
            close()
        }
        drawPath(p, color)
    }
}

// ---- Verlauf ----

@Composable
private fun HistoryArea(c: AppController, width: Dp, height: Dp) {
    val rowHeight = 92.dp
    val perPage = max(1, ((height + Look.gap) / (rowHeight + Look.gap)).toInt())
    val entries = c.history.entries
    val pageCount = max(1, ceil(entries.size / perPage.toDouble()).toInt())
    var page by remember(entries) { mutableStateOf(0) }
    if (page > pageCount - 1) page = pageCount - 1
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(width).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Look.gap)) {
            if (entries.isEmpty()) {
                BasicText("Noch keine Sätze gesprochen.", style = TextStyle(color = Look.textMuted, fontSize = 26.sp))
            }
            for ((i, e) in entries.drop(page * perPage).take(perPage).withIndex()) {
                FlatButton(c, "hist:${page * perPage + i}", e.text, Modifier.fillMaxWidth().height(rowHeight), action = { c.speakFromHistory(e.text) }) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            e.text,
                            modifier = Modifier.weight(1f),
                            style = TextStyle(color = Look.text, fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 30.sp, stepSize = 1.sp),
                        )
                        BasicText(formatTime(e.time), style = TextStyle(color = Look.textMuted, fontSize = 20.sp))
                    }
                }
            }
        }
        Spacer(Modifier.width(Look.gap))
        Paging(
            c, pageCount, Modifier.width(Look.pagingWidth).fillMaxHeight(),
            onUp = { if (page > 0) page-- }, onDown = { if (page < pageCount - 1) page++ }, page = page,
        )
    }
}

/** „2026-12-07T08:15:00+01:00“ → „07.12. 08:15“; Unbekanntes bleibt leer. */
fun formatTime(iso: String): String {
    val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2})").find(iso) ?: return ""
    val (_, mo, d, h, mi) = m.destructured
    return "$d.$mo. $h:$mi"
}
