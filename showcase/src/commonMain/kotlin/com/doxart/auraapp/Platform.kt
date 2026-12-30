package com.doxart.auraapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
