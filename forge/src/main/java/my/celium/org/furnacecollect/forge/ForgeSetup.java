package my.celium.org.furnacecollect.forge;

import my.celium.org.furnacecollect.FurnaceCollectMod;
import my.celium.org.furnacecollect.client.FurnaceClient;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import my.celium.org.client.ClientHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Only loaded when Mycel is installed: config, the packets and the client hooks. */
final class ForgeSetup {
    private ForgeSetup() {
    }

    static void start() {
        FurnaceCollectMod.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (Minecraft minecraft, Screen parent) -> ClientHooks.createConfigScreen(parent,
                                    FurnaceCollectMod.ID)));
            ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> FurnaceClient.clear());
        }
    }
}
