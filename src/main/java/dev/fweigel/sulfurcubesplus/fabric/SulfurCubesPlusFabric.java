package dev.fweigel.sulfurcubesplus.fabric;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SetSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class SulfurCubesPlusFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        SulfurCubesPlus.LOGGER.info("Sulfur Cubes+ loaded");

        SulfurCubesPlus.PHANTOM_REDSTONE_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK, SulfurCubesPlus.PHANTOM_REDSTONE_KEY, SulfurCubesPlus.createPhantomRedstoneBlock());
        SulfurCubesPlus.PHANTOM_COPPER_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK, SulfurCubesPlus.PHANTOM_COPPER_KEY, SulfurCubesPlus.createPhantomCopperBlock());

        ServerEntityEvents.ENTITY_UNLOAD.register(SulfurCubesPlus::onEntityUnload);
        SulfurCubesPlus.registerGameTests((id, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, id, test));

        //? if <26.2
        //dev.fweigel.sulfurcubesplus.backport.fabric.SulfurCubeBackportFabric.init();

        registerCommandCubeNetworking();
    }

    /** Registers the command-cube edit packets and the server-side handler that applies them. */
    private static void registerCommandCubeNetworking() {
        PayloadTypeRegistry.clientboundPlay().register(
                OpenSulfurCubeCommandPayload.TYPE, OpenSulfurCubeCommandPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(
                SetSulfurCubeCommandPayload.TYPE, SetSulfurCubeCommandPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SetSulfurCubeCommandPayload.TYPE,
                (payload, context) -> SulfurCubesPlus.handleSetCommand(context.player(), payload));
    }
}
