package dev.fweigel.sulfurcubesplus.gametest;

import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static dev.fweigel.sulfurcubesplus.gametest.GameTestSupport.*;

final class VersionTests {

    private VersionTests() {}

    static void register(BiConsumer<String, Consumer<GameTestHelper>> tests) {
        tests.accept("cube_registry_ids", VersionTests::cubeRegistryIds);
        tests.accept("archetypes_loaded", VersionTests::archetypesLoaded);
        tests.accept("natural_spawning", VersionTests::naturalSpawning);
    }

    private static Identifier mod(String path) {
        return Identifier.fromNamespaceAndPath(SulfurCubesPlus.MOD_ID, path);
    }

    private static void cubeRegistryIds(GameTestHelper helper) {
        //? if >=26.2 {
        helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.getValue(mod("sulfur_cube")) == cubeType(), "Old cube id should map to the vanilla cube");
        helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.getOptional(mod("sulfur_cube")).orElse(null) == cubeType(), "Old cube id lookup should be remapped");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(mod("sulfur_cube_bucket")) == bucketItem(), "Old bucket id should map to the vanilla bucket");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(mod("sulfur_cube_spawn_egg")) == spawnEggItem(), "Old spawn egg id should map to the vanilla egg");
        helper.assertTrue(BuiltInRegistries.ATTRIBUTE.getValue(mod("bounciness")) == bounciness().value(), "Old attribute id should map to the vanilla attribute");
        //?} else {
        /*helper.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(cubeType()), mod("sulfur_cube"), "cube id");
        helper.assertValueEqual(BuiltInRegistries.ITEM.getKey(bucketItem()), mod("sulfur_cube_bucket"), "bucket id");
        helper.assertValueEqual(BuiltInRegistries.ITEM.getKey(spawnEggItem()), mod("sulfur_cube_spawn_egg"), "spawn egg id");
        helper.assertValueEqual(BuiltInRegistries.ATTRIBUTE.getKey(bounciness().value()), mod("bounciness"), "bounciness id");
        *///?}
        helper.assertValueEqual(SpawnPlacements.getPlacementType(cubeType()), SpawnPlacementTypes.ON_GROUND, "spawn placement");
        helper.succeed();
    }

    private static void archetypesLoaded(GameTestHelper helper) {
        var archetypes = helper.getLevel().registryAccess().lookupOrThrow(archetypeRegistry());
        for (Identifier id : new Identifier[]{
                Identifier.withDefaultNamespace("regular"),
                Identifier.withDefaultNamespace("explosive"),
                mod("explosive"),
                mod("redstone")}) {
            helper.assertTrue(archetypes.get(ResourceKey.create(archetypeRegistry(), id)).isPresent(), "Missing archetype " + id);
        }
        helper.succeed();
    }

    private static void naturalSpawning(GameTestHelper helper) {
        Biome biome = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getValueOrThrow(spawnBiome());
        helper.assertTrue(monsterSpawns(biome).stream().anyMatch(data -> data.type() == cubeType()),
                "Sulfur cubes should spawn in " + spawnBiome());
        helper.succeed();
    }
}
