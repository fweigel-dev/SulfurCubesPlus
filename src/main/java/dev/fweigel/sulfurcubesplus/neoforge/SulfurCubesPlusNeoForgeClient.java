package dev.fweigel.sulfurcubesplus.neoforge;

import dev.fweigel.sulfurcubesplus.OpenSulfurCubeCommandPayload;
import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import dev.fweigel.sulfurcubesplus.client.SulfurCubesPlusClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@Mod(value = SulfurCubesPlus.MOD_ID, dist = Dist.CLIENT)
public class SulfurCubesPlusNeoForgeClient {

    public SulfurCubesPlusNeoForgeClient(IEventBus modBus) {
        modBus.addListener(SulfurCubesPlusNeoForgeClient::registerPayloadHandlers);
        //? if <26.2
        //dev.fweigel.sulfurcubesplus.backport.neoforge.SulfurCubeBackportNeoForgeClient.init(modBus);
    }

    private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        // Server asked us to open the command-edit screen for a command cube.
        event.register(OpenSulfurCubeCommandPayload.TYPE,
                (payload, context) -> SulfurCubesPlusClient.openCommandScreen(payload));
    }
}
