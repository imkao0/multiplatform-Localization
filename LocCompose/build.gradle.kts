import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `maven-publish`
}

val sharedMinSdk: Int by rootProject.extra
val sharedCompileSdk: Int by rootProject.extra
val javaVersion: JavaVersion by rootProject.extra
val coreVersion = providers.gradleProperty("core.version").orElse("1.0.0").get()

group = "com.localization.sdk"
version = coreVersion

kotlin {
    explicitApi()

    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(javaVersion.toString()))
        }
    }

    jvm("desktop") {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(javaVersion.toString()))
        }
    }

    val xcf = XCFramework()
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
        macosX64(),
        macosArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = "LocCompose"
            xcf.add(this)
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.locCommon)
            api(projects.locCore)
            implementation(libs.compose.runtime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.localization.sdk.loccompose"
    compileSdk = sharedCompileSdk
    buildToolsVersion = "34.0.0"
    defaultConfig {
        minSdk = sharedMinSdk
    }
    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
}

publishing {
    publications.withType<MavenPublication> {
        pom {
            name.set("LocCompose")
            description.set("Kotlin Multiplatform Localization SDK - LocCompose Integration")
            url.set("https://github.com/localization-sdk/multiplatform-Localization")
            licenses {
                license {
                    name.set("The Apache License, Version 2.0")
                    url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                }
            }
            developers {
                developer {
                    id.set("maintainers")
                    name.set("Localization SDK Maintainers")
                    email.set("code@localization.sdk")
                }
            }
            scm {
                connection.set("scm:git:git://github.com/localization-sdk/multiplatform-Localization.git")
                developerConnection.set("scm:git:ssh://github.com/localization-sdk/multiplatform-Localization.git")
                url.set("https://github.com/localization-sdk/multiplatform-Localization")
            }
        }
    }
}
