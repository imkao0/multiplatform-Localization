enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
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
}
