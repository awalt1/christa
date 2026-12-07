package io.github.awalt1.christa.storage

import androidx.compose.ui.graphics.ImageBitmap

/** Ein gespeichertes Bild: Bytes und Dateiendung (`jpg` oder `png`). */
class EncodedImage(val bytes: ByteArray, val extension: String)

/** Bilder verkleinern und dekodieren, mit den eingebauten Mitteln der Plattform (ADR 0024). */
expect object ImageCodec {
    /**
     * Verkleinert ein JPEG oder PNG auf höchstens [maxPx] Kantenlänge (ADR 0006), dreht Handyfotos nach EXIF richtig
     * und kodiert neu: PNG bei Transparenz, sonst JPEG. `null`, wenn das Bild nicht lesbar ist.
     */
    fun downscaleForStorage(bytes: ByteArray, maxPx: Int): EncodedImage?

    /** Dekodiert in Zielgröße für die Anzeige. `null` bei Fehlern oder Speichermangel (ADR 0014). */
    fun decode(bytes: ByteArray, maxPx: Int): ImageBitmap?
}

/** Größte Kantenlänge gespeicherter Bilder (ADR 0006: Richtwert 512–800 px). */
const val STORED_IMAGE_MAX_PX = 800

/** Prüft anhand der ersten Bytes, ob es ein JPEG oder PNG ist. */
fun isJpegOrPng(bytes: ByteArray): Boolean =
    (bytes.size > 3 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) ||
        (bytes.size > 8 && bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte() && bytes[2] == 'N'.code.toByte() && bytes[3] == 'G'.code.toByte())
