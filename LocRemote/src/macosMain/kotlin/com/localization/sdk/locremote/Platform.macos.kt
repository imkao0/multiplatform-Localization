package com.localization.sdk.locremote

class MacOSPlatform : Platform {
    override val name: String = "MacOS"
}

actual fun getPlatform(): Platform = MacOSPlatform()
