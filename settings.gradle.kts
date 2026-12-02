enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "multiplatform-Localization"

include(":LocCommon")
include(":LocCatalog")
include(":LocRemote")
include(":LocCore")
include(":LocCompose")
include(":loc-gradle-plugin")

if (extra.has("withSamples") || providers.gradleProperty("withSamples").isPresent) {
    include(":samples:desktop")
    include(":samples:android")
}
