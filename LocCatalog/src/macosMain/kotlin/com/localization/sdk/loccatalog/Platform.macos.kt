package com.localization.sdk.loccatalog

public class MacOSPlatform: Platform {
    override val name: String = "macOS"
}

public actual fun getPlatform(): Platform = MacOSPlatform()
