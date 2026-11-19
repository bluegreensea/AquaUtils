pluginManagement {
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net") { name = "Fabric" }
        gradlePluginPortal()
    }
}

rootProject.name = "AquaUtils"

include("common", "velocity")

// include("fabric")
