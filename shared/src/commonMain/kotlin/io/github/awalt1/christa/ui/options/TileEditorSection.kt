package io.github.awalt1.christa.ui.options

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.awalt1.christa.AppController

/** Kachel-Editor: folgt in einem eigenen Schritt. Bis dahin werden Kacheln am PC in der YAML bearbeitet und importiert. */
@Composable
fun TileEditorSection(c: AppController) {
    Text(
        "Der Kachel-Editor folgt. Bis dahin: unter „Import & Export“ ein Paket exportieren, content.yaml am PC " +
            "bearbeiten und das Paket wieder importieren. Aktuell ${c.content.allTiles().count()} Kacheln.",
    )
}
