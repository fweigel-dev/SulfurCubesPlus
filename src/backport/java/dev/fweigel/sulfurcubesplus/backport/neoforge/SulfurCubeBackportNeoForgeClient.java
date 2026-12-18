package dev.fweigel.sulfurcubesplus.backport.neoforge;

import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeBackportClient;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeGooParticle;
import dev.fweigel.sulfurcubesplus.backport.client.SulfurCubeRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public final class SulfurCubeBackportNeoForgeClient {

    private SulfurCubeBackportNeoForgeClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class,
                event -> SulfurCubeBackportClient.registerLayers(event::registerLayerDefinition));
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerEntityRenderer(SulfurCubeBackport.SULFUR_CUBE, SulfurCubeRenderer::new));
        modBus.addListener(RegisterParticleProvidersEvent.class,
                event -> event.registerSpriteSet(SulfurCubeBackport.SULFUR_CUBE_GOO, SulfurCubeGooParticle::new));
    }
}
