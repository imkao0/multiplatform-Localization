plugins {
    `kotlin-dsl`
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.0"
    `maven-publish`
}

group = "com.localization.sdk"
version = "1.0.0"

gradlePlugin {
    plugins {
        create("locGradlePlugin") {
            id = "com.localization.sdk"
            implementationClass = "com.localization.sdk.locplugin.LocalizationPlugin"
            displayName = "Localization SDK Gradle Plugin"
            description = "Gradle plugin for compile-time string key codegen and translation validation"
        }
    }
}

dependencies {
    compileOnly(gradleApi())
    implementation(libs.kotlinx.serialization.cbor)
}
