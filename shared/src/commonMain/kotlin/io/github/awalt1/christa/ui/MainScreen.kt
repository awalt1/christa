package io.github.awalt1.christa.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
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
import kotlin.math.roundToInt

/** Alltagsansicht (ADR 0013, 0026): Kopfleiste, Panel links, Kachelfläche mit Blätterleisten oben und unten. */
@Composable
fun MainScreen(c: AppController) {
    Column(Modifier.fillMaxSize().background(Look.background)) {
        Header(c)
        Row(Modifier.weight(1f).fillMaxWidth().padding(bottom = Look.gap)) {
            if (c.screen == Screen.KEYBOARD) {
                // Auf der Tastatur nur Notfall und Startseite, die Buchstaben gehen über die ganze Breite (ADR 0029).
                KeyboardArea(c)
            } else {
                Panel(c)
                Spacer(Modifier.width(Look.gap))
                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                    when (c.screen) {
                        Screen.HISTORY -> HistoryArea(c, maxHeight)
                        else -> TileArea(c, maxWidth, maxHeight)
                    }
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
        // So breit wie die Panel-Buttons darunter, damit beide bündig abschließen.
        HeaderButton(c, "repeat", c.strings.repeat, "🔁", Modifier.width(Look.panelWidth - Look.gap)) { c.repeat() }
        Spacer(Modifier.width(Look.gap))
        Box(
            Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(Look.surface)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val header = c.path.header()
            val (plain, muted) = when {
                c.screen == Screen.HISTORY -> c.strings.history to true
                c.screen == Screen.KEYBOARD -> c.freeText.text to c.freeText.isBlank
                header != null -> header.text to header.orientation
                else -> (c.lastSentence ?: "") to false
            }
            val text = if (c.screen == Screen.KEYBOARD) keyboardHeader(c) else AnnotatedString(plain)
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
        HeaderButton(c, "back", c.strings.back, "⬅️", Modifier.width(Look.headerButtonWidth)) {
            when (c.screen) {
                Screen.HISTORY -> c.closeHistory()
                Screen.KEYBOARD -> c.closeKeyboard()
                else -> c.back()
            }
        }
        Spacer(Modifier.width(Look.gap))
        Gear(c)
    }
}

/** Kopfleiste auf der Tastatur: der Text mit Schreibmarke, leer ein grauer Hinweis, gesprochen ohne Marke (ADR 0028). */
private fun keyboardHeader(c: AppController): AnnotatedString = buildAnnotatedString {
    val t = c.freeText
    when {
        t.spoken -> append(t.text)
        t.isBlank -> withStyle(SpanStyle(color = Look.textMuted)) { append(c.strings.keyboardPlaceholder) }
        else -> {
            append(t.text)
            withStyle(SpanStyle(color = Look.cursor, fontWeight = FontWeight.Normal)) { append("|") }
        }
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

/**
 * Panel von oben nach unten: Notfall, Klingel, Verlauf, Ja, Nein, Startseite (ADR 0029). Der Notfall liegt fern der
 * unteren Kante, an der die Hände ruhen, mit etwas mehr Abstand zu „Nochmal sagen“ darüber.
 */
@Composable
private fun Panel(c: AppController) {
    // Immer sichtbar, nicht einklappbar: Ein Griff ließe sich aus Versehen treffen (ADR 0027).
    Column(
        Modifier.fillMaxHeight().width(Look.panelWidth).padding(start = Look.gap, top = Look.emergencyTopGap),
        verticalArrangement = Arrangement.spacedBy(Look.gap),
    ) {
        val m = Modifier.weight(1f).fillMaxWidth()
        val s = c.strings
        EmergencyButton(c, m)
        PanelButton(c, "bell", s.bell, "🔔", m) { c.bell() }
        PanelButton(c, "history", s.history, "🕘", m) { c.openHistory() }
        PanelButton(c, "yes", s.yes, "👍", m) { c.yes() }
        PanelButton(c, "no", s.no, "👎", m) { c.no() }
        HomeButton(c, m)
    }
}

/** Notfall: lautes Signal und fester Satz, erneutes Antippen beendet es (ADR 0012). */
@Composable
internal fun EmergencyButton(c: AppController, modifier: Modifier) {
    val emergency by c.services.sounds.emergencyActive.collectAsState()
    val s = c.strings
    PanelButton(
        c, "emergency", if (emergency) s.emergencyStop else s.emergency, "🚨", modifier,
        background = if (emergency) Look.emergencyActive else Look.surface,
        border = Look.emergency,
        textColor = if (emergency) Color.White else Look.emergency,
    ) { c.toggleEmergency() }
}

@Composable
internal fun HomeButton(c: AppController, modifier: Modifier) {
    PanelButton(c, "home", c.strings.home, "🏠", modifier) { c.home() }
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
            EmojiView(emoji, c.services.images, Look.panelIcon)
            Spacer(Modifier.width(12.dp))
            BasicText(
                label,
                style = TextStyle(color = textColor, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 30.sp, stepSize = 1.sp),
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
    lockMs: Int = c.settings.lockMs,
    guard: () -> Boolean = { true },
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
            .onTouchDown(label, enabled) { if (guard()) c.trigger(key, lockMs, action) },
        contentAlignment = Alignment.Center,
    ) { content() }
}

// ---- Kachelfläche ----

/**
 * Raster aus quadratischen Kacheln (ADR 0005, 0013, 0026). Die Spaltenzahl kommt aus der Einstellung, die Zeilen
 * aus der Höhe, die nach den beiden Blätterleisten bleibt. Passt eine Zeile fast, wird sie genommen und die Kacheln
 * werden etwas kleiner; was an Höhe übrig bleibt, bekommen die Leisten.
 */
private data class Grid(val cols: Int, val rows: Int, val edge: Dp) {
    val perPage: Int get() = cols * rows
    val width: Dp get() = edge * cols + Look.gap * (cols - 1)
    val height: Dp get() = edge * rows + Look.gap * (rows - 1)
}

private fun grid(width: Dp, height: Dp, cols: Int): Grid {
    val edgeW = (width - Look.gap * (cols - 1)) / cols
    val tileHeight = height - (Look.pagingBarMin + Look.gap) * 2
    val rows = max(1, ((tileHeight + Look.gap) / (edgeW + Look.gap)).roundToInt())
    val edge = minOf(edgeW, (tileHeight - Look.gap * (rows - 1)) / rows)
    return Grid(cols, rows, edge)
}

@Composable
private fun TileArea(c: AppController, width: Dp, height: Dp) {
    val tiles = remember(c.path, c.tree, c.settings.otherTile, c.strings) { c.visibleLevel }
    val g = grid(width - Look.pageDotsWidth, height, c.settings.columns)
    val pageCount = max(1, ceil(tiles.size / g.perPage.toDouble()).toInt())
    LaunchedEffect(pageCount) { c.clampPage(pageCount) }
    val start = c.page * g.perPage
    val pageTiles = tiles.drop(start).take(g.perPage)
    // Vorschau: letzte Reihe der vorigen Seite (die immer voll ist) und erste Reihe der nächsten Seite.
    val previous = if (c.page > 0) tiles.drop(start - g.cols).take(g.cols) else emptyList()
    val next = tiles.drop(start + g.perPage).take(g.cols)
    val barHeight = (height - g.height) / 2 - Look.gap
    // Pfeil in der Farbe des Themas: die nächste Kachel im Pfad mit eigener Farbe, auf der Startseite neutral.
    val accent = c.path.steps.lastOrNull { it.tile.color != null }?.let { tileColor(it.tile.color) } ?: Look.pagingNeutral
    Row(Modifier.fillMaxSize()) {
      Box(Modifier.width(g.width).fillMaxHeight()) {
        Column(Modifier.width(g.width).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Look.gap)) {
            PagingBar(c, up = true, active = c.page > 0, Modifier.fillMaxWidth().height(barHeight), { c.pageUp() }, accent) {
                PreviewRow(c, previous, g.edge, showBottom = true)
            }
            Box(Modifier.size(g.width, g.height)) {
                Column(verticalArrangement = Arrangement.spacedBy(Look.gap)) {
                    for (r in 0 until g.rows) {
                        Row(horizontalArrangement = Arrangement.spacedBy(Look.gap)) {
                            for (col in 0 until g.cols) {
                                val t = pageTiles.getOrNull(r * g.cols + col)
                                if (t == null) Spacer(Modifier.size(g.edge)) else Tile(c, t, g.edge)
                            }
                        }
                    }
                }
                if (tiles.isEmpty() && c.loaded) {
                    BasicText(c.strings.noTiles, style = TextStyle(color = Look.textMuted, fontSize = 24.sp))
                }
            }
            PagingBar(
                c, up = false, active = c.page < pageCount - 1, Modifier.fillMaxWidth().height(barHeight),
                { c.pageDown(pageCount) }, accent,
            ) {
                PreviewRow(c, next, g.edge, showBottom = false)
            }
        }
      }
      // Seitenpunkte mittig im ganzen freien Rand rechts neben den Kacheln: Die Blätter-Buttons schalten durch sie hindurch.
      Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
          PageDots(c.page, pageCount, accent)
      }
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

/**
 * Blätterleiste über die ganze Breite (ADR 0026). Sie hat keinen eigenen Rahmen: Die Vorschau liegt auf dem
 * Hintergrund und läuft zum Bildschirmrand hin aus, darüber sitzt ein farbiger Blätter-Button mit Pfeil und
 * Seitenpunkten. Getippt werden darf auf die ganze Leiste. Gibt es in ihre Richtung nichts mehr, bleibt sie leer und
 * reagiert nicht; die Kacheln bleiben trotzdem an ihrem Platz.
 */
@Composable
private fun PagingBar(
    c: AppController,
    up: Boolean,
    active: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
    accent: Color = Look.pagingNeutral,
    preview: @Composable () -> Unit = {},
) {
    val key = if (up) "page-up" else "page-down"
    val label = if (up) c.strings.pageUp else c.strings.pageDown
    var flashing by remember { mutableStateOf(false) }
    val trigger = if (c.flashKey == key) c.flashCounter else null
    LaunchedEffect(trigger) {
        if (trigger != null) {
            flashing = true
            kotlinx.coroutines.delay(Look.FLASH_MS.toLong())
            flashing = false
        }
    }
    Box(
        modifier.onTouchDown(label, active) { c.trigger(key, action = onClick) },
        contentAlignment = Alignment.Center,
    ) {
        if (active) {
            preview()
            val content = if (flashing) Look.text else Look.surface
            Box(
                Modifier.size(Look.pagingButtonWidth, Look.pagingButtonHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (flashing) Look.flash else accent)
                    .border(3.dp, Look.surface, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center,
            ) {
                Triangle(up = up, color = content)
            }
        }
    }
}

/**
 * Angeschnittene Kachelreihe in einer Blätterleiste, grau und zum Bildschirmrand hin ausgeblendet: Zum Raster hin
 * ist sie am deutlichsten. Sie ist kein eigenes Ziel, die ganze Leiste blättert.
 */
@Composable
private fun PreviewRow(c: AppController, tiles: List<VisibleTile>, edge: Dp, showBottom: Boolean) {
    // showBottom: obere Leiste, das Raster liegt darunter. Sonst untere Leiste, das Raster liegt darüber.
    val near = Color.Black.copy(alpha = Look.previewNearAlpha)
    val far = Color.Black.copy(alpha = Look.previewFarAlpha)
    val mask = Brush.verticalGradient(if (showBottom) listOf(far, near) else listOf(near, far))
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(mask, blendMode = BlendMode.DstIn)
            },
        contentAlignment = if (showBottom) Alignment.BottomStart else Alignment.TopStart,
    ) {
        Row(
            Modifier.wrapContentHeight(if (showBottom) Alignment.Bottom else Alignment.Top, unbounded = true)
                .requiredHeight(edge),
            horizontalArrangement = Arrangement.spacedBy(Look.gap),
        ) {
            for (t in tiles) {
                TileCard(t.displayLabel, t.motif, Look.previewBorder, c.services.images, null, Modifier.size(edge), muted = true)
            }
        }
    }
}

/**
 * Seitenanzeige als senkrechte Punkte: einer je Seite, die aktuelle gefüllt. Bei sehr vielen Seiten stehen
 * aktuelle Seite und Seitenzahl übereinander. Nur bei mehr als einer Seite.
 */
@Composable
private fun PageDots(page: Int, pageCount: Int, color: Color) {
    if (pageCount <= 1) return
    if (pageCount > Look.maxPageDots) {
        val style = TextStyle(color = color, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText("${page + 1}", style = style)
            Box(Modifier.size(width = 14.dp, height = 2.dp).background(color))
            BasicText("$pageCount", style = style)
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        for (i in 0 until pageCount) {
            val m = Modifier.size(Look.pageDot).clip(CircleShape)
            Box(if (i == page) m.background(color) else m.border(2.dp, color, CircleShape))
        }
    }
}

@Composable
private fun Triangle(up: Boolean, color: Color) {
    Canvas(Modifier.size(36.dp)) {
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
private fun HistoryArea(c: AppController, height: Dp) {
    val rowHeight = 92.dp
    val listHeight = height - (Look.pagingBarMin + Look.gap) * 2
    val perPage = max(1, ((listHeight + Look.gap) / (rowHeight + Look.gap)).toInt())
    val entries = c.history.entries
    val pageCount = max(1, ceil(entries.size / perPage.toDouble()).toInt())
    var page by remember(entries) { mutableStateOf(0) }
    if (page > pageCount - 1) page = pageCount - 1
    Row(Modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Look.gap)) {
        PagingBar(c, up = true, active = page > 0, Modifier.fillMaxWidth().height(Look.pagingBarMin), { if (page > 0) page-- })
        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Look.gap)) {
            if (entries.isEmpty()) {
                BasicText(c.strings.historyEmpty, style = TextStyle(color = Look.textMuted, fontSize = 26.sp))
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
                        BasicText(c.strings.formatTime(e.time), style = TextStyle(color = Look.textMuted, fontSize = 20.sp))
                    }
                }
            }
        }
        PagingBar(
            c, up = false, active = page < pageCount - 1, Modifier.fillMaxWidth().height(Look.pagingBarMin),
            { if (page < pageCount - 1) page++ },
        )
    }
    Box(Modifier.width(Look.pageDotsWidth).fillMaxHeight(), contentAlignment = Alignment.Center) {
        PageDots(page, pageCount, Look.pagingNeutral)
    }
    }
}
