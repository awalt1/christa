package io.github.awalt1.christa

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.awalt1.christa.platform.AndroidServices

class MainActivity : ComponentActivity() {
    private lateinit var platform: AndroidServices

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidServices.installCrashHandler(this)
        // Display bleibt an, solange die App im Vordergrund ist (ADR 0014).
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()
        // Die Update-Funktion gibt es nur in der Variante "github" (ADR 0034).
        platform = AndroidServices(this, selfUpdate = BuildConfig.SELF_UPDATE)
        setContent { App(platform.services) }
    }

    override fun onResume() {
        super.onResume()
        platform.onResume()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    /** Systemleisten ausblenden, damit die Kacheln den Platz bekommen (ADR 0013); Wischen vom Rand holt sie kurz zurück. */
    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        platform.shutdown()
        super.onDestroy()
    }
}
