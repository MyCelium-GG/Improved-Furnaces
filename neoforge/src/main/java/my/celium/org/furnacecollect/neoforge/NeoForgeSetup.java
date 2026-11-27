package my.celium.org.furnacecollect.neoforge;

import my.celium.org.furnacecollect.FurnaceCollectMod;
import my.celium.org.furnacecollect.client.FurnaceClient;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import my.celium.org.client.ClientHooks;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Only loaded when Mycel is installed: config, the packets and the client hooks. */
final class NeoForgeSetup {
    private NeoForgeSetup() {
    }

    static void start() {
        FurnaceCollectMod.init();
        if (FMLEnvironment.getDist().isClient()) {
            ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
                    () -> (ModContainer ignored, Screen parent) -> ClientHooks.createConfigScreen(parent,
                            FurnaceCollectMod.ID));
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> FurnaceClient.clear());
        }
    }
}
