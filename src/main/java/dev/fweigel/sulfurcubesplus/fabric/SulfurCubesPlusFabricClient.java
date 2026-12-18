package dev.fweigel.sulfurcubesplus.fabric;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.client.SulfurCubesPlusClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class SulfurCubesPlusFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        //? if <26.2
        //dev.fweigel.sulfurcubesplus.backport.fabric.SulfurCubeBackportFabricClient.init();
        // Server asked us to open the command-edit screen for a command cube.
        ClientPlayNetworking.registerGlobalReceiver(OpenSulfurCubeCommandPayload.TYPE,
                (payload, context) -> context.client().execute(() -> SulfurCubesPlusClient.openCommandScreen(payload)));
    }
}
