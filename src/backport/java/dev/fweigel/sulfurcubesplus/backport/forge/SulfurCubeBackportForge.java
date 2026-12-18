package dev.fweigel.sulfurcubesplus.backport.forge;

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
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DataPackRegistryEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

public final class SulfurCubeBackportForge {

    private SulfurCubeBackportForge() {}

    public static void init(BusGroup modBusGroup) {
        SulfurCubeSpawnConfig.load(FMLPaths.CONFIGDIR.get());
        RegisterEvent.getBus(modBusGroup).addListener(SulfurCubeBackportForge::register);
        EntityAttributeCreationEvent.BUS.addListener(event -> {
            SulfurCubeBackport.bindAttributes();
            event.put(SulfurCubeBackport.SULFUR_CUBE, SulfurCube.createSulfurCubeAttributes().build());
        });
        DataPackRegistryEvent.NewRegistry.BUS.addListener(event -> event.dataPackRegistry(
                SulfurCubeBackport.ARCHETYPE_REGISTRY, SulfurCubeArchetype.DIRECT_CODEC, SulfurCubeArchetype.DIRECT_CODEC));
        SpawnPlacementRegisterEvent.BUS.addListener(event -> event.register(SulfurCubeBackport.SULFUR_CUBE,
                SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SulfurCube::checkSulfurCubeSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE));
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                event.accept(() -> SulfurCubeBackport.SULFUR_CUBE_SPAWN_EGG);
            } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(() -> SulfurCubeBackport.SULFUR_CUBE_BUCKET);
            }
        });
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(() ->
                DispenserBlock.registerBehavior(SulfurCubeBackport.SULFUR_CUBE_BUCKET, SulfurCubeBucketItem.DISPENSE_BEHAVIOR)));
    }

    private static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, helper ->
                helper.register(SulfurCubeBackport.id("sulfur_cube_spawns"), SulfurCubeSpawnModifier.CODEC));
        SulfurCubeBackport.register(new SulfurCubeBackport.Registrar() {
            @Override
            public <T> void register(ResourceKey<? extends Registry<T>> registry, Consumer<BiConsumer<Identifier, T>> entries) {
                event.register(registry, helper -> entries.accept(helper::register));
            }
        });
    }
}
