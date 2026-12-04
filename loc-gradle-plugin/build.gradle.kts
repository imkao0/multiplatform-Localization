plugins {
    `kotlin-dsl`
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.0"
    `maven-publish`
}

group = "com.github.imkao0"
version = "1.0.0"

gradlePlugin {
    plugins {
        create("locGradlePlugin") {
            id = "com.github.imkao0.localization"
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

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/imkao0/multiplatform-Localization")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: providers.gradleProperty("gpr.user").orNull
                password = System.getenv("GITHUB_TOKEN") ?: providers.gradleProperty("gpr.key").orNull
            }
        }
    }
}
