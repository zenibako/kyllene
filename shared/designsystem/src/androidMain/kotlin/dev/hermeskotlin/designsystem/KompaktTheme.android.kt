package dev.hermeskotlin.designsystem

import android.os.Build

actual val isEInkDevice: Boolean = Build.MANUFACTURER.equals("Mudita", ignoreCase = true)
