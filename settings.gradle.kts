pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net")
        maven("https://maven.ornithemc.net/releases")
        maven("https://maven.ornithemc.net/snapshots")
        mavenCentral()
        gradlePluginPortal()
        mavenLocal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
}

stonecutter {
    create(rootProject) {
        versions("1.6.1-1.6.4", "1.3.1-1.5.2", "1.0.0-1.2.5")
        vcsVersion = "1.6.1-1.6.4"
    }
}
