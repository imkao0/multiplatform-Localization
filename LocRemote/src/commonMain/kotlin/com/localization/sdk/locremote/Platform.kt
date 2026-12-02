package com.localization.sdk.locremote

public interface Platform {
    public val name: String
}

public expect fun getPlatform(): Platform
