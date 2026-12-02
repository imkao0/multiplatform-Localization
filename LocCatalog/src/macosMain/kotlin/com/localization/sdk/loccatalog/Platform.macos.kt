package com.localization.sdk.loccatalog

class MacOSPlatform : Platform {
    override val name: String = "MacOS"
}

actual fun getPlatform(): Platform = MacOSPlatform()
