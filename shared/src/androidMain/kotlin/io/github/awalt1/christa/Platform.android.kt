package io.github.awalt1.christa

import android.os.Build

internal actual fun platformName(): String = "Android ${Build.VERSION.RELEASE}"
