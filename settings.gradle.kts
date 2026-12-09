pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "warlords"
include("common")
include("desktop")
include("android")
include("web")
