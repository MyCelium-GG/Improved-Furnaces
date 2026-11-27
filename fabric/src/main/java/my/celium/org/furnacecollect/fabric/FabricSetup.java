package my.celium.org.furnacecollect.fabric;

import my.celium.org.furnacecollect.FurnaceCollectMod;
import my.celium.org.furnacecollect.client.FurnaceClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/** Only loaded when Mycel is installed: config and the packets (the panels come in through a mixin). */
final class FabricSetup {
    private FabricSetup() {
    }

    static void start() {
        FurnaceCollectMod.init();
    }

    /** Client part: forget the last numbers when leaving a world. */
    static void startClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FurnaceClient.clear());
    }
}
