package com.localization.sdk.loccommon

public class MacOSPlatform: Platform {
    override val name: String = "macOS"
}

public actual fun getPlatform(): Platform = MacOSPlatform()
