package io.github.awalt1.christa.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.content.Emoji
import io.github.awalt1.christa.content.Motif
import io.github.awalt1.christa.platform.ImageLoader
import kotlinx.coroutines.delay

/** Zeigt ein Motiv: Bild, ein bis drei Emojis nebeneinander oder einen neutralen Platzhalter (ADR 0007, 0014). */
@Composable
fun MotifView(motif: Motif, images: ImageLoader, modifier: Modifier = Modifier, crop: Boolean = false, gray: Boolean = false) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val px = with(LocalDensity.current) { maxOf(maxWidth, maxHeight).roundToPx() }.coerceIn(48, 1024)
        when {
            motif.image != null -> {
                val bmp by produceState<ImageBitmap?>(null, motif.image, px) { value = images.loadContentImage(motif.image, px) }
                val b = bmp
                if (b != null) {
                    Image(
                        b,
                        contentDescription = null,
                        contentScale = if (crop) ContentScale.Crop else ContentScale.Fit,
                        colorFilter = if (gray) grayFilter else null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                    )
                } else {
                    Placeholder(minOf(maxWidth, maxHeight))
                }
            }
            motif.emoji != null -> {
                val list = remember(motif.emoji) { Emoji.split(motif.emoji).emojis.take(3) }
                val each = if (list.size <= 1) minOf(maxWidth, maxHeight) else minOf(maxWidth / list.size, maxHeight)
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    for (e in list) EmojiView(e, images, each, gray)
                }
            }
            else -> Placeholder(minOf(maxWidth, maxHeight))
        }
    }
}

@Composable
fun EmojiView(emoji: String, images: ImageLoader, size: Dp, gray: Boolean = false) {
    val px = with(LocalDensity.current) { size.roundToPx() }.coerceIn(24, 512)
    val bmp by produceState<ImageBitmap?>(null, emoji, px) { value = images.loadEmoji(emoji, px) }
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) {
            Image(b, contentDescription = null, modifier = Modifier.fillMaxSize(), colorFilter = if (gray) grayFilter else null)
        } else {
            // Ersatz, bis die OpenMoji-Grafik geladen ist oder falls sie fehlt: Schrift des Geräts.
            val fs = with(LocalDensity.current) { (size * 0.7f).toSp() }
            BasicText(emoji, style = TextStyle(fontSize = fs, textAlign = TextAlign.Center))
        }
    }
}

@Composable
private fun Placeholder(size: Dp) {
    Box(
        Modifier.size(size * 0.6f).clip(RoundedCornerShape(12.dp)).background(Look.disabled),
    )
}

/**
 * Eine Kachel: helle Fläche, farbiger Rand ([color], ADR 0020), Motiv und Beschriftung.
 * [flashTrigger] wechselt bei jeder Auslösung dieser Kachel und lässt sie kurz aufleuchten (ADR 0012).
 * [muted] zeichnet sie grau, als Vorschau in den Blätterleisten (ADR 0026).
 */
@Composable
fun TileCard(
    label: String,
    motif: Motif,
    color: Color,
    images: ImageLoader,
    flashTrigger: Int?,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
) {
    var flashing by remember { mutableStateOf(false) }
    LaunchedEffect(flashTrigger) {
        if (flashTrigger != null) {
            flashing = true
            delay(Look.FLASH_MS.toLong())
            flashing = false
        }
    }
    val bg by animateColorAsState(if (flashing) Look.flash else Look.surface, tween(if (flashing) 60 else 250))
    val shape = RoundedCornerShape(Look.tileCorner)
    Column(
        modifier
            .clip(shape)
            .background(bg)
            .border(Look.tileBorder, if (muted) Look.previewBorder else color, shape)
            .padding(Look.tileBorder + 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MotifView(motif, images, Modifier.weight(1f).fillMaxWidth().padding(bottom = 6.dp), gray = muted)
        BasicText(
            label,
            modifier = Modifier.fillMaxWidth().weight(0.55f),
            style = TextStyle(
                color = if (muted) Look.textMuted else Look.text,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = 1.1.em(),
            ),
            maxLines = 3,
            autoSize = TextAutoSize.StepBased(minFontSize = Look.tileLabelMin, maxFontSize = Look.tileLabelMax, stepSize = 1.sp),
        )
    }
}

/** Entsättigt Bilder und Emojis (Vorschau in den Blätterleisten, ADR 0026). */
private val grayFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

private fun Double.em() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Em)

/** Farbe aus `color` der Kachel (0xRRGGBB) oder die Standardfarbe. */
fun tileColor(rgb: Int?): Color = if (rgb == null) Look.defaultTileColor else Color(0xFF000000 or rgb.toLong())
