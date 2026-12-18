plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7"
    `maven-publish`
}

val modVersion = property("mod_version").toString()
version = "$modVersion+${sc.current.project}"
group = property("maven_group").toString()
base.archivesName = property("archives_base_name").toString()

sourceSets.main {
    java.exclude("**/neoforge/**", "**/forge/**")
    if (sc.current.parsed < "26.2") {
        java.srcDir(rootProject.file("src/backport/java"))
        resources.srcDir(rootProject.file("src/backport/resources"))
    } else {
        java.srcDir(rootProject.file("src/remap/java"))
        resources.srcDir(rootProject.file("src/remap/resources"))
    }
}

loom {
    accessWidenerPath = rootProject.file("src/main/resources/sulfurcubesplus.accesswidener")

    runConfigs.all {
        runDir = if (name == "gametest") "build/gametest" else "../../run"
    }

    runs {
        register("gametest") {
            server()
            configName = "Game Test"
            vmArg("-Dfabric-api.gametest")
            vmArg("-Dfabric-api.gametest.report-file=${layout.buildDirectory.file("gametest/report.xml").get().asFile}")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    implementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    implementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft" to sc.properties["mod.mc_compat"],
    )
    inputs.properties(props)
    if (sc.current.parsed < "26.2") {
        val backportResources = rootProject.file("src/backport/resources")
        exclude { it.relativePath.pathString == "data/minecraft/tags/item/sulfur_cube_swallowable.json" && !it.file.startsWith(backportResources) }
    }
    filesMatching("*.mixins.json") { expand("java" to "JAVA_25") }
    filesMatching("fabric.mod.json") { expand(props) }
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta")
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

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = base.archivesName.get()
            from(components["java"])
        }
    }

    repositories {
    }
}
