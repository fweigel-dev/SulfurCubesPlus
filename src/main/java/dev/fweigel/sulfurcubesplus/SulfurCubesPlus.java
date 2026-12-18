package dev.fweigel.sulfurcubesplus;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class SulfurCubesPlus {

    public static final String MOD_ID = "sulfurcubesplus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<Block> PHANTOM_REDSTONE_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "phantom_redstone")
    );

    public static final ResourceKey<Block> PHANTOM_COPPER_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "phantom_copper")
    );

    /**
     * Internal invisible block placed at a Redstone-Block-carrying cube's position so vanilla
     * redstone components (dust, pistons, observers, comparators) see a live signal-15 source.
     * No item form; no loot table; pistons destroy it (cube re-places it next tick).
     */
    public static Block PHANTOM_REDSTONE_BLOCK;

    /**
     * Internal invisible block placed at a lit copper-bulb cube's position: emits the bulb's light
     * and provides a comparator-readable signal. No item form; no loot table.
     */
    public static Block PHANTOM_COPPER_BLOCK;

    private SulfurCubesPlus() {}

    public static Block createPhantomRedstoneBlock() {
        return new PhantomRedstoneBlock(BlockBehaviour.Properties.of()
                .noCollision()
                .noOcclusion()
                .replaceable()
                .instabreak()
                //? if >=26.3 {
                .pushReaction(PushReaction.POPPED)
                //?} else
                //.pushReaction(PushReaction.DESTROY)
                .setId(PHANTOM_REDSTONE_KEY)
        );
    }

    public static Block createPhantomCopperBlock() {
        return new PhantomCopperBlock(BlockBehaviour.Properties.of()
                .noCollision()
                .noOcclusion()
                .replaceable()
                .instabreak()
                //? if >=26.3 {
                .pushReaction(PushReaction.POPPED)
                //?} else
                //.pushReaction(PushReaction.DESTROY)
                .lightLevel(state -> state.getValue(PhantomCopperBlock.LEVEL))
                .setId(PHANTOM_COPPER_KEY)
        );
    }

    public static void registerGameTests(BiConsumer<Identifier, Consumer<GameTestHelper>> registrar) {
        try {
            Class.forName("dev.fweigel.sulfurcubesplus.gametest.SulfurCubeGameTests")
                    .getMethod("register", BiConsumer.class)
                    .invoke(null, registrar);
        } catch (ClassNotFoundException ignored) {
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register game tests", e);
        }
    }

    public static void onEntityUnload(Entity entity, Level level) {
        if (entity instanceof SulfurCube && level instanceof ServerLevel serverLevel) {
            ((ILightHolder) entity).sulfurcubesplus$cleanupLight(serverLevel);
        }
    }

    public static void handleSetCommand(ServerPlayer player, SetSulfurCubeCommandPayload payload) {
        // Re-validate permission server-side; never trust the client.
        if (!player.canUseGameMasterBlocks()) {
            return;
        }
        Entity entity = player.level().getEntity(payload.entityId());
        if (entity instanceof SulfurCube && entity instanceof ICommandCube commandCube
                && commandCube.sulfurcubesplus$isCommandCube()) {
            BaseCommandBlock commandBlock = commandCube.sulfurcubesplus$getCommandBlock();
            commandBlock.setCommand(payload.command());
            commandBlock.setTrackOutput(payload.trackOutput());
            if (!payload.trackOutput()) {
                commandBlock.setLastOutput(null);
            }
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        //? if forge {
        /*dev.fweigel.sulfurcubesplus.forge.SulfurCubesPlusForge.CHANNEL.send(payload,
                net.minecraftforge.network.PacketDistributor.PLAYER.with(player));
        *///?} else
        player.connection.send(new ClientboundCustomPayloadPacket(payload));
    }
}
