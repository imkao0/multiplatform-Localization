package com.localization.sdk.loccatalog

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
