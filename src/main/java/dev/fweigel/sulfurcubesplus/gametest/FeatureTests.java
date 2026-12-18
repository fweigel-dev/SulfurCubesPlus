package dev.fweigel.sulfurcubesplus.gametest;

import dev.fweigel.sulfurcubesplus.ICommandCube;
import dev.fweigel.sulfurcubesplus.IGhastSoulHolder;
import dev.fweigel.sulfurcubesplus.PhantomCopperBlock;
import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DriedGhastBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static dev.fweigel.sulfurcubesplus.gametest.GameTestSupport.*;

final class FeatureTests {

    private static final BlockPos GOLD_TARGET = CENTER_BLOCK.above(3);
    private static final String GOLD_COMMAND = "setblock ~ ~3 ~ minecraft:gold_block";

    private FeatureTests() {}

    static void register(BiConsumer<String, Consumer<GameTestHelper>> tests) {
        tests.accept("mod_blocks_are_swallowable", FeatureTests::modBlocksAreSwallowable);
        tests.accept("tiny_cube_stays_tiny", FeatureTests::tinyCubeStaysTiny);
        tests.accept("split_children_keep_size", FeatureTests::splitChildrenKeepSize);
        tests.accept("tnt_primes_on_any_damage", FeatureTests::tntPrimesOnAnyDamage);
        tests.accept("tnt_explosion_scales_with_size", FeatureTests::tntExplosionScalesWithSize);
        tests.accept("light_block_follows_cube", FeatureTests::lightBlockFollowsCube);
        tests.accept("redstone_block_powers_lamp", FeatureTests::redstoneBlockPowersLamp);
        tests.accept("cactus_hurts_touching_mobs", FeatureTests::cactusHurtsTouchingMobs);
        tests.accept("cactus_hurts_attacker", FeatureTests::cactusHurtsAttacker);
        tests.accept("workstations_open_menus", FeatureTests::workstationsOpenMenus);
        tests.accept("workstation_menu_closes_when_far", FeatureTests::workstationMenuClosesWhenFar);
        tests.accept("workstation_menu_closes_when_sheared", FeatureTests::workstationMenuClosesWhenSheared);
        tests.accept("workstation_ignores_sneaking", FeatureTests::workstationIgnoresSneaking);
        tests.accept("anvil_cube_falls_faster", FeatureTests::anvilCubeFallsFaster);
        tests.accept("heavy_core_is_anchored", FeatureTests::heavyCoreIsAnchored);
        tests.accept("netherite_ignores_fire", FeatureTests::netheriteIgnoresFire);
        tests.accept("sponge_absorbs_water", FeatureTests::spongeAbsorbsWater);
        tests.accept("wet_sponge_dries_in_lava", FeatureTests::wetSpongeDriesInLava);
        tests.accept("copper_bulb_toggles_on_hit", FeatureTests::copperBulbTogglesOnHit);
        tests.accept("copper_bulb_toggles_on_redstone", FeatureTests::copperBulbTogglesOnRedstone);
        tests.accept("dried_ghast_hydrates_into_ghast", FeatureTests::driedGhastHydratesIntoGhast);
        tests.accept("shears_free_ghast_soul", FeatureTests::shearsFreeGhastSoul);
        tests.accept("ghast_soul_cannot_rehydrate", FeatureTests::ghastSoulCannotRehydrate);
        tests.accept("powder_snow_holds_leather_boots", FeatureTests::powderSnowHoldsLeatherBoots);
        tests.accept("command_cube_runs_on_redstone", FeatureTests::commandCubeRunsOnRedstone);
        tests.accept("command_cube_runs_on_hit", FeatureTests::commandCubeRunsOnHit);
        tests.accept("command_cube_ignores_damage", FeatureTests::commandCubeIgnoresDamage);
        tests.accept("command_cube_blocks_survival", FeatureTests::commandCubeBlocksSurvival);
        tests.accept("command_survives_bucket", FeatureTests::commandSurvivesBucket);
        tests.accept("mod_state_survives_save", FeatureTests::modStateSurvivesSave);
    }

    private static void modBlocksAreSwallowable(GameTestHelper helper) {
        List<Item> items = List.of(Items.TNT, Items.CACTUS, Items.CRAFTING_TABLE, Items.STONECUTTER, Items.GRINDSTONE,
                Items.SMITHING_TABLE, Items.LOOM, Items.CARTOGRAPHY_TABLE, Items.ANVIL, Items.CHIPPED_ANVIL,
                Items.DAMAGED_ANVIL, Items.REDSTONE_BLOCK, Items.DRIED_GHAST, Items.HEAVY_CORE, Items.NETHERITE_BLOCK,
                Items.POWDER_SNOW_BUCKET, Items.SPONGE, Items.WET_SPONGE, Items.COMMAND_BLOCK, Items.END_ROD,
                item("copper_bulb"), item("waxed_oxidized_copper_bulb"));
        for (Item item : items) {
            helper.assertTrue(new ItemStack(item).is(SWALLOWABLE), item + " should be swallowable");
        }
        helper.succeed();
    }

    private static void tinyCubeStaysTiny(GameTestHelper helper) {
        SulfurCube cube = cube(helper, CENTER, 1);
        helper.assertTrue(cube.isBaby(), "Size 1 cube starts as a baby");
        cube.setBaby(false);
        helper.assertValueEqual(cube.getSize(), 1, "size after growing up");
        helper.succeed();
    }

    private static void splitChildrenKeepSize(GameTestHelper helper) {
        SulfurCube cube = cube(helper, CENTER, 4);
        cube.kill(helper.getLevel());
        helper.succeedWhen(() -> {
            List<SulfurCube> cubes = cubes(helper);
            helper.assertValueEqual(cubes.size(), 2, "split cubes");
            for (SulfurCube child : cubes) {
                helper.assertValueEqual(child.getSize(), 2, "child size");
                helper.assertFalse(child.isBaby(), "Children bigger than size 1 are adults");
            }
        });
    }

    private static void tntPrimesOnAnyDamage(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.TNT);
        Pig pig = helper.spawnWithNoFreeWill(pigType(), new Vec3(1.5, 1.0, 1.5));
        helper.runAfterDelay(3, () -> {
            cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(pig), 1.0F);
            helper.assertTrue(cube.isPrimed(), "Any hit should prime a TNT cube");
            cube.discard();
            helper.succeed();
        });
    }

    private static void tntExplosionScalesWithSize(GameTestHelper helper) {
        SulfurCube cube = cube(helper, new Vec3(8.5, 1.0, 8.5), 4);
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.TNT));
        List<BlockPos> wall = BlockPos.betweenClosedStream(new BlockPos(14, 1, 7), new BlockPos(14, 3, 9)).map(BlockPos::immutable).toList();
        wall.forEach(pos -> helper.setBlock(pos, Blocks.DIRT));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(cube.primeTime(false), "Cube should prime");
            helper.succeedWhen(() -> {
                helper.assertTrue(cube.isRemoved(), "Primed cube should explode");
                boolean reached = wall.stream().anyMatch(pos -> !helper.getLevel().getBlockState(helper.absolutePos(pos)).is(Blocks.DIRT));
                helper.assertTrue(reached, "A size 4 explosion should reach six blocks away");
            });
        });
    }

    private static void lightBlockFollowsCube(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.GLOWSTONE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockState(CENTER_BLOCK,
                        state -> state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == 15,
                        state -> Component.literal("Expected a level 15 light block, got " + state)))
                .thenExecute(() -> cube.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS)))
                .thenWaitUntil(() -> helper.assertBlockNotPresent(Blocks.LIGHT, CENTER_BLOCK))
                .thenSucceed();
    }

    private static void redstoneBlockPowersLamp(GameTestHelper helper) {
        BlockPos lamp = CENTER_BLOCK.east();
        helper.setBlock(lamp, Blocks.REDSTONE_LAMP);
        SulfurCube cube = cube(helper, Items.REDSTONE_BLOCK);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockPresent(SulfurCubesPlus.PHANTOM_REDSTONE_BLOCK, CENTER_BLOCK))
                .thenWaitUntil(() -> helper.assertBlockProperty(lamp, RedstoneLampBlock.LIT, true))
                .thenExecute(() -> cube.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS)))
                .thenWaitUntil(() -> helper.assertBlockNotPresent(SulfurCubesPlus.PHANTOM_REDSTONE_BLOCK, CENTER_BLOCK))
                .thenWaitUntil(() -> helper.assertBlockProperty(lamp, RedstoneLampBlock.LIT, false))
                .thenSucceed();
    }

    private static void cactusHurtsTouchingMobs(GameTestHelper helper) {
        cube(helper, Items.CACTUS);
        Pig pig = helper.spawnWithNoFreeWill(pigType(), CENTER);
        helper.succeedWhen(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "Touching pig should take cactus damage"));
    }

    private static void cactusHurtsAttacker(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.CACTUS);
        Pig pig = helper.spawnWithNoFreeWill(pigType(), new Vec3(1.5, 1.0, 1.5));
        helper.runAfterDelay(3, () -> {
            cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(pig), 1.0F);
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "Attacker should take cactus damage");
            helper.succeed();
        });
    }

    @SuppressWarnings("removal")
    private static ServerPlayer menuPlayer(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 2.5));
        player.snapTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        return player;
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static void workstationsOpenMenus(GameTestHelper helper) {
        Map<Item, Class<? extends AbstractContainerMenu>> menus = Map.of(
                Items.CRAFTING_TABLE, CraftingMenu.class,
                Items.STONECUTTER, StonecutterMenu.class,
                Items.GRINDSTONE, GrindstoneMenu.class,
                Items.SMITHING_TABLE, SmithingMenu.class,
                Items.LOOM, LoomMenu.class,
                Items.CARTOGRAPHY_TABLE, CartographyTableMenu.class,
                Items.ANVIL, AnvilMenu.class,
                Items.CHIPPED_ANVIL, AnvilMenu.class,
                Items.DAMAGED_ANVIL, AnvilMenu.class);
        SulfurCube cube = cube(helper);
        ServerPlayer player = menuPlayer(helper);
        try {
            menus.forEach((item, menu) -> {
                cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(item));
                interact(cube, player, ItemStack.EMPTY);
                helper.assertTrue(menu.isInstance(player.containerMenu), item + " should open " + menu.getSimpleName());
                player.closeContainer();
            });
            helper.assertTrue(cube.isAlive() && !cube.isRemoved(), "Cube should not be picked up");
        } finally {
            removePlayer(helper, player);
        }
        helper.succeed();
    }

    private static void workstationMenuClosesWhenFar(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.CRAFTING_TABLE);
        ServerPlayer player = menuPlayer(helper);
        interact(cube, player, ItemStack.EMPTY);
        helper.assertTrue(player.containerMenu instanceof CraftingMenu, "Crafting menu should open");
        Vec3 far = helper.absoluteVec(new Vec3(4.5, 1.0, 16.5));
        player.snapTo(far.x, far.y, far.z, 0.0F, 0.0F);
        helper.succeedWhen(() -> {
            helper.assertTrue(player.containerMenu == player.inventoryMenu, "Menu should close when the player walks away");
            removePlayer(helper, player);
        });
    }

    private static void workstationMenuClosesWhenSheared(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.STONECUTTER);
        ServerPlayer player = menuPlayer(helper);
        interact(cube, player, ItemStack.EMPTY);
        helper.assertTrue(player.containerMenu instanceof StonecutterMenu, "Stonecutter menu should open");
        cube.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        helper.succeedWhen(() -> {
            helper.assertTrue(player.containerMenu == player.inventoryMenu, "Menu should close when the block is gone");
            removePlayer(helper, player);
        });
    }

    private static void workstationIgnoresSneaking(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.CRAFTING_TABLE);
        ServerPlayer player = menuPlayer(helper);
        try {
            player.setShiftKeyDown(true);
            interact(cube, player, ItemStack.EMPTY);
            helper.assertTrue(player.containerMenu == player.inventoryMenu, "Sneaking should not open the menu");
        } finally {
            removePlayer(helper, player);
        }
        helper.succeed();
    }

    private static void anvilCubeFallsFaster(GameTestHelper helper) {
        SulfurCube anvil = cube(helper, new Vec3(2.5, 5.0, 4.5), 2);
        anvil.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.ANVIL));
        SulfurCube empty = cube(helper, new Vec3(6.5, 5.0, 4.5), 2);
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(anvil.getY() < empty.getY() - 0.1, "Anvil cube should fall faster");
            helper.succeed();
        });
    }

    private static void heavyCoreIsAnchored(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.HEAVY_CORE);
        helper.startSequence()
                .thenExecuteAfter(5, () -> cube.setDeltaMovement(1.0, 0.5, 0.0))
                .thenExecuteAfter(10, () -> helper.assertTrue(
                        Math.abs(cube.getX() - helper.absoluteVec(CENTER).x) < 0.01, "Heavy core cube should not move"))
                .thenSucceed();
    }

    private static void netheriteIgnoresFire(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.NETHERITE_BLOCK);
        float health = cube.getHealth();
        helper.assertFalse(cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lava(), 4.0F), "Lava should not hurt");
        helper.assertValueEqual(cube.getHealth(), health, "health after lava");
        cube.setRemainingFireTicks(100);
        helper.succeedWhen(() -> helper.assertValueEqual(cube.getRemainingFireTicks(), 0, "fire ticks"));
    }

    private static void spongeAbsorbsWater(GameTestHelper helper) {
        List<BlockPos> water = List.of(CENTER_BLOCK.east(), CENTER_BLOCK.west(), CENTER_BLOCK.north(), CENTER_BLOCK.south());
        water.forEach(pos -> helper.setBlock(pos, Blocks.WATER));
        SulfurCube cube = cube(helper, Items.SPONGE);
        helper.succeedWhen(() -> {
            helper.assertTrue(body(cube).is(Items.WET_SPONGE), "Sponge should become wet");
            water.forEach(pos -> helper.assertBlockNotPresent(Blocks.WATER, pos));
        });
    }

    private static void wetSpongeDriesInLava(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.WET_SPONGE);
        helper.setBlock(CENTER_BLOCK, Blocks.LAVA);
        helper.succeedWhen(() -> {
            helper.assertTrue(body(cube).is(Items.SPONGE), "Wet sponge should dry in lava");
            helper.assertTrue(cube.isAlive(), "Sponge cube should survive lava");
            helper.setBlock(CENTER_BLOCK, Blocks.AIR);
        });
    }

    private static boolean bulbLit(SulfurCube cube) {
        return Boolean.TRUE.equals(body(cube)
                .getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                .get(CopperBulbBlock.LIT));
    }

    private static void copperBulbTogglesOnHit(GameTestHelper helper) {
        SulfurCube cube = cube(helper, item("copper_bulb"));
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        helper.runAfterDelay(3, () -> {
            cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1.0F);
            helper.assertTrue(bulbLit(cube), "Hit should light the bulb");
            helper.succeedWhen(() -> helper.assertBlockState(CENTER_BLOCK,
                    state -> state.is(SulfurCubesPlus.PHANTOM_COPPER_BLOCK) && state.getValue(PhantomCopperBlock.LEVEL) == 15,
                    state -> Component.literal("Expected a lit phantom copper block, got " + state)));
        });
    }

    private static void copperBulbTogglesOnRedstone(GameTestHelper helper) {
        SulfurCube cube = cube(helper, item("copper_bulb"));
        helper.runAfterDelay(2, () -> {
            helper.assertFalse(bulbLit(cube), "Bulb starts off");
            helper.setBlock(CENTER_BLOCK.east(), Blocks.REDSTONE_BLOCK);
            helper.succeedWhen(() -> helper.assertTrue(bulbLit(cube), "Redstone should light the bulb"));
        });
    }

    private static SulfurCube almostHydratedGhast(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.DRIED_GHAST);
        setField(cube, "hydrationStage", DriedGhastBlock.MAX_HYDRATION_LEVEL - 1);
        setField(cube, "hydrationTicks", DriedGhastBlock.HYDRATION_TICK_DELAY - 5);
        helper.setBlock(CENTER_BLOCK, Blocks.WATER);
        return cube;
    }

    private static void driedGhastHydratesIntoGhast(GameTestHelper helper) {
        SulfurCube cube = almostHydratedGhast(helper);
        helper.succeedWhen(() -> {
            helper.assertTrue(((IGhastSoulHolder) cube).sulfurcubesplus$isGhastSoulMode(), "Cube should enter ghast soul mode");
            helper.assertTrue(cube.getVehicle() != null && cube.getVehicle().getType() == happyGhastType(), "Cube should ride a happy ghast");
            helper.assertFalse(cube.hasBodyItem(), "Dried ghast should be used up");
            helper.setBlock(CENTER_BLOCK, Blocks.AIR);
        });
    }

    private static void shearsFreeGhastSoul(GameTestHelper helper) {
        SulfurCube cube = almostHydratedGhast(helper);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(((IGhastSoulHolder) cube).sulfurcubesplus$isGhastSoulMode(), "Cube should enter ghast soul mode"))
                .thenExecute(() -> interact(cube, player, new ItemStack(Items.SHEARS)))
                .thenExecute(() -> {
                    helper.assertFalse(((IGhastSoulHolder) cube).sulfurcubesplus$isGhastSoulMode(), "Shears should free the cube");
                    helper.assertTrue(cube.getVehicle() == null, "Freed cube should stop riding");
                    helper.setBlock(CENTER_BLOCK, Blocks.AIR);
                })
                .thenSucceed();
    }

    private static void ghastSoulCannotRehydrate(GameTestHelper helper) {
        SulfurCube cube = almostHydratedGhast(helper);
        setField(cube, "hasBeenSoulMode", true);
        helper.runAfterDelay(20, () -> {
            helper.assertFalse(((IGhastSoulHolder) cube).sulfurcubesplus$isGhastSoulMode(), "Former soul cube should not hydrate again");
            helper.assertTrue(helper.getEntities(happyGhastType()).isEmpty(), "No ghast should spawn");
            helper.setBlock(CENTER_BLOCK, Blocks.AIR);
            helper.succeed();
        });
    }

    private static void powderSnowHoldsLeatherBoots(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.POWDER_SNOW_BUCKET);
        ServerPlayer barefoot = player(helper, GameType.SURVIVAL);
        ServerPlayer booted = player(helper, GameType.SURVIVAL);
        booted.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        helper.assertTrue(cube.canBeCollidedWith(booted), "Leather boots should stand on powder snow");
        helper.assertFalse(cube.canBeCollidedWith(barefoot), "Without boots the player sinks through");
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIRT));
        helper.assertFalse(cube.canBeCollidedWith(booted), "Other blocks are not solid");
        helper.succeed();
    }

    private static SulfurCube commandCube(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.COMMAND_BLOCK);
        ((ICommandCube) cube).sulfurcubesplus$getCommandBlock().setCommand(GOLD_COMMAND);
        return cube;
    }

    private static void commandCubeRunsOnRedstone(GameTestHelper helper) {
        commandCube(helper);
        helper.runAfterDelay(2, () -> {
            helper.assertBlockNotPresent(Blocks.GOLD_BLOCK, GOLD_TARGET);
            helper.setBlock(CENTER_BLOCK.east(), Blocks.REDSTONE_BLOCK);
            helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.GOLD_BLOCK, GOLD_TARGET));
        });
    }

    private static void commandCubeRunsOnHit(GameTestHelper helper) {
        SulfurCube cube = commandCube(helper);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        float health = cube.getHealth();
        helper.assertFalse(cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 4.0F),
                "Survival hits should not damage a command cube");
        helper.assertValueEqual(cube.getHealth(), health, "health after hit");
        helper.assertBlockPresent(Blocks.GOLD_BLOCK, GOLD_TARGET);
        helper.succeed();
    }

    private static void commandCubeIgnoresDamage(GameTestHelper helper) {
        SulfurCube cube = commandCube(helper);
        ServerLevel level = helper.getLevel();
        float health = cube.getHealth();
        helper.assertFalse(cube.hurtServer(level, level.damageSources().generic(), 4.0F), "Generic damage should be ignored");
        helper.assertFalse(cube.hurtServer(level, level.damageSources().lava(), 4.0F), "Lava should be ignored");
        helper.assertValueEqual(cube.getHealth(), health, "health");
        helper.assertBlockNotPresent(Blocks.GOLD_BLOCK, GOLD_TARGET);
        helper.succeed();
    }

    private static void commandCubeBlocksSurvival(GameTestHelper helper) {
        SulfurCube cube = commandCube(helper);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(Items.BUCKET);
        helper.assertFalse(interact(cube, player, bucket).consumesAction(), "Survival players cannot use a command cube");
        helper.assertFalse(cube.isRemoved(), "Cube should not be picked up");
        helper.assertTrue(body(cube).is(Items.COMMAND_BLOCK), "Cube should keep its command block");
        helper.succeed();
    }

    private static void commandSurvivesBucket(GameTestHelper helper) {
        SulfurCube cube = commandCube(helper);
        ItemStack bucket = new ItemStack(bucketItem());
        cube.saveToBucketTag(bucket);
        CompoundTag tag = bucket.get(DataComponents.BUCKET_ENTITY_DATA).copyTag();
        helper.assertValueEqual(tag.getStringOr("sulfurcubesplus_command", ""), GOLD_COMMAND, "bucket command");

        SulfurCube released = cube(helper, new Vec3(2.5, 1.0, 4.5), 2);
        released.loadFromBucketTag(tag);
        helper.assertValueEqual(((ICommandCube) released).sulfurcubesplus$getCommandBlock().getCommand(), GOLD_COMMAND, "released command");
        helper.succeed();
    }

    private static void modStateSurvivesSave(GameTestHelper helper) {
        SulfurCube cube = commandCube(helper);
        setField(cube, "hydrationStage", 2);
        setField(cube, "hasBeenSoulMode", true);
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        cube.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        tag.remove("UUID");

        SulfurCube loaded = cubeType().create(helper.getLevel(), EntitySpawnReason.LOAD);
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        helper.assertValueEqual(((ICommandCube) loaded).sulfurcubesplus$getCommandBlock().getCommand(), GOLD_COMMAND, "loaded command");
        helper.assertValueEqual(getField(loaded, "hydrationStage"), 2, "loaded hydration stage");
        helper.assertValueEqual(getField(loaded, "hasBeenSoulMode"), true, "loaded soul flag");
        helper.succeed();
    }
}
