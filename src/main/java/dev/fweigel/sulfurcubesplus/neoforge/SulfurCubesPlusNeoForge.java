package dev.fweigel.sulfurcubesplus.neoforge;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SetSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(SulfurCubesPlus.MOD_ID)
public class SulfurCubesPlusNeoForge {

    public SulfurCubesPlusNeoForge(IEventBus modBus) {
        SulfurCubesPlus.LOGGER.info("Sulfur Cubes+ loaded");

        modBus.addListener(SulfurCubesPlusNeoForge::registerBlocks);
        modBus.addListener(SulfurCubesPlusNeoForge::registerPayloads);
        //? if <26.2
        //dev.fweigel.sulfurcubesplus.backport.neoforge.SulfurCubeBackportNeoForge.init(modBus);
        NeoForge.EVENT_BUS.addListener(EntityLeaveLevelEvent.class,
                event -> SulfurCubesPlus.onEntityUnload(event.getEntity(), event.getLevel()));
    }

    private static void registerBlocks(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            SulfurCubesPlus.PHANTOM_REDSTONE_BLOCK = SulfurCubesPlus.createPhantomRedstoneBlock();
            SulfurCubesPlus.PHANTOM_COPPER_BLOCK = SulfurCubesPlus.createPhantomCopperBlock();
            helper.register(SulfurCubesPlus.PHANTOM_REDSTONE_KEY, SulfurCubesPlus.PHANTOM_REDSTONE_BLOCK);
            helper.register(SulfurCubesPlus.PHANTOM_COPPER_KEY, SulfurCubesPlus.PHANTOM_COPPER_BLOCK);
        });
        event.register(Registries.TEST_FUNCTION, helper -> SulfurCubesPlus.registerGameTests(helper::register));
    }

    /** Registers the command-cube edit packets and the server-side handler that applies them. */
    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(OpenSulfurCubeCommandPayload.TYPE, OpenSulfurCubeCommandPayload.CODEC);
        registrar.playToServer(SetSulfurCubeCommandPayload.TYPE, SetSulfurCubeCommandPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                SulfurCubesPlus.handleSetCommand(player, payload);
            }
        });
    }
}
