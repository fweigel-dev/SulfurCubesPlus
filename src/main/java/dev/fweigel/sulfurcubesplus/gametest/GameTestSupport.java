package dev.fweigel.sulfurcubesplus.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.phys.Vec3;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
//?} else {
/*import dev.fweigel.sulfurcubesplus.backport.SulfurCubeArchetype;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
*///?}

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

final class GameTestSupport {

    static final Vec3 CENTER = new Vec3(4.5, 1.0, 4.5);
    static final BlockPos CENTER_BLOCK = new BlockPos(4, 1, 4);
    static final TagKey<Item> SWALLOWABLE = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("sulfur_cube_swallowable"));

    private GameTestSupport() {}

    //? if >=26.2 {
    static EntityType<SulfurCube> cubeType() { return EntityTypes.SULFUR_CUBE; }
    static Item bucketItem() { return Items.SULFUR_CUBE_BUCKET; }
    static Item spawnEggItem() { return Items.SULFUR_CUBE_SPAWN_EGG; }
    static ResourceKey<Registry<SulfurCubeArchetype>> archetypeRegistry() { return Registries.SULFUR_CUBE_ARCHETYPE; }
    static Holder<Attribute> bounciness() { return Attributes.BOUNCINESS; }
    static ResourceKey<Biome> spawnBiome() { return Biomes.SULFUR_CAVES; }
    static EntityType<Pig> pigType() { return EntityTypes.PIG; }
    static EntityType<HappyGhast> happyGhastType() { return EntityTypes.HAPPY_GHAST; }
    //?} else {
    /*static EntityType<SulfurCube> cubeType() { return SulfurCubeBackport.SULFUR_CUBE; }
    static Item bucketItem() { return SulfurCubeBackport.SULFUR_CUBE_BUCKET; }
    static Item spawnEggItem() { return SulfurCubeBackport.SULFUR_CUBE_SPAWN_EGG; }
    static ResourceKey<Registry<SulfurCubeArchetype>> archetypeRegistry() { return SulfurCubeBackport.ARCHETYPE_REGISTRY; }
    static Holder<Attribute> bounciness() { return SulfurCubeBackport.BOUNCINESS; }
    static ResourceKey<Biome> spawnBiome() { return Biomes.DRIPSTONE_CAVES; }
    static EntityType<Pig> pigType() { return EntityType.PIG; }
    static EntityType<HappyGhast> happyGhastType() { return EntityType.HAPPY_GHAST; }
    *///?}

    static List<MobSpawnSettings.SpawnerData> monsterSpawns(Biome biome) {
        //? if >=26.3 {
        var mobs = biome.getAttributes()
                .applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY)
                .getMobsToSpawn(MobCategory.MONSTER);
        //?} else
        //var mobs = biome.getMobSettings().getMobs(MobCategory.MONSTER);
        return mobs.unwrap().stream().map(w -> w.value()).toList();
    }

    static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id));
    }

    static SulfurCube cube(GameTestHelper helper, Vec3 pos, int size) {
        SulfurCube cube = helper.spawnWithNoFreeWill(cubeType(), pos);
        cube.setSize(size, true);
        return cube;
    }

    static SulfurCube cube(GameTestHelper helper) {
        return cube(helper, CENTER, 2);
    }

    static SulfurCube cube(GameTestHelper helper, Item body) {
        SulfurCube cube = cube(helper);
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(body));
        return cube;
    }

    static SulfurCube freeCube(GameTestHelper helper) {
        SulfurCube cube = helper.spawn(cubeType(), CENTER);
        cube.setSize(2, true);
        return cube;
    }

    static ItemStack body(SulfurCube cube) {
        return cube.getItemBySlot(EquipmentSlot.BODY);
    }

    static ServerPlayer player(GameTestHelper helper, GameType gameType) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-mock-player"), ClientInformation.createDefault()) {
            @Override
            public GameType gameMode() {
                return gameType;
            }
        };
        gameType.updatePlayerAbilities(player.getAbilities());
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 2.5));
        player.snapTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        return player;
    }

    static InteractionResult interact(SulfurCube cube, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return cube.interact(player, InteractionHand.MAIN_HAND, cube.position());
    }

    static List<SulfurCube> cubes(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(SulfurCube.class, helper.getBounds().inflate(2.0), SulfurCube::isAlive);
    }

    static List<ItemEntity> droppedItems(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2.0), e -> e.getItem().is(item));
    }

    static void setField(Object target, String name, Object value) {
        try {
            Field field = SulfurCube.class.getDeclaredField("sulfurcubesplus$" + name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static Object getField(Object target, String name) {
        try {
            Field field = SulfurCube.class.getDeclaredField("sulfurcubesplus$" + name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
