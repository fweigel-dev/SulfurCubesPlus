package dev.fweigel.sulfurcubesplus.backport.forge;

import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeBackportClient;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeGooParticle;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public final class SulfurCubeBackportForgeClient {

    private SulfurCubeBackportForgeClient() {}

    public static void init() {
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(
                event -> SulfurCubeBackportClient.registerLayers(event::registerLayerDefinition));
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(
                event -> event.registerEntityRenderer(SulfurCubeBackport.SULFUR_CUBE, SulfurCubeRenderer::new));
        RegisterParticleProvidersEvent.BUS.addListener(
                event -> event.registerSpriteSet(SulfurCubeBackport.SULFUR_CUBE_GOO, SulfurCubeGooParticle::new));
    }
}
