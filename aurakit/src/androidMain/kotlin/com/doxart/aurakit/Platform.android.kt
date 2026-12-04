package com.doxart.aurakit

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val os: AuraPlatformOs = AuraPlatformOs.Android
}

actual fun getPlatform(): Platform = AndroidPlatform()
