package com.localization.sdk.loccommon

class MacOSPlatform : Platform {
    override val name: String = "MacOS"
}

actual fun getPlatform(): Platform = MacOSPlatform()
