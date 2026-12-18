package dev.fweigel.sulfurcubesplus.backport.neoforge;

import dev.fweigel.sulfurcubesplus.backport.SulfurCube;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeArchetype;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBucketItem;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeSpawnConfig;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class SulfurCubeBackportNeoForge {

    private SulfurCubeBackportNeoForge() {}

    public static void init(IEventBus modBus) {
        SulfurCubeSpawnConfig.load(FMLPaths.CONFIGDIR.get());
        modBus.addListener(SulfurCubeBackportNeoForge::register);
        modBus.addListener(EntityAttributeCreationEvent.class, event -> {
            SulfurCubeBackport.bindAttributes();
            event.put(SulfurCubeBackport.SULFUR_CUBE, SulfurCube.createSulfurCubeAttributes().build());
        });
        modBus.addListener(DataPackRegistryEvent.NewRegistry.class, event -> event.dataPackRegistry(
                SulfurCubeBackport.ARCHETYPE_REGISTRY, SulfurCubeArchetype.DIRECT_CODEC, SulfurCubeArchetype.DIRECT_CODEC));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(SulfurCubeBackport.SULFUR_CUBE,
                SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SulfurCube::checkSulfurCubeSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                event.accept(SulfurCubeBackport.SULFUR_CUBE_SPAWN_EGG);
            } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(SulfurCubeBackport.SULFUR_CUBE_BUCKET);
            }
        });
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() ->
                DispenserBlock.registerBehavior(SulfurCubeBackport.SULFUR_CUBE_BUCKET, SulfurCubeBucketItem.DISPENSE_BEHAVIOR)));
    }

    private static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, helper ->
                helper.register(SulfurCubeBackport.id("sulfur_cube_spawns"), SulfurCubeSpawnModifier.CODEC));
        SulfurCubeBackport.register(new SulfurCubeBackport.Registrar() {
            @Override
            public <T> void register(ResourceKey<? extends Registry<T>> registry, Consumer<BiConsumer<Identifier, T>> entries) {
                event.register(registry, helper -> entries.accept(helper::register));
            }
        });
    }
}
