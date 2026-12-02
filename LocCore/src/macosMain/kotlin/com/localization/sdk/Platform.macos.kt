package com.localization.sdk.loccore

public class MacOSPlatform: Platform {
    override val name: String = "macOS"
}

public actual fun getPlatform(): Platform = MacOSPlatform()
