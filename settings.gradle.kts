rootProject.name = "Pulse"

val masterVersionCatalog = file("${System.getProperty("user.home")}/shared-libs/libs.versions.toml")
val localVersionCatalog = file("gradle/libs.versions.toml")

if (masterVersionCatalog.exists()) {
    masterVersionCatalog.copyTo(localVersionCatalog, overwrite = true)
}

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        mavenLocal()
        maven {
            url = uri("https://maven.pkg.github.com/ugurbuga/inspecto")
            credentials {
                username = "ugurbuga"
                password =
                    providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
                            ?: ""
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/ugurbuga/previo")
            credentials {
                username = "ugurbuga"
                password =
                    providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
                            ?: ""
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":desktopApp")
include(":shared")
include(":webApp")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":feature:market")

includeBuild("../Previo")
