package my.celium.org.improvedfurnaces.neoforge;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import my.celium.org.improvedfurnaces.client.FurnaceClient;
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
        ImprovedFurnacesMod.init();
        if (FMLEnvironment.getDist().isClient()) {
            ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
                    () -> (ModContainer ignored, Screen parent) -> ClientHooks.createConfigScreen(parent,
                            ImprovedFurnacesMod.ID));
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> FurnaceClient.clear());
        }
    }
}
