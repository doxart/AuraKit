package com.doxart.aurakit

import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val os: AuraPlatformOs = AuraPlatformOs.IOS
}

actual fun getPlatform(): Platform = IOSPlatform()
