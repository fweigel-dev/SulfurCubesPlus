package dev.fweigel.sulfurcubesplus.backport.fabric;

import dev.fweigel.sulfurcubesplus.backport.SulfurCube;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeArchetype;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBucketItem;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeSpawnConfig;
import dev.fweigel.sulfurcubesplus.backport.mixin.SpawnPlacementsInvoker;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.Heightmap;

public final class SulfurCubeBackportFabric {

    private SulfurCubeBackportFabric() {}

    public static void init() {
        SulfurCubeSpawnConfig config = SulfurCubeSpawnConfig.load(FabricLoader.getInstance().getConfigDir());
        SulfurCubeBackport.register(new SulfurCubeBackport.Registrar() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> void register(ResourceKey<? extends Registry<T>> registry, Consumer<BiConsumer<Identifier, T>> entries) {
                Registry<T> target = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registry.identifier());
                entries.accept((id, value) -> Registry.register(target, id, value));
            }
        });
        SulfurCubeBackport.bindAttributes();
        FabricDefaultAttributeRegistry.register(SulfurCubeBackport.SULFUR_CUBE, SulfurCube.createSulfurCubeAttributes());
        DynamicRegistries.registerSynced(SulfurCubeBackport.ARCHETYPE_REGISTRY, SulfurCubeArchetype.DIRECT_CODEC);
        SpawnPlacementsInvoker.sulfurcubesplus$register(SulfurCubeBackport.SULFUR_CUBE, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SulfurCube::checkSulfurCubeSpawnRules);
        if (config.enabled()) {
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DRIPSTONE_CAVES), MobCategory.MONSTER,
                    SulfurCubeBackport.SULFUR_CUBE, config.weight(), config.minGroup(), config.maxGroup());
        }
        DispenserBlock.registerBehavior(SulfurCubeBackport.SULFUR_CUBE_BUCKET, SulfurCubeBucketItem.DISPENSE_BEHAVIOR);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> output.accept(SulfurCubeBackport.SULFUR_CUBE_SPAWN_EGG));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(SulfurCubeBackport.SULFUR_CUBE_BUCKET));
    }
}
