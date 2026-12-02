package com.localization.sdk.loccore

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
