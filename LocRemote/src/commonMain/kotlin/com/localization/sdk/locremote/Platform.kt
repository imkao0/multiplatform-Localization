package com.localization.sdk.locremote

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
