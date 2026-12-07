package io.github.awalt1.christa.storage

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/** Desktop: ImageIO zum Verkleinern, Skia zum Anzeigen. EXIF-Drehung wird am Desktop nicht ausgewertet. */
actual object ImageCodec {
    actual fun downscaleForStorage(bytes: ByteArray, maxPx: Int): EncodedImage? = try {
        val src = ImageIO.read(ByteArrayInputStream(bytes))
        src?.let {
            val scaled = scale(it, maxPx)
            val png = scaled.colorModel.hasAlpha()
            val out = ByteArrayOutputStream()
            val img = if (png) scaled else toRgb(scaled)
            ImageIO.write(img, if (png) "png" else "jpg", out)
            EncodedImage(out.toByteArray(), if (png) "png" else "jpg")
        }
    } catch (_: Throwable) {
        null
    }

    actual fun decode(bytes: ByteArray, maxPx: Int): ImageBitmap? = try {
        val img = org.jetbrains.skia.Image.makeFromEncoded(bytes)
        if (maxOf(img.width, img.height) > maxPx * 2) {
            // Sehr große Bilder vorher verkleinern, damit der Speicher nicht vollläuft.
            ImageIO.read(ByteArrayInputStream(bytes))?.let { scale(it, maxPx).toComposeImageBitmap() }
        } else {
            img.toComposeImageBitmap()
        }
    } catch (_: Throwable) {
        null
    }

    private fun scale(src: BufferedImage, maxPx: Int): BufferedImage {
        val m = maxOf(src.width, src.height)
        if (m <= maxPx) return src
        val f = maxPx.toDouble() / m
        val w = (src.width * f).toInt().coerceAtLeast(1)
        val h = (src.height * f).toInt().coerceAtLeast(1)
        val type = if (src.colorModel.hasAlpha()) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB
        val dst = BufferedImage(w, h, type)
        val g = dst.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        g.drawImage(src, 0, 0, w, h, null)
        g.dispose()
        return dst
    }

    private fun toRgb(src: BufferedImage): BufferedImage {
        if (src.type == BufferedImage.TYPE_INT_RGB) return src
        val dst = BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_RGB)
        val g = dst.createGraphics()
        g.drawImage(src, 0, 0, null)
        g.dispose()
        return dst
    }
}
