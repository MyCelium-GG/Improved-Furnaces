package my.celium.org.furnacecollect.fabric;

import my.celium.org.furnacecollect.FurnaceCollectMod;
import my.celium.org.fabric.FabricNetworking;
import my.celium.org.furnacecollect.client.FurnaceClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/** Only loaded when Mycel is installed: config and the packets (the panels come in through a mixin). */
final class FabricSetup {
    private FabricSetup() {
    }

    static void start() {
        FurnaceCollectMod.init();
        // Packets registered after Mycel's entrypoint ran need this on Fabric, or the server never
        // hears the panels' requests (they then say the mod is not on the server).
        FabricNetworking.flush();
    }

    /** Client part: forget the last numbers when leaving a world. */
    static void startClient() {
        FabricNetworking.flushClient();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FurnaceClient.clear());
    }
}
