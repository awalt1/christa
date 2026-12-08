package io.github.awalt1.christa.ui

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScalingTest {
    @Test
    fun zieltabletBleibtUnveraendert() {
        // 1920 × 1200 Pixel bei 240 dpi: genau die Bezugsfläche, Faktor exakt 1.
        assertEquals(1f, Scaling.factor(1280.dp, 800.dp))
        // Kleine Rundungsabweichungen der Pixel ändern nichts.
        assertEquals(1f, Scaling.factor(1279.4.dp, 799.6.dp))
        assertEquals(1f, Scaling.factor(1281.dp, 801.dp))
    }

    @Test
    fun groessereUndKleinereFlaechenSkalierenGleichmaessig() {
        assertEquals(1.5f, Scaling.factor(1920.dp, 1200.dp))
        assertEquals(0.75f, Scaling.factor(960.dp, 600.dp))
    }

    @Test
    fun andereSeitenverhaeltnissePassenImmerHinein() {
        // 4:3-Tablet: die Breite begrenzt.
        val f43 = Scaling.factor(1024.dp, 768.dp)
        assertEquals(0.8f, f43)
        assertTrue(800.dp * f43 <= 768.dp)
        // Handy quer (sehr breit): die Höhe begrenzt.
        val phone = Scaling.factor(800.dp, 360.dp)
        assertEquals(0.45f, phone)
        assertTrue(1280.dp * phone <= 800.dp)
    }

    @Test
    fun leereFlaecheGibtFaktorEins() {
        assertEquals(1f, Scaling.factor(0.dp, 0.dp))
    }
}
