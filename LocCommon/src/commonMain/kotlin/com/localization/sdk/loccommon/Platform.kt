package com.localization.sdk.loccommon

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
