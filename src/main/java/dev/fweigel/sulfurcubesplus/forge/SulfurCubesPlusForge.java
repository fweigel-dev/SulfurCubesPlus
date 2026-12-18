package dev.fweigel.sulfurcubesplus.forge;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SetSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import dev.fweigel.sulfurcubesplus.client.SulfurCubesPlusClient;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.registries.RegisterEvent;

@Mod(SulfurCubesPlus.MOD_ID)
public final class SulfurCubesPlusForge {

    public static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(SulfurCubesPlus.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .clientbound()
            .addMain(OpenSulfurCubeCommandPayload.TYPE, OpenSulfurCubeCommandPayload.CODEC.cast(),
                    (payload, context) -> SulfurCubesPlusClient.openCommandScreen(payload))
            .serverbound()
            .addMain(SetSulfurCubeCommandPayload.TYPE, SetSulfurCubeCommandPayload.CODEC.cast(), (payload, context) -> {
                if (context.getSender() != null) {
                    SulfurCubesPlus.handleSetCommand(context.getSender(), payload);
                }
            })
            .build();

    public SulfurCubesPlusForge(FMLJavaModLoadingContext context) {
        SulfurCubesPlus.LOGGER.info("Sulfur Cubes+ loaded");

        RegisterEvent.getBus(context.getModBusGroup()).addListener(SulfurCubesPlusForge::registerBlocks);
        EntityLeaveLevelEvent.BUS.addListener(
                event -> SulfurCubesPlus.onEntityUnload(event.getEntity(), event.getLevel()));
        //? if <26.2 {
        /*dev.fweigel.sulfurcubesplus.backport.forge.SulfurCubeBackportForge.init(context.getModBusGroup());
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            dev.fweigel.sulfurcubesplus.backport.forge.SulfurCubeBackportForgeClient.init();
        }
        *///?}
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
}
