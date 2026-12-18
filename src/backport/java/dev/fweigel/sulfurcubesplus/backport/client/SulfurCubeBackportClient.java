package dev.fweigel.sulfurcubesplus.backport.client;

import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public final class SulfurCubeBackportClient {

    public static final ModelLayerLocation SULFUR_CUBE = new ModelLayerLocation(SulfurCubeBackport.id("sulfur_cube"), "main");
    public static final ModelLayerLocation SULFUR_CUBE_INNER = new ModelLayerLocation(SulfurCubeBackport.id("sulfur_cube"), "inner");
    public static final ModelLayerLocation SULFUR_CUBE_SMALL = new ModelLayerLocation(SulfurCubeBackport.id("sulfur_cube_small"), "main");
    public static final ModelLayerLocation SULFUR_CUBE_SMALL_INNER = new ModelLayerLocation(SulfurCubeBackport.id("sulfur_cube_small"), "inner");

    private SulfurCubeBackportClient() {}

    public static void registerLayers(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        registrar.accept(SULFUR_CUBE, SulfurCubeModel::createOuterBodyLayer);
        registrar.accept(SULFUR_CUBE_INNER, SulfurCubeModel::createInnerBodyLayer);
        registrar.accept(SULFUR_CUBE_SMALL, SmallSulfurCubeModel::createOuterBodyLayer);
        registrar.accept(SULFUR_CUBE_SMALL_INNER, SmallSulfurCubeModel::createInnerBodyLayer);
    }
}
