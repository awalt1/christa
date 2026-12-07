package io.github.awalt1.christa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.awalt1.christa.AppController
import io.github.awalt1.christa.i18n.Language

/**
 * Sprachwahl beim ersten Start (ADR 0025). Zweisprachig beschriftet, große Flächen mit Flagge.
 * Erscheint nur einmal; danach lässt sich die Sprache in den Optionen ändern.
 */
@Composable
fun LanguageScreen(c: AppController) {
    Column(
        Modifier.fillMaxSize().background(Look.background).padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BasicText(
            Language.entries.joinToString("  ·  ") { it.strings.chooseLanguage },
            style = TextStyle(color = Look.text, fontSize = 36.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(48.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            for (language in Language.entries) {
                FlatButton(
                    c, "language:${language.code}", language.nativeName,
                    Modifier.size(width = 300.dp, height = 300.dp),
                    action = { c.chooseInitialLanguage(language) },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmojiView(language.flag, c.services.images, 150.dp)
                        Spacer(Modifier.height(24.dp))
                        BasicText(language.nativeName, style = TextStyle(color = Look.text, fontSize = 36.sp, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
        Spacer(Modifier.height(48.dp))
        BasicText(
            Language.entries.joinToString("\n") { it.strings.languageLaterHint },
            style = TextStyle(color = Look.textMuted, fontSize = 20.sp, textAlign = TextAlign.Center),
        )
    }
}
