package com.localization.sdk.loccommon

public interface Platform {
    public val name: String
}

public expect fun getPlatform(): Platform
