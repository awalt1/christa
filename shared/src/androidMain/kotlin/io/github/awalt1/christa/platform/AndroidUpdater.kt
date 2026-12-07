package io.github.awalt1.christa.platform

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.github.awalt1.christa.update.Release
import io.github.awalt1.christa.update.UpdateCheck
import io.github.awalt1.christa.update.UpdateException
import io.github.awalt1.christa.update.Updater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Update über GitHub Releases (ADR 0010): nur auf Knopfdruck im Admin-Bereich, ohne Token, ohne weiteren Netzverkehr.
 * Die Installation bestätigt ein Mensch im System-Dialog.
 */
class AndroidUpdater(context: Context) : Updater {
    private val ctx = context.applicationContext

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "christa-app")
    }

    override suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        val conn = try {
            open(UpdateCheck.LATEST_URL).apply { setRequestProperty("Accept", "application/vnd.github+json") }
        } catch (e: IOException) {
            throw UpdateException(noConnection(e))
        }
        try {
            val code = try { conn.responseCode } catch (e: IOException) { throw UpdateException(noConnection(e)) }
            when (code) {
                200 -> {}
                404 -> throw UpdateException("Es ist noch keine Version veröffentlicht.")
                403, 429 -> throw UpdateException("GitHub nimmt gerade keine Anfragen an (Abfragegrenze). Bitte in einer Stunde erneut versuchen.")
                else -> throw UpdateException("GitHub antwortet mit Fehler $code.")
            }
            val body = conn.inputStream.use { it.readBytes() }
            if (body.size > 2_000_000) throw UpdateException("Antwort von GitHub zu groß.")
            UpdateCheck.parseLatest(body.toString(Charsets.UTF_8))
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun downloadAndInstall(release: Release, progress: (Float) -> Unit) {
        if (!ctx.packageManager.canRequestPackageInstalls()) {
            runCatching {
                ctx.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            throw UpdateException(
                "Android muss christa erst erlauben, Updates zu installieren. Bitte in den Einstellungen " +
                    "„Dieser Quelle vertrauen“ einschalten, zurückkehren und erneut auf „Installieren“ tippen.",
            )
        }
        val apk = File(ctx.cacheDir, "update.apk")
        withContext(Dispatchers.IO) {
            download(release, apk, progress)
            install(apk)
        }
    }

    private fun download(release: Release, target: File, progress: (Float) -> Unit) {
        val tmp = File(target.path + ".part")
        val conn = open(release.apkUrl)
        try {
            val code = try { conn.responseCode } catch (e: IOException) { throw UpdateException(noConnection(e)) }
            if (code != 200) throw UpdateException("Download fehlgeschlagen (Fehler $code).")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSize
            if (total > MAX_APK) throw UpdateException("Die App-Datei ist ungewöhnlich groß, Download abgebrochen.")
            val free = ctx.cacheDir.usableSpace
            if (total > 0 && free < total + 20_000_000) throw UpdateException("Zu wenig freier Speicher für das Update.")
            try {
                conn.inputStream.use { input ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(64 * 1024)
                        var done = 0L
                        var lastReported = -1
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            done += n
                            if (done > MAX_APK) throw UpdateException("Die App-Datei ist ungewöhnlich groß, Download abgebrochen.")
                            if (total > 0) {
                                val pct = (done * 100 / total).toInt()
                                if (pct != lastReported) {
                                    lastReported = pct
                                    progress(done.toFloat() / total)
                                }
                            }
                        }
                        out.fd.sync()
                    }
                }
            } catch (e: IOException) {
                throw UpdateException("Download abgebrochen. Bitte erneut versuchen.")
            }
            if (total > 0 && tmp.length() != total) throw UpdateException("Download unvollständig. Bitte erneut versuchen.")
            target.delete()
            if (!tmp.renameTo(target)) throw UpdateException("Update-Datei konnte nicht gespeichert werden.")
        } finally {
            conn.disconnect()
            tmp.delete()
        }
    }

    /** Übergibt das APK an Android. Ob die Signatur passt, prüft Android selbst (ADR 0010: ein Schlüssel für alles). */
    private fun install(apk: File) {
        val installer = ctx.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            .apply { setAppPackageName(ctx.packageName) }
        val id = installer.createSession(params)
        try {
            installer.openSession(id).use { session ->
                session.openWrite("christa.apk", 0, apk.length()).use { out ->
                    apk.inputStream().use { it.copyTo(out, 64 * 1024) }
                    session.fsync(out)
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
                val pi = PendingIntent.getBroadcast(ctx, id, Intent(ctx, UpdateReceiver::class.java), flags)
                session.commit(pi.intentSender)
            }
        } catch (e: Exception) {
            runCatching { installer.abandonSession(id) }
            throw UpdateException("Installation konnte nicht gestartet werden: ${e.message}")
        } finally {
            apk.delete()
        }
    }

    companion object {
        const val MAX_APK = 300L * 1024 * 1024
        fun noConnection(e: Exception) = "Keine Verbindung zu GitHub. Ist das WLAN eingeschaltet? (${e.javaClass.simpleName}: ${e.message})"
    }
}

/** Rückmeldung des PackageInstallers: Bestätigungsdialog des Systems öffnen. */
class UpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            @Suppress("DEPRECATION")
            val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
            confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(confirm) }
        } else if (status != PackageInstaller.STATUS_SUCCESS) {
            android.util.Log.w("christa", "Update nicht installiert: $status ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}")
        }
    }
}
