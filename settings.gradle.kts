pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.minecraftforge.net/") { name = "Forge" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun match(project: String, version: String, vararg loaders: String) {
            for (loader in loaders) version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
        }

        match("26.1", "26.1.2", "fabric", "neoforge", "forge")
        match("26.2", "26.2", "fabric", "neoforge", "forge")
        match("26.3", "26.3", "fabric", "neoforge", "forge")
        match("26.4", "26.4", "fabric", "neoforge", "forge")

        vcsVersion = "26.4-fabric"
    }
}

rootProject.name = "SulfurCubesPlus"
