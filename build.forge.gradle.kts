plugins {
    java
    id("net.minecraftforge.gradle") version "7.0.41"
}

val modVersion = property("mod_version").toString()
version = "$modVersion+${sc.current.project}"
group = property("maven_group").toString()
base.archivesName = property("archives_base_name").toString()

sourceSets.main {
    java.exclude("**/fabric/**", "**/neoforge/**")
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

minecraft {
    runs {
        configureEach {
            workingDir = rootProject.layout.projectDirectory.dir("run")
            args("--mixin.config", "sulfurcubesplus.mixins.json", "--mixin.config", "sulfurcubesplus.client.mixins.json", "--mixin.config", "sulfurcubesplus.compat.mixins.json")
        }
        register("client")
        register("server") {
            args("--nogui")
        }
        register("gameTestServer") {
            workingDir = layout.buildDirectory.dir("gametest")
            systemProperty("forge.enableGameTest", "true")
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${sc.properties["deps.forge"]}"))
    annotationProcessor("net.minecraftforge:eventbus-validator:7.0.7")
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
    filesMatching("*.mixins.json") { expand("java" to "JAVA_21") }
    filesMatching("META-INF/mods.toml") { expand(props) }
    exclude("fabric.mod.json", "sulfurcubesplus.accesswidener", "META-INF/neoforge.mods.toml")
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
    manifest.attributes("MixinConfigs" to "sulfurcubesplus.mixins.json,sulfurcubesplus.client.mixins.json,sulfurcubesplus.compat.mixins.json")
}
