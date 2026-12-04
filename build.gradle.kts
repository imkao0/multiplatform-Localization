buildscript {
    extra.apply {
        set("sharedMinSdk", 24)
        set("sharedCompileSdk", 34)
        set("javaVersion", JavaVersion.VERSION_17)
    }
}

plugins {
    alias(libs.plugins.androidApplication).apply(false)
    alias(libs.plugins.androidLibrary).apply(false)
    alias(libs.plugins.kotlinAndroid).apply(false)
    alias(libs.plugins.kotlinMultiplatform).apply(false)
    alias(libs.plugins.realm).apply(false)
    alias(libs.plugins.binaryCompatibilityValidator)
}

apiValidation {
    ignoredProjects.add("loc-gradle-plugin")
    ignoredProjects.add("desktop")
    ignoredProjects.add("android")
    nonPublicMarkers.add("com.localization.sdk.loccommon.InternalApi")
}
