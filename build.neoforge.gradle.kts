plugins {
    id("net.neoforged.moddev") version "2.0.150"
}

val modVersion = property("mod_version").toString()
version = "$modVersion+${sc.current.project}"
group = property("maven_group").toString()
base.archivesName = property("archives_base_name").toString()

sourceSets.main {
    java.exclude("**/fabric/**", "**/forge/**")
    if (sc.current.parsed < "26.2") {
        java.srcDir(rootProject.file("src/backport/java"))
        resources.srcDir(rootProject.file("src/backport/resources"))
    } else {
        java.srcDir(rootProject.file("src/remap/java"))
        resources.srcDir(rootProject.file("src/remap/resources"))
    }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}

neoForge {
    version = sc.properties["deps.neoforge"]

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.file("run")
        }
        register("server") {
            server()
            gameDirectory = rootProject.file("run")
            programArgument("--nogui")
        }
        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = layout.buildDirectory.dir("gametest").get().asFile
            systemProperty("neoforge.enableGameTest", "true")
        }
    }

    mods {
        register("sulfurcubesplus") {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft" to sc.properties["mod.mc_compat"],
        "neoforge" to sc.properties["deps.neoforge"],
    )
    inputs.properties(props)
    if (sc.current.parsed < "26.2") {
        val backportResources = rootProject.file("src/backport/resources")
        exclude { it.relativePath.pathString == "data/minecraft/tags/item/sulfur_cube_swallowable.json" && !it.file.startsWith(backportResources) }
    }
    filesMatching("*.mixins.json") { expand("java" to "JAVA_25") }
    filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    exclude("fabric.mod.json", "sulfurcubesplus.accesswidener", "META-INF/mods.toml", "pack.mcmeta")
}

tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
}

tasks.withType<Jar>().configureEach {
    destinationDirectory = rootProject.layout.buildDirectory.dir("libs")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude(
        "dev/fweigel/sulfurcubesplus/gametest/**",
        "data/sulfurcubesplus/test_instance/**",
        "data/sulfurcubesplus/test_environment/**",
        "data/sulfurcubesplus/structure/gametest/**",
    )
}

tasks.jar {
    val name = base.archivesName.get()
    from(rootProject.file("LICENSE")) { rename { "${it}_$name" } }
}
