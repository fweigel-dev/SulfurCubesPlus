package dev.fweigel.sulfurcubesplus.backport.fabric;

import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeBackportClient;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeGooParticle;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeRenderer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

public final class SulfurCubeBackportFabricClient {

    private SulfurCubeBackportFabricClient() {}

    public static void init() {
        SulfurCubeBackportClient.registerLayers((location, definition) -> ModelLayerRegistry.registerModelLayer(location, definition::get));
        EntityRendererRegistry.register(SulfurCubeBackport.SULFUR_CUBE, SulfurCubeRenderer::new);
        ParticleProviderRegistry.getInstance().register(SulfurCubeBackport.SULFUR_CUBE_GOO, SulfurCubeGooParticle::new);
    }
}
