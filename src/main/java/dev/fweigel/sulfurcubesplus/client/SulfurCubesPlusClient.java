package dev.fweigel.sulfurcubesplus.client;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class SulfurCubesPlusClient {

    private SulfurCubesPlusClient() {}

    public static void openCommandScreen(OpenSulfurCubeCommandPayload payload) {
        Minecraft.getInstance().setScreenAndShow(new SulfurCubeCommandEditScreen(
                payload.entityId(), payload.command(), payload.trackOutput()));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        //? if forge {
        /*dev.fweigel.sulfurcubesplus.forge.SulfurCubesPlusForge.CHANNEL.send(payload,
                net.minecraftforge.network.PacketDistributor.SERVER.noArg());
        *///?} else
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(payload));
    }
}
