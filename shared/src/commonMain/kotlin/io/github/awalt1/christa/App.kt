package io.github.awalt1.christa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import io.github.awalt1.christa.platform.AppServices
import io.github.awalt1.christa.ui.LanguageScreen
import io.github.awalt1.christa.ui.Look
import io.github.awalt1.christa.ui.MainScreen
import io.github.awalt1.christa.ui.ScaledToReference
import io.github.awalt1.christa.ui.options.OptionsScreen

/** Einstiegspunkt der Oberfläche, gemeinsam für Android und Desktop. */
@Composable
fun App(services: AppServices) {
    val scope = rememberCoroutineScope()
    val controller = remember { AppController(services, scope).also { it.start() } }
    MaterialTheme(colorScheme = lightColorScheme()) {
        Box(Modifier.fillMaxSize().background(Look.background)) {
            // Auf anderen Bildschirmen gleichmäßig skaliert, auf dem Zieltablet unverändert (ADR 0033).
            ScaledToReference {
                // Bis der Inhalt geladen ist, bleibt die Fläche ruhig und leer, ohne Ladedialog.
                if (controller.loaded) {
                    when {
                        // Erster Start: erst die Sprache wählen (ADR 0025).
                        controller.needsLanguageChoice -> LanguageScreen(controller)
                        controller.screen == Screen.OPTIONS -> OptionsScreen(controller)
                        else -> MainScreen(controller)
                    }
                }
            }
        }
    }
}
