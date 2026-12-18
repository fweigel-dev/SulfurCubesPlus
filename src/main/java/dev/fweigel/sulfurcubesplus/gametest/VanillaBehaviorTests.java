package dev.fweigel.sulfurcubesplus.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static dev.fweigel.sulfurcubesplus.gametest.GameTestSupport.*;

final class VanillaBehaviorTests {

    private VanillaBehaviorTests() {}

    static void register(BiConsumer<String, Consumer<GameTestHelper>> tests) {
        tests.accept("spawns_as_adult", VanillaBehaviorTests::spawnsAsAdult);
        tests.accept("swallows_block_from_player", VanillaBehaviorTests::swallowsBlockFromPlayer);
        tests.accept("ignores_unswallowable_item", VanillaBehaviorTests::ignoresUnswallowableItem);
        tests.accept("swap_drops_previous_block", VanillaBehaviorTests::swapDropsPreviousBlock);
        tests.accept("same_block_is_not_swallowed_twice", VanillaBehaviorTests::sameBlockNotSwallowedTwice);
        tests.accept("shears_drop_block", VanillaBehaviorTests::shearsDropBlock);
        tests.accept("stands_still_with_block", VanillaBehaviorTests::standsStillWithBlock);
        tests.accept("jumps_again_after_shearing", VanillaBehaviorTests::jumpsAgainAfterShearing);
        tests.accept("picks_up_dropped_block", VanillaBehaviorTests::picksUpDroppedBlock);
        tests.accept("bucket_pickup_and_release", VanillaBehaviorTests::bucketPickupAndRelease);
        tests.accept("dispenser_releases_bucket", VanillaBehaviorTests::dispenserReleasesBucket);
        tests.accept("dispenser_feeds_block", VanillaBehaviorTests::dispenserFeedsBlock);
        tests.accept("spawn_egg_spawns_cube", VanillaBehaviorTests::spawnEggSpawnsCube);
        tests.accept("splits_into_babies", VanillaBehaviorTests::splitsIntoBabies);
        tests.accept("baby_grows_from_food", VanillaBehaviorTests::babyGrowsFromFood);
        tests.accept("block_applies_archetype", VanillaBehaviorTests::blockAppliesArchetype);
        tests.accept("block_protects_from_attacks", VanillaBehaviorTests::blockProtectsFromAttacks);
        tests.accept("flint_and_steel_primes_tnt", VanillaBehaviorTests::flintAndSteelPrimesTnt);
        tests.accept("fire_primes_tnt", VanillaBehaviorTests::firePrimesTnt);
        tests.accept("primed_cube_explodes", VanillaBehaviorTests::primedCubeExplodes);
        tests.accept("save_and_load_keeps_state", VanillaBehaviorTests::saveAndLoadKeepsState);
    }

    private static void spawnsAsAdult(GameTestHelper helper) {
        SulfurCube cube = helper.spawn(cubeType(), CENTER, EntitySpawnReason.NATURAL);
        helper.assertValueEqual(cube.getSize(), 2, "size");
        helper.assertFalse(cube.isBaby(), "Naturally spawned cube should be an adult");
        helper.assertFalse(cube.hasBodyItem(), "New cube should be empty");
        helper.succeed();
    }

    private static void swallowsBlockFromPlayer(GameTestHelper helper) {
        SulfurCube cube = cube(helper);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack held = new ItemStack(Items.DIRT, 2);
        InteractionResult result = interact(cube, player, held);
        helper.assertTrue(result.consumesAction(), "Swallowing should consume the interaction");
        helper.assertTrue(body(cube).is(Items.DIRT), "Cube should carry dirt");
        helper.assertValueEqual(held.getCount(), 1, "held dirt count");
        helper.succeed();
    }

    private static void ignoresUnswallowableItem(GameTestHelper helper) {
        SulfurCube cube = cube(helper);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack held = new ItemStack(Items.STICK);
        interact(cube, player, held);
        helper.assertFalse(cube.hasBodyItem(), "Sticks are not swallowable");
        helper.assertValueEqual(held.getCount(), 1, "held stick count");
        helper.succeed();
    }

    private static void swapDropsPreviousBlock(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.DIRT);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        interact(cube, player, new ItemStack(Items.COAL_BLOCK));
        helper.assertTrue(body(cube).is(Items.COAL_BLOCK), "Cube should carry the new block");
        helper.assertFalse(droppedItems(helper, Items.DIRT).isEmpty(), "Previous block should drop");
        helper.succeed();
    }

    private static void sameBlockNotSwallowedTwice(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.DIRT);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack held = new ItemStack(Items.DIRT);
        interact(cube, player, held);
        helper.assertValueEqual(held.getCount(), 1, "held dirt count");
        helper.assertTrue(droppedItems(helper, Items.DIRT).isEmpty(), "Nothing should drop");
        helper.succeed();
    }

    private static void shearsDropBlock(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.DIRT);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        interact(cube, player, new ItemStack(Items.SHEARS));
        helper.assertFalse(cube.hasBodyItem(), "Shearing should empty the cube");
        helper.assertFalse(droppedItems(helper, Items.DIRT).isEmpty(), "Sheared block should drop");
        helper.succeed();
    }

    private static void standsStillWithBlock(GameTestHelper helper) {
        SulfurCube cube = freeCube(helper);
        double ground = helper.absoluteVec(CENTER).y;
        Vec3[] start = new Vec3[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(cube.getY() > ground + 0.3, "Cube should hop before swallowing"))
                .thenWaitUntil(() -> helper.assertTrue(cube.onGround(), "Cube should land"))
                .thenExecute(() -> cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIRT)))
                .thenExecuteAfter(5, () -> start[0] = cube.position())
                .thenExecuteFor(80, () -> helper.assertTrue(
                        cube.position().subtract(start[0]).horizontalDistance() < 0.5 && cube.getY() < start[0].y + 0.1,
                        "Cube carrying a block should stand still, moved " + cube.position().subtract(start[0])))
                .thenSucceed();
    }

    private static void jumpsAgainAfterShearing(GameTestHelper helper) {
        SulfurCube cube = freeCube(helper);
        double ground = helper.absoluteVec(CENTER).y;
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(cube.getY() > ground + 0.3, "Cube should hop before swallowing"))
                .thenWaitUntil(() -> helper.assertTrue(cube.onGround(), "Cube should land"))
                .thenExecute(() -> cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIRT)))
                .thenExecuteAfter(20, () -> {
                    cube.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
                    droppedItems(helper, Items.DIRT).forEach(item -> item.discard());
                })
                .thenWaitUntil(() -> helper.assertTrue(cube.getY() > ground + 0.3, "Cube should jump again after shearing"))
                .thenSucceed();
    }

    private static void picksUpDroppedBlock(GameTestHelper helper) {
        SulfurCube cube = freeCube(helper);
        helper.spawnItem(Items.DIRT, CENTER.add(0.0, 0.2, 0.0));
        helper.succeedWhen(() -> helper.assertTrue(body(cube).is(Items.DIRT), "Cube should swallow the dropped dirt"));
    }

    private static void bucketPickupAndRelease(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.COAL_BLOCK);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        interact(cube, player, new ItemStack(Items.BUCKET));
        ItemStack bucket = player.getItemInHand(InteractionHand.MAIN_HAND);
        helper.assertTrue(bucket.is(bucketItem()), "Player should hold a sulfur cube bucket");
        helper.assertTrue(cube.isRemoved(), "Picked up cube should be removed");

        Vec3 eye = helper.absoluteVec(new Vec3(4.5, 1.0, 4.5));
        player.snapTo(eye.x, eye.y, eye.z, 0.0F, 90.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        InteractionResult result = bucket.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(result instanceof InteractionResult.Success success
                && success.heldItemTransformedTo() != null
                && success.heldItemTransformedTo().is(Items.BUCKET), "Releasing should give the empty bucket back");
        helper.succeedWhen(() -> {
            List<SulfurCube> cubes = cubes(helper);
            helper.assertValueEqual(cubes.size(), 1, "released cubes");
            helper.assertTrue(body(cubes.get(0)).is(Items.COAL_BLOCK), "Released cube should keep its block");
        });
    }

    private static DispenserBlockEntity dispenser(GameTestHelper helper, ItemStack content) {
        BlockPos pos = new BlockPos(2, 1, 4);
        helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        DispenserBlockEntity dispenser = (DispenserBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        dispenser.setItem(0, content);
        helper.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
        return dispenser;
    }

    private static void dispenserReleasesBucket(GameTestHelper helper) {
        DispenserBlockEntity dispenser = dispenser(helper, new ItemStack(bucketItem()));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(cubes(helper).size(), 1, "released cubes");
            helper.assertTrue(dispenser.getItem(0).is(Items.BUCKET), "Dispenser should keep the empty bucket");
        });
    }

    private static void dispenserFeedsBlock(GameTestHelper helper) {
        SulfurCube cube = cube(helper, new Vec3(3.5, 1.0, 4.5), 2);
        dispenser(helper, new ItemStack(Items.DIRT));
        helper.succeedWhen(() -> helper.assertTrue(body(cube).is(Items.DIRT), "Dispenser should feed the cube"));
    }

    private static void spawnEggSpawnsCube(GameTestHelper helper) {
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack egg = new ItemStack(spawnEggItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, egg);
        BlockPos floor = helper.absolutePos(new BlockPos(4, 0, 4));
        InteractionResult result = egg.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false)));
        helper.assertTrue(result.consumesAction(), "Spawn egg use failed: " + result);
        helper.succeedWhen(() -> helper.assertValueEqual(cubes(helper).size(), 1, "spawned cubes"));
    }

    private static void splitsIntoBabies(GameTestHelper helper) {
        SulfurCube cube = cube(helper);
        cube.kill(helper.getLevel());
        helper.succeedWhen(() -> {
            List<SulfurCube> cubes = cubes(helper);
            helper.assertValueEqual(cubes.size(), 2, "split cubes");
            for (SulfurCube child : cubes) {
                helper.assertValueEqual(child.getSize(), 1, "child size");
                helper.assertTrue(child.isBaby(), "Children of a size 2 cube are babies");
            }
        });
    }

    private static void babyGrowsFromFood(GameTestHelper helper) {
        SulfurCube cube = cube(helper, CENTER, 1);
        int age = cube.getAge();
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        ItemStack food = new ItemStack(Items.SLIME_BALL, 2);
        interact(cube, player, food);
        helper.assertTrue(cube.getAge() > age, "Feeding should age the baby up");
        helper.assertValueEqual(food.getCount(), 1, "slime ball count");
        helper.succeed();
    }

    private static void blockAppliesArchetype(GameTestHelper helper) {
        SulfurCube cube = cube(helper);
        double bounciness = cube.getAttributeValue(bounciness());
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.TNT));
        helper.succeedWhen(() -> {
            helper.assertTrue(cube.canExplode(), "TNT should make the cube explosive");
            helper.assertTrue(cube.getAttributeValue(bounciness()) > bounciness, "TNT archetype should add bounciness");
            helper.assertFalse(cube.matchingArchetypes(new ItemStack(Items.TNT)).isEmpty(), "TNT should match an archetype");
        });
    }

    private static void blockProtectsFromAttacks(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.DIRT);
        SulfurCube empty = cube(helper, new Vec3(1.5, 1.0, 4.5), 2);
        float health = cube.getHealth();
        cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().cactus(), 2.0F);
        helper.assertValueEqual(cube.getHealth(), health, "health with block");
        empty.hurtServer(helper.getLevel(), helper.getLevel().damageSources().cactus(), 2.0F);
        helper.assertTrue(empty.getHealth() < health, "Empty cube should take cactus damage");
        helper.succeed();
    }

    private static void flintAndSteelPrimesTnt(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.TNT);
        ServerPlayer player = player(helper, GameType.SURVIVAL);
        helper.runAfterDelay(3, () -> {
            interact(cube, player, new ItemStack(Items.FLINT_AND_STEEL));
            helper.assertTrue(cube.isPrimed(), "Flint and steel should prime the cube");
            cube.discard();
            helper.succeed();
        });
    }

    private static void firePrimesTnt(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.TNT);
        helper.runAfterDelay(3, () -> {
            cube.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1.0F);
            helper.assertTrue(cube.isPrimed(), "Fire should prime the cube");
            cube.discard();
            helper.succeed();
        });
    }

    private static void primedCubeExplodes(GameTestHelper helper) {
        SulfurCube cube = cube(helper, new Vec3(8.5, 1.0, 8.5), 2);
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.TNT));
        BlockPos target = new BlockPos(10, 1, 8);
        helper.setBlock(target, Blocks.DIRT);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(cube.primeTime(false), "Cube should prime");
            helper.succeedWhen(() -> {
                helper.assertTrue(cube.isRemoved(), "Primed cube should explode");
                helper.assertBlockNotPresent(Blocks.DIRT, target);
            });
        });
    }

    private static void saveAndLoadKeepsState(GameTestHelper helper) {
        SulfurCube cube = cube(helper, Items.COAL_BLOCK);
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        cube.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        tag.remove("UUID");
        cube.discard();

        SulfurCube loaded = cubeType().create(helper.getLevel(), EntitySpawnReason.LOAD);
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        helper.assertValueEqual(loaded.getSize(), 2, "loaded size");
        helper.assertTrue(body(loaded).is(Items.COAL_BLOCK), "Loaded cube should keep its block");
        helper.succeed();
    }
}
