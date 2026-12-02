plugins {
    `kotlin-dsl`
}

group = "com.localization.sdk"
version = "1.0.0"

gradlePlugin {
    plugins {
        create("locGradlePlugin") {
            id = "com.localization.sdk"
            implementationClass = "com.localization.sdk.plugin.LocalizationPlugin"
            displayName = "Localization SDK Gradle Plugin"
            description = "Gradle plugin for compile-time string key codegen and translation validation"
        }
    }
}

dependencies {
    compileOnly(gradleApi())
}
