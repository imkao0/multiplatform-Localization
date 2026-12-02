package com.localization.sdk.loccatalog

public interface Platform {
    public val name: String
}

public expect fun getPlatform(): Platform
