package io.github.awalt1.christa.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.awalt1.christa.App
import io.github.awalt1.christa.platform.DesktopServices

// 1280 x 800 dp entspricht dem Zieltablet im Querformat (1920 x 1200 Pixel bei 240 dpi).
// Das Fenster lässt sich frei verändern: Die Oberfläche skaliert dann proportional mit (ADR 0033).
fun main() {
    val services = DesktopServices.create(appVersion = "0.1.0 (Desktop)")
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "christa",
            state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
        ) {
            App(services)
        }
    }
}
