package io.github.awalt1.christa.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Maße und Farben an einer Stelle, damit sie sich nach dem Test auf dem Tablet leicht nachjustieren lassen
 * (CLAUDE.md, ADR 0013, 0020). Auf dem Zieltablet entspricht 1 cm etwa 63 dp.
 */
object Look {
    // Zonen (ADR 0013)
    val headerHeight = 108.dp          // ~2,7 cm
    val headerButtonWidth = 132.dp     // „Nochmal sagen“, „Zurück“: Klickfläche größer als das Symbol
    val gearWidth = 64.dp              // Zahnrad: klein, nur für Bezugspersonen
    val panelWidth = 240.dp            // ~3,8 cm, fest sichtbar (ADR 0027). Bei 4 × 2 bis ~250 dp, ohne dass Kacheln schrumpfen
    val panelIcon = 60.dp
    val emergencyTopGap = 12.dp        // zusätzlicher Abstand zwischen „Nochmal sagen“ und dem Notfall (ADR 0029)
    val pagingBarMin = 80.dp           // ~1,3 cm; die Blätterleisten bekommen zusätzlich die Resthöhe (ADR 0026)
    const val previewNearAlpha = 0.8f  // Vorschau in den Blätterleisten: Deckkraft zum Raster hin …
    const val previewFarAlpha = 0f     // … und am Bildschirmrand (Verlauf, ADR 0026)
    val pagingButtonHeight = 60.dp     // Blätter-Button (Pille mit Pfeil) in der Leiste
    val pagingButtonWidth = 180.dp
    val pageDotsWidth = 24.dp          // Spalte für die Seitenpunkte am rechten Rand (mindestens; sie bekommt den ganzen Rest)
    val pageDot = 16.dp
    const val maxPageDots = 12         // darüber stehen Seite und Seitenzahl übereinander statt Punkten
    val gap = 12.dp

    // Kacheln (ADR 0020)
    val tileBorder = 8.dp
    val tileCorner = 14.dp
    val tileLabelMax = 28.sp
    val tileLabelMin = 14.sp

    // Kopfleiste
    val sentenceMax = 40.sp
    val sentenceMin = 18.sp

    // Tastatur (ADR 0028)
    val keyGap = 10.dp
    val keyLabelMax = 44.sp
    val keyLabelMin = 16.sp
    val suggestionLabelMax = 34.sp

    // Farben
    val background = Color(0xFFE6EAED)
    val surface = Color(0xFFFFFFFF)
    val text = Color(0xFF1B1B1B)
    val textMuted = Color(0xFF6B7378)
    val defaultTileColor = Color(0xFF90A4AE)
    val flash = Color(0xFFFFF59D)
    val buttonBorder = Color(0xFFB0BEC5)
    val emergency = Color(0xFFC62828)  // Rot bleibt dem Notfall vorbehalten (ADR 0020)
    val emergencyActive = Color(0xFFFF5252)
    val disabled = Color(0xFFCFD8DC)
    val previewBorder = Color(0xFFB0B7BB)  // Rand der grauen Vorschau-Kacheln
    val pagingNeutral = Color(0xFF546E7A)  // Blätterpfeil ohne Themenfarbe (Startseite, Verlauf)
    val cursor = Color(0xFF1E88E5)         // Schreibmarke der Tastatur
    val keyActive = Color(0xFFBBDEFB)      // gedrückte Umlaut-Taste
    val suggestion = Color(0xFFF1F8E9)     // Hintergrund der Wortvorschläge

    /** Dauer des Aufleuchtens nach dem Antippen (ADR 0012). */
    const val FLASH_MS = 350
}
