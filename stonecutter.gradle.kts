plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    replacements {
        string(current.parsed < "26.2") {
            replace("net.minecraft.world.entity.monster.cubemob.", "dev.fweigel.sulfurcubesplus.backport.")
            replace("net/minecraft/world/entity/monster/cubemob/", "dev/fweigel/sulfurcubesplus/backport/")
            replace("net.minecraft.client.renderer.entity.state.SulfurCubeRenderState", "dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeRenderState")
            replace("net/minecraft/client/renderer/entity/state/SulfurCubeRenderState", "dev/fweigel/sulfurcubesplus/backport/client/SulfurCubeRenderState")
            replace("net.minecraft.client.renderer.entity.layers.SulfurCubeInnerLayer", "dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeInnerLayer")
            replace("net.minecraft.client.renderer.entity.SulfurCubeRenderer", "dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeRenderer")
        }
    }
}
