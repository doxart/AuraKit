package com.doxart.aurakit

enum class AuraPlatformOs {
    Android,
    IOS
}

interface Platform {
    val name: String
    val os: AuraPlatformOs
}

expect fun getPlatform(): Platform
