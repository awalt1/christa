package io.github.awalt1.christa.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Proportionale Skalierung auf andere Bildschirme (ADR 0033). Alle Maße in [Look] und in der Oberfläche sind für
 * das Zieltablet im Querformat ausgelegt. Auf anderen Geräten wird die ganze Oberfläche gleichmäßig vergrößert oder
 * verkleinert, sodass sie aussieht wie dort.
 */
object Scaling {
    /** Bezugsfläche: das Zieltablet im Querformat (1920 × 1200 Pixel bei 240 dpi). */
    val referenceWidth = 1280.dp
    val referenceHeight = 800.dp

    /** Abweichungen bis zu diesem Anteil (Rundung der Pixel) gelten als Bezugsgröße: Dort bleibt alles unverändert. */
    private const val SNAP = 0.01f

    /** Faktor, mit dem die Oberfläche für eine Fläche von [width] × [height] skaliert wird; passt immer ganz hinein. */
    fun factor(width: Dp, height: Dp): Float {
        if (width <= 0.dp || height <= 0.dp) return 1f
        val f = minOf(width / referenceWidth, height / referenceHeight)
        return if (abs(f - 1f) < SNAP) 1f else f
    }
}

/** Stellt den Inhalt so dar, als hätte das Gerät die Bezugsfläche: Ein dp (und ein sp) wächst oder schrumpft mit. */
@Composable
fun ScaledToReference(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val f = Scaling.factor(maxWidth, maxHeight)
        val density = LocalDensity.current
        if (f == 1f) {
            content()
        } else {
            CompositionLocalProvider(LocalDensity provides Density(density.density * f, density.fontScale)) {
                content()
            }
        }
    }
}
