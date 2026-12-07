package io.github.awalt1.christa.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.keyboard.ExtraKey
import io.github.awalt1.christa.keyboard.KeyboardLayout

/**
 * Tastatur für Freitext (ADR 0028): eine Reihe Wortvorschläge, drei Buchstabenreihen ohne Umschalttaste und eine Reihe
 * mit Wort löschen, Leertaste und Sprechen. Alle Tasten lösen beim Berühren aus, mit eigener, kürzerer Sperrzeit.
 * Der Text steht in der Kopfleiste.
 *
 * Vom Panel bleiben nur Notfall (oben links) und Startseite (unten links) an ihrem gewohnten Platz, die
 * Buchstabenreihen gehen dazwischen über die ganze Breite (ADR 0029).
 */
@Composable
fun KeyboardArea(c: AppController) {
    val layout = c.keyboardLayout
    val side = Modifier.width(Look.panelWidth - Look.gap).fillMaxHeight()
    Column(
        Modifier.fillMaxSize().padding(start = Look.gap, end = Look.gap, top = Look.emergencyTopGap),
        verticalArrangement = Arrangement.spacedBy(Look.keyGap),
    ) {
        Row(Modifier.weight(1f).fillMaxWidth()) {
            EmergencyButton(c, side)
            Spacer(Modifier.width(Look.gap))
            Suggestions(c, Modifier.weight(1f).fillMaxHeight())
        }
        KeyRow(Modifier.weight(1f).fillMaxWidth()) {
            for (ch in layout.rows[0]) LetterKey(c, ch)
        }
        KeyRow(Modifier.weight(1f).fillMaxWidth()) {
            for (ch in layout.rows[1]) LetterKey(c, ch)
            when (layout.extra) {
                ExtraKey.UMLAUT -> Key(
                    c, "umlaut", c.strings.keyUmlaut, "äöü", background = if (c.umlaut) Look.keyActive else Look.surface,
                ) { c.toggleUmlaut() }
                ExtraKey.APOSTROPHE -> Key(c, "apostrophe", "'", "'") { c.typeLetter('\'') }
            }
        }
        KeyRow(Modifier.weight(1f).fillMaxWidth()) {
            for (ch in layout.rows[2]) LetterKey(c, ch)
            Key(c, "question", "?", "?") { c.typeQuestion() }
            Key(c, "delete", c.strings.keyDelete, "⌫", units = 2f) { c.deleteChar() }
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
          HomeButton(c, side)
          Spacer(Modifier.width(Look.gap))
          KeyRow(Modifier.weight(1f).fillMaxHeight()) {
            Key(c, "delete-word", c.strings.keyDelete + " " + c.strings.keyDeleteWord, "⌫ " + c.strings.keyDeleteWord, units = 2f, maxFont = 30.sp) {
                c.deleteWord()
            }
            Key(c, "space", c.strings.keySpace, c.strings.keySpace, units = 5f, maxFont = 30.sp, textColor = Look.textMuted) {
                c.typeSpace()
            }
            FlatButton(
                c, "key:speak", c.strings.keySpeak, Modifier.weight(3f).fillMaxHeight(),
                border = Look.cursor, enabled = !c.freeText.isBlank, lockMs = c.settings.keyLockMs,
                action = { c.speakFreeText() },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiView("🔊", c.services.images, 52.dp)
                    Spacer(Modifier.width(12.dp))
                    BasicText(
                        c.strings.keySpeak,
                        style = TextStyle(color = Look.text, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = Look.keyLabelMin, maxFontSize = 32.sp, stepSize = 1.sp),
                    )
                }
            }
          }
        }
    }
}

@Composable
private fun KeyRow(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Look.keyGap), content = content)
}

/** Buchstabentaste, groß beschriftet. Mit gedrückter Umlaut-Taste zeigen a, o, u und s ihren Umlaut. */
@Composable
private fun RowScope.LetterKey(c: AppController, ch: Char) {
    val umlaut = if (c.umlaut) KeyboardLayout.UMLAUTS[ch] else null
    val shown = umlaut ?: ch
    val display = if (shown == 'ß') "ß" else shown.uppercaseChar().toString()
    Key(c, "letter-$ch", display, display, background = if (umlaut != null) Look.keyActive else Look.surface) {
        c.typeLetter(ch)
    }
}

@Composable
private fun RowScope.Key(
    c: AppController,
    key: String,
    label: String,
    display: String,
    units: Float = 1f,
    background: Color = Look.surface,
    maxFont: TextUnit = Look.keyLabelMax,
    textColor: Color = Look.text,
    action: () -> Unit,
) {
    FlatButton(
        c, "key:$key", label, Modifier.weight(units).fillMaxHeight(),
        background = background, lockMs = c.settings.keyLockMs, action = action,
    ) {
        BasicText(
            display,
            modifier = Modifier.padding(horizontal = 4.dp),
            style = TextStyle(color = textColor, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = Look.keyLabelMin, maxFontSize = maxFont, stepSize = 1.sp),
        )
    }
}

/**
 * Vier Wortvorschläge. Nach jeder Änderung des Texts erscheinen sie kurz blass und sind gesperrt, damit kein gerade
 * nachgerutschtes Wort ausgelöst wird (ADR 0028).
 */
@Composable
private fun Suggestions(c: AppController, modifier: Modifier) {
    val words = remember(c.freeText, c.predictor) { c.suggestions }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(c.freeText) {
        fade.snapTo(0.35f)
        fade.animateTo(1f, tween(AppController.SUGGESTION_LOCK_MS.toInt(), easing = LinearEasing))
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Look.keyGap)) {
        for (i in 0 until SUGGESTION_COUNT) {
            val w = words.getOrNull(i)
            FlatButton(
                c, "suggestion:$i", w ?: "", Modifier.weight(1f).fillMaxHeight(),
                background = if (w != null) Look.suggestion else Look.background,
                enabled = w != null,
                lockMs = c.settings.keyLockMs,
                guard = { !c.suggestionsLocked },
                action = { if (w != null) c.takeSuggestion(w) },
            ) {
                if (w != null) {
                    BasicText(
                        w,
                        modifier = Modifier.padding(horizontal = 8.dp).alpha(fade.value),
                        style = TextStyle(color = Look.text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = Look.keyLabelMin, maxFontSize = Look.suggestionLabelMax, stepSize = 1.sp),
                    )
                }
            }
        }
    }
}

private const val SUGGESTION_COUNT = 4
